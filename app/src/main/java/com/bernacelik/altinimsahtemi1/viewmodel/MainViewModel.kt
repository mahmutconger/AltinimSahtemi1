package com.bernacelik.altinimsahtemi1.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bernacelik.altinimsahtemi1.audio.AnalysisResult
import com.bernacelik.altinimsahtemi1.audio.AudioAnalyzer
import com.bernacelik.altinimsahtemi1.audio.AudioAnalyzerManager
import com.bernacelik.altinimsahtemi1.audio.AudioPlayerManager
import com.bernacelik.altinimsahtemi1.audio.AudioRecorderManager
import com.bernacelik.altinimsahtemi1.data.RecordRepository
import com.bernacelik.altinimsahtemi1.data.local.AppDatabase
import com.bernacelik.altinimsahtemi1.ui.screens.RecordItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // MediaRecorder'a dayali gercek mikrofon erisimi; hem ortam izleme hem gercek kayit icin kullanilir
    private val audioRecorderManager = AudioRecorderManager(application.applicationContext)

    // MediaPlayer'a dayali gercek ses oynatma; RecordReviewScreen ve GoldLibraryScreen tarafindan paylasilir
    private val audioPlayerManager = AudioPlayerManager()

    // Kaydedilen dosyayi analiz eden bilesen; su an gercek bir ML modeli yok, AudioAnalyzerManager sonucu simule eder.
    // AudioAnalyzer arayuzu sayesinde ileride gercek bir model bu satiri degistirmeden takilabilir.
    private val audioAnalyzerManager: AudioAnalyzer = AudioAnalyzerManager()

    // Room veritabanına erişimi soyutlayan katman; kayıtlar artık uygulama kapansa/silinse bile diskte kalıcı olur
    private val recordRepository = RecordRepository(
        AppDatabase.getInstance(application.applicationContext).recordDao()
    )

    // ==================== UYGULAMA GENELİ (GLOBAL) DURUMLAR ====================
    // libraryRecords artık bellekte tutulan bir liste değil; Room'daki "records" tablosunu canlı olarak izleyen bir Flow'dur.
    // stateIn: Flow'u StateFlow'a çevirir, son değeri önbelleğe alır ve son abone kaldırıldıktan 5 saniye sonra veritabanı akışını durdurur.
    val libraryRecords: StateFlow<List<RecordItem>> = recordRepository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _isKuyumcuUser = MutableStateFlow(false)
    val isKuyumcuUser: StateFlow<Boolean> = _isKuyumcuUser.asStateFlow()

    fun setKuyumcuUser(isKuyumcu: Boolean) {
        _isKuyumcuUser.value = isKuyumcu
    }

    // Ekleme artık asenkron: Room işlemleri (Insert) suspend fonksiyon olduğu için viewModelScope içinde çalıştırılır.
    // id parametresi önemsizdir; gerçek id'yi Room autoGenerate ile kendisi üretir.
    fun addLibraryRecord(record: RecordItem) {
        viewModelScope.launch {
            recordRepository.addRecord(record)
        }
    }

    // ==================== AudioRecordScreen: GERÇEK SES KAYDI ====================
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _recordingMilliseconds = MutableStateFlow(0)
    val recordingMilliseconds: StateFlow<Int> = _recordingMilliseconds.asStateFlow()

    // Kayıt sırasında mikrofondan okunan anlık, yaklaşık desibel seviyesi (UI'daki ses dalgası bu değeri kullanır)
    private val _recordingAmplitudeDb = MutableStateFlow(0)
    val recordingAmplitudeDb: StateFlow<Int> = _recordingAmplitudeDb.asStateFlow()

    private var recordingJob: Job? = null
    private var lastRecordedFile: File? = null

    // RecordReviewScreen henüz Room'a kaydedilmemiş son kaydın dosya yolunu buradan okur
    val lastRecordedFilePath: String?
        get() = lastRecordedFile?.absolutePath

    /** Gerçek bir MediaRecorder oturumu başlatır ve kronometre + genlik okuma döngüsünü çalıştırır. */
    fun startRecording() {
        if (_isRecording.value) return

        val file = audioRecorderManager.start(persistOutput = true)
        if (file == null) {
            Log.e(TAG, "Kayıt başlatılamadı (izin verilmemiş olabilir veya mikrofon meşgul)")
            return
        }
        lastRecordedFile = file

        _recordingSeconds.value = 0
        _recordingMilliseconds.value = 0
        _isRecording.value = true

        recordingJob = viewModelScope.launch {
            while (isActive) {
                delay(10)
                tickRecordingTimer()
                _recordingAmplitudeDb.value = audioRecorderManager.currentDecibel()
            }
        }
    }

    /** Aktif kaydı gerçekten durdurur, dosyayı diskte tutar ve kaynakları serbest bırakır. */
    fun stopRecording() {
        recordingJob?.cancel()
        recordingJob = null
        audioRecorderManager.stop(discardFile = false)
        _recordingAmplitudeDb.value = 0
        _isRecording.value = false
    }

    private fun tickRecordingTimer() {
        val newMilliseconds = _recordingMilliseconds.value + 10
        if (newMilliseconds >= 1000) {
            _recordingSeconds.value += 1
            _recordingMilliseconds.value = 0
        } else {
            _recordingMilliseconds.value = newMilliseconds
        }
    }

    // ==================== AudioResultScreen: SES ANALİZİ ====================
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisResult = MutableStateFlow<AnalysisResult?>(null)
    val analysisResult: StateFlow<AnalysisResult?> = _analysisResult.asStateFlow()

    private var analysisJob: Job? = null

    /** AudioResultScreen açıldığında çağrılır; henüz Room'a kaydedilmemiş son .m4a dosyasını analiz eder. */
    fun analyzeLastRecording() {
        val filePath = lastRecordedFile?.absolutePath
        if (filePath == null) {
            Log.e(TAG, "Analiz edilecek kayıt dosyası bulunamadı")
            return
        }
        if (_isAnalyzing.value) return // zaten devam eden bir analiz varsa tekrar başlatma

        analysisJob = viewModelScope.launch {
            _isAnalyzing.value = true
            _analysisResult.value = audioAnalyzerManager.analyze(filePath)
            _isAnalyzing.value = false
        }
    }

    // ==================== DOSYA TEMİZLİĞİ: KAYDEDİLMEDEN TERK EDİLEN TARAMALAR ====================
    /**
     * Kullanıcı "SİL VE TEKRARLA" derse ya da kaydetmeden akıştan çıkarsa (ör. sonuç ekranını kapatırsa
     * veya kayıt ekranından geri dönerse) çağrılır. Henüz Room'a kaydedilmemiş .m4a dosyasını diskten siler;
     * aksi halde bu dosya hiçbir RecordItem tarafından referans edilmeden depolamada asılı (leak) kalır.
     */
    fun deleteLastRecordedFile() {
        analysisJob?.cancel()
        analysisJob = null
        _isAnalyzing.value = false
        _analysisResult.value = null

        val file = lastRecordedFile ?: return
        lastRecordedFile = null
        if (file.exists() && !file.delete()) {
            Log.e(TAG, "Kayıt dosyası silinemedi: ${file.absolutePath}")
        }
    }

    // ==================== EnvironmentControlScreen: GERÇEK ORTAM GÜRÜLTÜSÜ İZLEME ====================
    // Kaydedilmeyen, sadece anlık dB okumak için açılan geçici bir mikrofon oturumudur
    private val _currentDb = MutableStateFlow(0)
    val currentDb: StateFlow<Int> = _currentDb.asStateFlow()

    private var environmentMonitoringJob: Job? = null

    /** Ekran görünür olduğunda çağrılır; dosyayı diske yazmayan geçici bir mikrofon oturumu açar. */
    fun startEnvironmentMonitoring() {
        if (environmentMonitoringJob != null) return
        if (audioRecorderManager.start(persistOutput = false) == null) {
            Log.e(TAG, "Ortam izleme başlatılamadı (izin verilmemiş olabilir veya mikrofon meşgul)")
            return
        }

        environmentMonitoringJob = viewModelScope.launch {
            while (isActive) {
                _currentDb.value = audioRecorderManager.currentDecibel()
                delay(400)
            }
        }
    }

    /** Ekrandan ayrılırken (DisposableEffect) çağrılır; geçici oturumu durdurur ve dosyasını siler. */
    fun stopEnvironmentMonitoring() {
        environmentMonitoringJob?.cancel()
        environmentMonitoringJob = null
        audioRecorderManager.stop(discardFile = true)
        _currentDb.value = 0
    }

    // ==================== RecordReviewScreen & GoldLibraryScreen: GERÇEK SES OYNATMA ====================
    // Şu an hangi dosyanın çalındığını tutar (null = hiçbir şey çalmıyor). RecordReviewScreen'de henüz kaydedilmemiş
    // dosyanın mutlak yolu, GoldLibraryScreen'de ise seçili RecordItem.audioFilePath bu değerle karşılaştırılır.
    private val _playingFilePath = MutableStateFlow<String?>(null)
    val playingFilePath: StateFlow<String?> = _playingFilePath.asStateFlow()

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    /**
     * Play/Pause butonuna basıldığında çağrılır.
     * - Çalınan dosya farklıysa: öncekini durdurup yeni dosyayı baştan çalar.
     * - Aynı dosya çalıyorsa: duraklatır.
     * - Aynı dosya duraklatılmışsa: kaldığı yerden devam ettirir.
     */
    fun togglePlayback(filePath: String) {
        val isSameFile = _playingFilePath.value == filePath
        if (isSameFile && _isAudioPlaying.value) {
            audioPlayerManager.pause()
            _isAudioPlaying.value = false
            return
        }

        audioPlayerManager.play(filePath) {
            // Oynatma doğal olarak bittiğinde veya bir hata oluştuğunda çağrılır
            _isAudioPlaying.value = false
            _playingFilePath.value = null
        }
        _playingFilePath.value = filePath
        _isAudioPlaying.value = true
    }

    /** Ekrandan ayrılırken (DisposableEffect) çağrılır; arka planda ses çalmaya devam etmesini engeller. */
    fun stopPlayback() {
        audioPlayerManager.stop()
        _isAudioPlaying.value = false
        _playingFilePath.value = null
    }

    // ==================== KAYNAK TEMİZLİĞİ ====================
    // ViewModel Activity/NavHost kapatılırken (ör. uygulama tamamen kapanırken) sistem tarafından çağrılır.
    // Mikrofon/MediaPlayer donanımı başka hiçbir uygulama tarafından kullanılamayacağı için burada kesin bırakılması kritiktir.
    override fun onCleared() {
        super.onCleared()
        recordingJob?.cancel()
        environmentMonitoringJob?.cancel()
        analysisJob?.cancel()
        audioRecorderManager.release()
        audioPlayerManager.release()
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}
