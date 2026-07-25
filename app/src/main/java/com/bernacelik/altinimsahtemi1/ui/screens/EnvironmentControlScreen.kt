package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun EnvironmentControlScreen(
    material: String = "24 Ayar Altın",
    objectType: String = "Külçe",
    surface: String = "Ahmet Zemin",
    onNavigateBack: () -> Unit = {},
    onNavigateToNext: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    // Canlı desibel simülasyonu (30-33 dB arasında tatlı tatlı oynayacak)
    var currentDb by remember { mutableStateOf(31) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(400)
            currentDb = (30..33).random()
        }
    }

    // Osiloskop dalgasının akması için sonsuz animasyon zamanlayıcısı
    val infiniteTransition = rememberInfiniteTransition(label = "oscilloscope")
    val phaseShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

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

                // Adım Çizgisi ve Bilgisi (Adım 2/3)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.66f)
                                .fillMaxHeight()
                                .background(Color(0xFFD4AF37))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Adım 2/3 • Ortam Kontrolü",
                        color = Color(0xFFF3E5AB).copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ortam Kontrolü",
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
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Desibel Ölçüm Çemberi
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color(0xFFFFFDF9), CircleShape)
                    .border(2.dp, Color(0xFF10B981), CircleShape), // Dengeli durumu belirten yeşil halka
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$currentDb",
                        color = darkBrownText,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "dB",
                        color = mutedGray,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "ORTAM SEVİYESİ • DENGELİ",
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 2. Gerçek Zamanlı Osiloskop Alanı
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "GERÇEK ZAMANLI OSİLOSKOP • 44.1 kHz",
                    color = mutedGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Tasarımdaki şık dalgalı kutu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFFFFFDF9), RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    val width = size.width
                    val height = size.height
                    val path = Path()

                    // Canlı hareket eden sinüs dalgası çizimi
                    path.moveTo(0f, height / 2)
                    for (x in 0..width.toInt() step 5) {
                        val y = (height / 2) + sin((x.toFloat() / width * 4 * Math.PI.toFloat()) + phaseShift) * 15f
                        path.lineTo(x.toFloat(), y)
                    }

                    drawPath(
                        path = path,
                        color = Color(0xFF10B981), // Tasarımdaki yeşil ses izi dalgası
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // "Ortam sessiz" Onay Kutusu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10B981).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Ortam sessiz - ses analizi için hazır", color = Color(0xFF10B981), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Arka plan gürültü tabanı: -84dBFS",
                color = mutedGray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Kayda Geç Butonu (Yansımalı Altın Degrade Tasarım)
            Button(
                onClick = onNavigateToNext,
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
                        text = "Kayda Geç",
                        color = Color(0xFF231F1E),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EnvironmentControlScreenPreview() {
    AltinimSahtemi1Theme {
        EnvironmentControlScreen()
    }
}