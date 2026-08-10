package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.audio.AnalysisResultType
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.MainViewModel

@Composable
fun AudioResultScreen(
    material: String = "24 Ayar Altın",
    objectType: String = "Külçe",
    onNavigateToReview: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    // 1. Analiz durumu: artık sahte bir sayaç değil, ViewModel -> AudioAnalyzerManager'dan gelen gerçek sonuç
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()

    // 2. Ekran açıldığında son kaydedilen .m4a dosyasının analizini başlat
    LaunchedEffect(Unit) {
        viewModel.analyzeLastRecording()
    }

    // Yansımalı lüks altın gradyanı (Butonlar için)
    val luxuryGoldBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFF3E5AB),
            Color(0xFFD4AF37),
            Color(0xFFA67C1E)
        )
    )

    // Üst kısmı kaplayan lüks koyu kahve/bronz header arkaplanı
    val darkHeaderBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF2E2724),
            Color(0xFF1D1917)
        )
    )

    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    // 3. Yükleme Ekranı (Lüks Koyu Konsept)
    // analysisResult == null kontrolü: isAnalyzing henüz false'a dönmeden önceki tek karede bile
    // sonuç ekranının boş/çökmüş bir sonuçla render edilmesini engeller.
    if (isAnalyzing || analysisResult == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(darkHeaderBrush),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFF3E5AB),
                    modifier = Modifier.size(56.dp),
                    strokeWidth = 4.dp
                )
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "Akustik sinyaller işleniyor...",
                    color = Color(0xFFF3E5AB),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Rezonans frekansları taranıyor, lütfen bekleyiniz...",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        // 4. Gerçek Sonuç Ekranı: AudioAnalyzerManager'dan dönen gerçek analiz sonucu kullanılır
        val result = analysisResult!! // yukarıdaki if bloğu null olmadığını garanti eder
        val isReal = result.resultType == AnalysisResultType.GENUINE

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5EFE6)) // Ferah şampanya-krem taban
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // 1. ÜST KOYU LÜKS HEADER BÖLGESİ
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(darkHeaderBrush)
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Akustik Analiz Tamamlandı",
                            color = Color(0xFFF3E5AB).copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$material - $objectType",
                            color = Color(0xFFF3E5AB),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 2. ALT SONUÇ İÇERİK ALANI (Krem zemin üstü)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Sonuç İkonu Çemberi
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .background(
                                color = if (isReal) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color(0xFFDC2626).copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                            .border(
                                width = 2.5.dp,
                                color = if (isReal) Color(0xFFD4AF37) else Color(0xFFDC2626),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isReal) "✓" else "⚠️",
                            color = if (isReal) Color(0xFFA67C1E) else Color(0xFFDC2626),
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = if (isReal) "CİSİM GERÇEK" else "ŞÜPHELİ / SAHTE",
                        color = if (isReal) Color(0xFFA67C1E) else Color(0xFFDC2626),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bilgi Kartı
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = if (isReal) {
                                "Nesne tınısı, veri tabanındaki orijinal rezonans değerleri ile %${"%.1f".format(result.matchPercentage)} oranında eşleşti."
                            } else {
                                "Frekans sönümlenme eğrisinde düzensizlik tespit edildi (%${"%.1f".format(result.matchPercentage)} eşleşme). Materyal yoğunluğu orijinalinden farklı olabilir."
                            },
                            color = darkBrownText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            // Alt Butonlar (Yansımalı Altın Degrade ve Çerçeveli Tasarım)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToReview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(luxuryGoldBrush)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Teknik Detayları Gör",
                            color = Color(0xFF231F1E),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Button(
                    onClick = onNavigateToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.5.dp, Color(0xFFD4AF37).copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Kapat ve Panele Dön",
                        color = darkBrownText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AudioResultScreenPreview() {
    AltinimSahtemi1Theme {
        AudioResultScreen()
    }
}