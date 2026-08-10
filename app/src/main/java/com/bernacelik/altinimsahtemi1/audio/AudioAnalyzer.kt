package com.bernacelik.altinimsahtemi1.audio

/**
 * Bir akustik taramanın nihai sınıflandırması.
 * Şimdilik AudioAnalyzerManager tarafından simüle edilir; ileride gerçek bir ML modeli üretecek.
 */
enum class AnalysisResultType {
    GENUINE,
    FAKE
}

/**
 * Kaydedilmiş bir .m4a dosyasının analiz sonucu.
 * @param matchPercentage Referans altın rezonans profiliyle eşleşme yüzdesi (0..100).
 * @param resultType matchPercentage'dan türetilen genel sonuç.
 * @param fileSizeBytes Analiz edilen dosyanın boyutu (bayt).
 * @param durationMs Kaydın milisaniye cinsinden süresi.
 */
data class AnalysisResult(
    val matchPercentage: Float,
    val resultType: AnalysisResultType,
    val fileSizeBytes: Long,
    val durationMs: Long
)

/**
 * Diskteki bir ses kaydını analiz edip [AnalysisResult] üreten bileşenlerin ortak sözleşmesi.
 * Bu arayüz sayesinde ileride gerçek bir ML tabanlı implementasyon (ör. TensorFlow Lite),
 * ViewModel'i değiştirmeden mevcut simülasyonun (AudioAnalyzerManager) yerine takılabilir.
 */
interface AudioAnalyzer {
    suspend fun analyze(filePath: String): AnalysisResult
}
