package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun GoogleSignInScreen(
    onSignInSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }
    var selectedAccount by remember { mutableStateOf("") }

    // Eğer bir hesap seçildiyse ufak bir yüklenme simülasyonu yapıp ana ekrana yönlendiriyoruz
    LaunchedEffect(isLoading) {
        if (isLoading) {
            delay(1500) // 1.5 saniye yükleniyor animasyonu göster
            onSignInSuccess()
        }
    }

    // Yansımalı lüks altın gradyanı
    val luxuryGoldBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFF3E5AB),
            Color(0xFFD4AF37),
            Color(0xFFA67C1E)
        )
    )

    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5EFE6)), // Ferah şampanya-krem taban
        contentAlignment = Alignment.BottomCenter
    ) {
        // Üst Kısım Bilgilendirme Metni
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Google ile Güvenli Giriş",
                color = mutedGray,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        // Google Giriş Paneli (Lüks Bottom Sheet Tasarımı)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(
                    width = 1.5.dp,
                    color = Color(0xFFD4AF37).copy(alpha = 0.3f),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Panel Üst Çizgisi
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .background(Color(0xFFD4AF37).copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (!isLoading) {
                    // Başlık ve Google Logosu Simgesi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF5EFE6), CircleShape)
                                .border(1.dp, Color(0xFF4285F4).copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Bir hesap seçin",
                            color = darkBrownText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "altinimsahtemi.com uygulamasına devam etmek için",
                        color = mutedGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Kullanıcının Seçebileceği Hesaplar Listesi
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Hesap Seçeneği (Berna'nın hesabı)
                        AccountRow(
                            name = "Berna Çelik",
                            email = "bernacelik@gmail.com",
                            initial = "B",
                            brush = luxuryGoldBrush,
                            onClick = {
                                selectedAccount = "Berna Çelik"
                                isLoading = true
                            }
                        )

                        // 2. Hesap Seçeneği (Misafir/Alternatif hesap)
                        AccountRow(
                            name = "Berna Ödev Hesabı",
                            email = "berna.celik@ogrenci.com",
                            initial = "B",
                            brush = Brush.linearGradient(listOf(Color(0xFF4285F4), Color(0xFF1967D2))),
                            onClick = {
                                selectedAccount = "Berna Ödev Hesabı"
                                isLoading = true
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // İptal Et Butonu
                    TextButton(onClick = onCancel) {
                        Text("İptal Et", color = Color(0xFFDC2626), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                } else {
                    // Giriş Yapılıyor Yüklenme Ekranı
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 40.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFFD4AF37))
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "$selectedAccount olarak giriş yapılıyor...",
                            color = darkBrownText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// Hesap Satırı Bileşeni
@Composable
fun AccountRow(
    name: String,
    email: String,
    initial: String,
    brush: Brush,
    onClick: () -> Unit
) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5EFE6), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profil Dairesi (Degrade Dolgulu)
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(brush, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initial, color = Color(0xFF231F1E), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(name, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(email, color = mutedGray, fontSize = 13.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GoogleSignInScreenPreview() {
    AltinimSahtemi1Theme {
        GoogleSignInScreen(
            onSignInSuccess = {},
            onCancel = {}
        )
    }
}