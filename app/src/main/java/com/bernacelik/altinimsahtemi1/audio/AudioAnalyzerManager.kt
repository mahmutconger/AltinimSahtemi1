package com.bernacelik.altinimsahtemi1.audio

import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.random.Random

/**
 * AudioAnalyzer'ın şu anki, gerçek bir ML modeli İÇERMEYEN implementasyonu.
 * Dosyanın gerçek boyutunu ve süresini okur, kullanıcıya gerçekçi bir "işleniyor" hissi
 * vermek için 2 saniyelik bir gecikme simüle eder ve bu özelliklerden türetilen
 * deterministik bir sözde-rastgele eşleşme skoru döndürür.
 *
 * İleride gerçek bir model bağlanacağı zaman sadece [analyze] fonksiyonunun içeriği
 * değişir; AudioAnalyzer arayüzünü çağıran ViewModel kodu aynı kalır.
 */
class AudioAnalyzerManager : AudioAnalyzer {

    override suspend fun analyze(filePath: String): AnalysisResult = withContext(Dispatchers.IO) {
        val file = File(filePath)
        val fileSizeBytes = if (file.exists()) file.length() else 0L
        val durationMs = readDurationMs(filePath)

        delay(ANALYSIS_DELAY_MS)

        val matchPercentage = simulateMatchPercentage(fileSizeBytes, durationMs)
        val resultType = if (matchPercentage >= GENUINE_THRESHOLD) {
            AnalysisResultType.GENUINE
        } else {
            AnalysisResultType.FAKE
        }

        AnalysisResult(
            matchPercentage = matchPercentage,
            resultType = resultType,
            fileSizeBytes = fileSizeBytes,
            durationMs = durationMs
        )
    }

    private fun readDurationMs(filePath: String): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            0L
        } finally {
            retriever.release()
        }
    }

    // Gerçek bir model gelene kadar: aynı dosya her analiz edildiğinde aynı sonucu versin diye
    // dosyanın kendi özelliklerini (boyut + süre) rastgele sayı üretecinin tohumu (seed) olarak kullanıyoruz.
    private fun simulateMatchPercentage(fileSizeBytes: Long, durationMs: Long): Float {
        val seed = fileSizeBytes * 31 + durationMs
        val random = Random(seed)
        return 55f + random.nextFloat() * 45f // %55 - %100 aralığında
    }

    companion object {
        private const val ANALYSIS_DELAY_MS = 2000L
        private const val GENUINE_THRESHOLD = 85f
    }
}
