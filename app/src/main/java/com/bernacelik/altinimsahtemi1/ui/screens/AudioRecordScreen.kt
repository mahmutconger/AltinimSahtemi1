package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AudioRecordScreen(
    material: String = "24 Ayar Altın",
    objectType: String = "Külçe",
    surface: String = "Zemin",
    onNavigateBack: () -> Unit = {},
    onNavigateToReview: (duration: String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    var isRecording by remember { mutableStateOf(false) }
    var seconds by remember { mutableStateOf(0) }
    var milliseconds by remember { mutableStateOf(0) }

    // Kronometre Sayacı
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                delay(10)
                milliseconds += 10
                if (milliseconds >= 1000) {
                    seconds++
                    milliseconds = 0
                }
            }
        }
    }

    val formattedTime = String.format("%02d:%02d:%02d", seconds / 60, seconds % 60, milliseconds / 10)

    // Canlı Ses Dalgası Simülasyonu için Değerler
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveHeight1 by infiniteTransition.animateFloat(
        initialValue = 15f, targetValue = if (isRecording) 50f else 15f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse), label = "h1"
    )
    val waveHeight2 by infiniteTransition.animateFloat(
        initialValue = 25f, targetValue = if (isRecording) 70f else 25f,
        animationSpec = infiniteRepeatable(tween(300, easing = LinearEasing), RepeatMode.Reverse), label = "h2"
    )

    // Yansımalı lüks altın gradyanı (Butonlar ve vurgular için)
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
            .verticalScroll(rememberScrollState())
    ) {
        // 1. ÜST KOYU LÜKS HEADER BÖLGESİ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(darkHeaderBrush)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column {
                // Üst Bar: Geri oku, Başlık ve Yansımalı Altın Çerçeveli Profil Butonu ("C" Harfi)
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
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { onNavigateBack() }
                                .padding(end = 16.dp)
                        )
                        Text(
                            text = "Altınım Sahtemi",
                            color = Color.White,
                            fontSize = 18.sp,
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

                Spacer(modifier = Modifier.height(20.dp))

                // Adım Çizgisi (Adım 3/3)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.2f))) {
                        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight().background(Color(0xFFD4AF37)))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Adım 3/3 • Akustik Kayıt",
                        color = Color(0xFFF3E5AB).copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Akustik Kayıt",
                    color = Color(0xFFF3E5AB),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. ALT İÇERİK ALANI (Krem zemin üstü)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Seçilen Parametrelerin Rozetleri (Chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgeChip(text = material)
                BadgeChip(text = objectType)
                BadgeChip(text = surface)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ses Dalgası Paneli
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFFFFDF9), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(waveHeight1, waveHeight2, waveHeight1 * 1.2f, waveHeight2 * 0.8f, waveHeight1).forEach { height ->
                        Box(
                            modifier = Modifier
                                .size(6.dp, height.dp)
                                .background(Color(0xFFD4AF37), RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Telefonu 45° açıyla, 15 cm uzaklıkta tutun",
                color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "15 CM • 45° AÇI • CH-1 STEREO",
                color = mutedGray, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Kronometre
            Text(
                text = formattedTime,
                color = darkBrownText, fontSize = 48.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• CANLI GİRİŞ • KAZANÇ +12dB • 44.1kHz",
                color = mutedGray, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Büyük Kayıt Tetikleme Butonu (Yansımalı Altın Degrade Tasarım)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = luxuryGoldBrush,
                            shape = CircleShape
                        )
                        .clickable {
                            if (isRecording) {
                                isRecording = false
                                onNavigateToReview(formattedTime)
                            } else {
                                seconds = 0
                                milliseconds = 0
                                isRecording = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Ortadaki Yuvarlak / Kare İkon
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF231F1E), if (isRecording) RoundedCornerShape(6.dp) else CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isRecording) "KAYDI DURDURMAK İÇİN DOKUN" else "KAYDA BAŞLAMAK İÇİN DOKUN",
                    color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun BadgeChip(text: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFFFFDF9), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = text, color = Color(0xFF231F1E), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true)
@Composable
fun AudioRecordScreenPreview() {
    AltinimSahtemi1Theme {
        AudioRecordScreen()
    }
}