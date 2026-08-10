package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.MainViewModel

@Composable
fun RecordReviewScreen(
    duration: String = "00:12",
    audioFilePath: String? = null,
    onSaveAndUpload: () -> Unit = {},
    onDiscardAndRepeat: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    // Bu ekranda çalınan dosya, henüz Room'a kaydedilmemiş olan taze kayıttır (audioFilePath parametresi)
    val playingFilePath by viewModel.playingFilePath.collectAsState()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()
    val isThisFilePlaying = isAudioPlaying && playingFilePath == audioFilePath

    // Ekrandan ayrılırken (kaydet, sil-tekrarla veya geri tuşu) mikrofonun/hoparlörün arkada çalmaya devam etmemesi için durdurulur
    DisposableEffect(Unit) {
        onDispose { viewModel.stopPlayback() }
    }

    // Yansımalı lüks altın gradyanı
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
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "←",
                                color = Color(0xFFF3E5AB),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onDiscardAndRepeat() }
                                    .padding(end = 16.dp)
                            )
                            Text(
                                text = "Kaydı İncele",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Profil Logosu ("C" Harfi)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(Color(0xFFF3E5AB), Color(0xFFD4AF37))),
                                    shape = CircleShape
                                )
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1D1917))
                                .clickable { onNavigateToProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "C",
                                color = Color(0xFFF3E5AB),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Kayıt Başarıyla Alındı",
                        color = Color(0xFFF3E5AB),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 2. ALT İÇERİK ALANI (Krem zemin üstü)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Büyük Dalga Önizleme Kutusu
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(Color(0xFFFFFDF9), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Oynatma Butonu: gerçek .m4a dosyasını MainViewModel -> AudioPlayerManager üzerinden çalar/duraklatır
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(luxuryGoldBrush, CircleShape)
                            .clickable(enabled = audioFilePath != null) {
                                audioFilePath?.let { viewModel.togglePlayback(it) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isThisFilePlaying) "⏸️" else "▶️",
                            fontSize = 24.sp,
                            modifier = Modifier.padding(start = if (isThisFilePlaying) 0.dp else 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Teknik Bilgiler Başlığı
                Text(
                    text = "TEKNİK BİLGİLER",
                    color = mutedGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Teknik Bilgiler Kartı
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TechnicalInfoRow(label = "Dosya boyutu", value = "2.4 MB")
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f))
                        TechnicalInfoRow(label = "Süre", value = duration)
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f))
                        TechnicalInfoRow(label = "Örnekleme hızı", value = "44.1 kHz")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Başarılı / Optimum Sinyal Kartı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10B981).copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("✓", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Optimum sinyal tespit edildi", color = Color(0xFF10B981), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "-1.2 dB'de ölçülen etki tepe noktası ve pürüzsüz sönümlenme eğrisi. Veri akışında kırpılma yok.",
                            color = mutedGray,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // Alt Kısım: Butonlar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kaydet ve Yükle Butonu (Yansımalı Altın)
            Button(
                onClick = onSaveAndUpload,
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
                        .background(luxuryGoldBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "KAYDET VE YÜKLE",
                        color = Color(0xFF231F1E),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            // Sil ve Tekrarla Butonu (Kırmızı Çerçeveli)
            Button(
                onClick = onDiscardAndRepeat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.5.dp, Color(0xFFDC2626).copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFDF9)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "SİL VE TEKRARLA",
                    color = Color(0xFFDC2626),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun TechnicalInfoRow(label: String, value: String) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = mutedGray, fontSize = 14.sp)
        Text(value, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun RecordReviewScreenPreview() {
    AltinimSahtemi1Theme {
        RecordReviewScreen()
    }
}