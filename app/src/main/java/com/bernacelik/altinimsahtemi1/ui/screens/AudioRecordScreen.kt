package com.bernacelik.altinimsahtemi1.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.MainViewModel

@Composable
fun AudioRecordScreen(
    material: String = "24 Ayar Altın",
    objectType: String = "Külçe",
    surface: String = "Zemin",
    onNavigateBack: () -> Unit = {},
    onNavigateToReview: (duration: String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    val isRecording by viewModel.isRecording.collectAsState()
    val seconds by viewModel.recordingSeconds.collectAsState()
    val milliseconds by viewModel.recordingMilliseconds.collectAsState()
    // Mikrofondan MediaRecorder.getMaxAmplitude() ile okunan gerçek, yaklaşık dB seviyesi (0..120)
    val recordingAmplitudeDb by viewModel.recordingAmplitudeDb.collectAsState()

    // ==================== MİKROFON RUNTIME İZNİ (RECORD_AUDIO) ====================
    // İzin isteme/gerekçe/kalıcı-red mantığı AudioRecordScreen ve EnvironmentControlScreen arasında
    // MicrophonePermission.kt içinde paylaşılır (her iki ekran da gerçekten mikrofona erişir).
    val context = LocalContext.current
    val micPermission = rememberMicrophonePermissionState()
    val micPermissionUiState = micPermission.uiState

    // Kayıt sırasında ekran arka plana atılır/kapatılırsa mikrofonun sonsuza dek açık kalmaması için:
    // Composable kompozisyondan kaldırıldığında hâlâ kayıttaysa ViewModel'e kaydı durdurmasını söylüyoruz.
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.isRecording.value) {
                viewModel.stopRecording()
            }
        }
    }

    val formattedTime = String.format("%02d:%02d:%02d", seconds / 60, seconds % 60, milliseconds / 10)

    // Ses Dalgası Görselleştirmesi: artık sabit bir animasyon değil, gerçek mikrofon genliğinden (dB) türetiliyor
    val amplitudeRatio = (recordingAmplitudeDb / 90f).coerceIn(0f, 1f)
    val targetWaveHeight1 = if (isRecording) 15f + amplitudeRatio * 55f else 15f
    val targetWaveHeight2 = if (isRecording) 20f + amplitudeRatio * 65f else 20f
    val waveHeight1 by animateFloatAsState(targetValue = targetWaveHeight1, animationSpec = tween(120), label = "h1")
    val waveHeight2 by animateFloatAsState(targetValue = targetWaveHeight2, animationSpec = tween(120), label = "h2")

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
                                .clickable {
                                    // Kayıt hâlâ sürüyorsa önce düzgünce durdurulur (dosyayı diskte tutarak),
                                    // ardından sonuç ekranına hiç gidilmeden terk edilen .m4a dosyası silinir.
                                    if (viewModel.isRecording.value) {
                                        viewModel.stopRecording()
                                    }
                                    viewModel.deleteLastRecordedFile()
                                    onNavigateBack()
                                }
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

            if (micPermissionUiState != MicrophonePermissionUiState.GRANTED) {
                // Mikrofon izni yokken kayıt arayüzü yerine izin isteme paneli gösterilir
                MicrophonePermissionRequiredPanel(
                    uiState = micPermissionUiState,
                    luxuryGoldBrush = luxuryGoldBrush,
                    darkBrownText = darkBrownText,
                    mutedGray = mutedGray,
                    onRequestPermission = micPermission.requestPermission,
                    onOpenSettings = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            } else {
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
                                    viewModel.stopRecording()
                                    onNavigateToReview(formattedTime)
                                } else {
                                    viewModel.startRecording()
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