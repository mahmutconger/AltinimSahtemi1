package com.bernacelik.altinimsahtemi1.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import kotlin.math.log10

/**
 * MediaRecorder tabanli tek bir mikrofon oturumunu yonetir.
 * Hem gecici ortam gurultusu izleme (dosya diskarte edilir) hem de kalici akustik
 * kayit (dosya saklanir) icin ayni MediaRecorder yasam dongusunu kullanir.
 * Bu sinif Android bilesenlerine (Activity/Context) dogrudan referans TUTMAZ;
 * cagiran taraf (MainViewModel) Application context'i geçer.
 */
class AudioRecorderManager(private val appContext: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    val isActive: Boolean
        get() = mediaRecorder != null

    /**
     * Mikrofon oturumunu baslatir.
     * @param persistOutput true ise kayit uygulamanin kalici depolama alanina yazilir (gercek tarama),
     *   false ise gecici bir dosyaya yazilir ve stop() sirasinda silinir (sadece anlik genlik/dB okumak icin).
     * @return Basariliysa kaydin yazildigi dosya, RECORD_AUDIO izni yoksa veya donanim hatasi olursa null.
     */
    fun start(persistOutput: Boolean): File? {
        if (mediaRecorder != null) return null // zaten aktif bir oturum var

        val targetFile = if (persistOutput) {
            val recordingsDir = File(appContext.filesDir, "recordings").apply { mkdirs() }
            File(recordingsDir, "scan_${System.currentTimeMillis()}.m4a")
        } else {
            File.createTempFile("ambient_monitor_", ".m4a", appContext.cacheDir)
        }

        return try {
            mediaRecorder = createRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setOutputFile(targetFile.absolutePath)
                prepare()
                start()
            }
            outputFile = targetFile
            targetFile
        } catch (e: Exception) {
            // Izin yoksa SecurityException, mikrofon baska bir uygulamada mesgulse IOException/IllegalStateException gelebilir
            Log.e(TAG, "Ses kaydi baslatilamadi", e)
            releaseInternal()
            targetFile.delete()
            null
        }
    }

    /**
     * MediaRecorder.getMaxAmplitude() son okumadan bu yana ham genligi (0..32767) dondurur.
     * Bunu kabaca bir dB seviyesine cevirir. Bu, kalibre edilmis bir SPL (Sound Pressure Level)
     * degeri DEGILDIR; sadece UI'da goreceli ses siddetini gostermek icin kullanilan bir yaklasimdir.
     */
    fun currentDecibel(): Int {
        val recorder = mediaRecorder ?: return 0
        val amplitude = try {
            recorder.maxAmplitude
        } catch (e: IllegalStateException) {
            0
        }
        if (amplitude <= 0) return 0
        return (20 * log10(amplitude.toDouble())).toInt().coerceIn(0, 120)
    }

    /**
     * Aktif mikrofon oturumunu durdurur ve kaynaklari serbest birakir.
     * @param discardFile true ise (ornegin ortam izleme oturumu) dosya diskten silinir.
     * @return discardFile=false ise kaydedilen dosya, aksi halde null.
     */
    fun stop(discardFile: Boolean): File? {
        val recorder = mediaRecorder ?: return null
        val file = outputFile
        try {
            recorder.stop()
        } catch (e: RuntimeException) {
            // Cok kisa sureli kayitlarda stop() basarisiz olabilir; kaydi yok sayiyoruz
            Log.e(TAG, "Kayit durdurulurken hata olustu", e)
            releaseInternal()
            file?.delete()
            return null
        }
        releaseInternal()

        if (discardFile) {
            file?.delete()
            return null
        }
        return file
    }

    /** ViewModel.onCleared() gibi kesin kapanis noktalarinda cagirilir; her durumda mikrofonu birakir. */
    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        mediaRecorder?.apply {
            try {
                reset()
            } catch (e: Exception) {
                Log.w(TAG, "MediaRecorder reset edilirken hata olustu", e)
            }
            release()
        }
        mediaRecorder = null
        outputFile = null
    }

    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

    companion object {
        private const val TAG = "AudioRecorderManager"
    }
}
