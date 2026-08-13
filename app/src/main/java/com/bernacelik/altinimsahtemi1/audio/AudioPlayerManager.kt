package com.bernacelik.altinimsahtemi1.audio

import android.media.MediaPlayer
import android.util.Log

/**
 * Diskteki bir .m4a dosyasini oynatmak icin ince bir MediaPlayer sarmalayicisi.
 * Ayni anda en fazla bir MediaPlayer ornegi tutar; farkli bir dosya istendiginde
 * once mevcut oynatici birakilir, sonra yenisi olusturulur.
 */
class AudioPlayerManager {

    private var mediaPlayer: MediaPlayer? = null
    private var currentFilePath: String? = null

    val isPlaying: Boolean
        get() = mediaPlayer?.isPlaying == true

    /**
     * Verilen dosyayi calmaya baslar.
     * Ayni dosya zaten hazirlanmis ve duraklatilmis durumdaysa (pause() sonrasi) kaldigi yerden devam eder;
     * farkli bir dosya istenirse onceki oynatici birakilip yenisi bastan hazirlanir.
     * @param onCompletion oynatma dogal olarak bittiginde veya bir hata olustugunda cagirilir.
     */
    fun play(filePath: String, onCompletion: () -> Unit) {
        val existingPlayer = mediaPlayer
        if (filePath == currentFilePath && existingPlayer != null) {
            existingPlayer.start() // duraklatilmistan devam
            return
        }

        release() // farkli bir dosyaya geciliyorsa oncekini kesin birak

        val player = MediaPlayer()
        try {
            player.setDataSource(filePath)
            player.setOnCompletionListener { onCompletion() }
            player.setOnErrorListener { _, what, extra ->
                Log.e(TAG, "Oynatma hatasi: what=$what extra=$extra, dosya=$filePath")
                onCompletion()
                true
            }
            
            // Eğer dosya yolu internet adresi ise (Firebase Storage URL'si vb.) UI thread'i bloke etmemek için
            // asenkron hazırlık (prepareAsync) kullanıyoruz. Yerel dosyalar için doğrudan prepare() yeterlidir.
            if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
                player.setOnPreparedListener { 
                    it.start() 
                }
                player.prepareAsync()
            } else {
                player.prepare()
                player.start()
            }
            
            mediaPlayer = player
            currentFilePath = filePath
        } catch (e: Exception) {
            // IOException (dosya bulunamadi/bozuk) veya IllegalStateException (gecersiz durum) burada yakalanir
            Log.e(TAG, "Ses dosyasi oynatilamadi: $filePath", e)
            player.release()
        }
    }

    fun pause() {
        mediaPlayer?.takeIf { it.isPlaying }?.pause()
    }

    fun stop() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
            } catch (e: IllegalStateException) {
                Log.w(TAG, "MediaPlayer durdurulurken gecersiz durum", e)
            }
        }
        release()
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        currentFilePath = null
    }

    companion object {
        private const val TAG = "AudioPlayerManager"
    }
}
