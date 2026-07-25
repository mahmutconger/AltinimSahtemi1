package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.R

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // Görseldeki altın tonuyla birebir uyumlu lüks altın gradyanı
    val goldAccentBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFF3E5AB),
            Color(0xFFD4AF37),
            Color(0xFFA67C1E)
        )
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Arka Plan: Üzerinde yazı olmayan kendi hazırladığın lüks görsel
        Image(
            painter = painterResource(id = R.drawable.welcome_bg), // Görselinin adı
            contentDescription = "Lüks Karşılama Arka Planı",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Üzerine kodla yazılan başlıklar ve butonlar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Üst Kısım: Altın Sarısı Başlık ve Alt Başlık
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Şık üst minik altın çizgi detayı
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(goldAccentBrush)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ALTINIM SAHTE Mİ? Başlığı (Altın Renkli)
                Text(
                    text = "ALTINIM\nSAHTE Mİ?",
                    color = Color(0xFFF3E5AB), // Parlak altın sarısı
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Altın rengi alt açıklama yazısı
                Text(
                    text = "ALTININ GERÇEĞİNİ GÜVENLE ÖĞREN",
                    color = Color(0xFFD4AF37), // Klasik altın rengi
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Boşluk (Orta kısımdaki yüzük görselinin net görünmesi için)
            Spacer(modifier = Modifier.weight(1f))

            // Alt Kısım: Uyumlu Altın Renkli Butonlar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Giriş Yap Butonu (Dolu Altın Tonu)
                Button(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(goldAccentBrush)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "GİRİŞ YAP",
                            color = Color(0xFF231F1E), // Koyu zemin üstüne şık kontrast
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                // Hesap Oluştur Butonu (Altın Çerçeveli Şeffaf Tasarım)
                Button(
                    onClick = onNavigateToRegister,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "HESAP OLUŞTUR",
                        color = Color(0xFFF3E5AB),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen(
        onNavigateToLogin = {},
        onNavigateToRegister = {}
    )
}