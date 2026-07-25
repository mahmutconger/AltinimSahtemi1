package com.bernacelik.altinimsahtemi1.ui.screens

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.ui.theme.*

@Composable
fun SessionSetupScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToEnvironmentControl: (material: String, objectType: String, surface: String) -> Unit = { _, _, _ -> },
    onNavigateToProfile: () -> Unit = {}
) {
    // Tasarımdaki varsayılan seçimleri önceden aktif ediyoruz (24K, Gram, Mermer)
    var selectedMaterial by remember { mutableStateOf("24K") }
    var selectedObjectType by remember { mutableStateOf("Gram") }
    var selectedSurface by remember { mutableStateOf("Mermer") }

    val materials = listOf("24K", "22K", "14K", "Pirinç", "Tungsten")
    val objectTypes = listOf("Çeyrek", "Gram", "Bilezik", "Yüzük")
    val surfaces = listOf("Mermer", "Ahşap", "Cam")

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
                // Üst Kısım: Kapat simgesi, Başlık ve Sağdaki Profil Butonu ("C" Harfi)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "✕",
                            color = Color(0xFFF3E5AB),
                            fontSize = 20.sp,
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

                    // Yansımalı altın çerçeveli "C" harfli profil butonu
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

                // Adım Çizgisi ve Bilgisi (Adım 1/3)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.33f)
                                .fillMaxHeight()
                                .background(Color(0xFFD4AF37))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Adım 1/3 • Ortam Kurulumu",
                        color = Color(0xFFF3E5AB).copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Başlıklar ve Açıklama
                Text(
                    text = "Oturum Kurulumu",
                    color = Color(0xFFF3E5AB),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Yüksek sadakatli kayıt için yakalama parametrelerini tanımlayın.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // 2. ALT FORM VE SEÇİM ALANLARI (Krem zemin üstü)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // 1. MATERYAL SEÇİM ALANI
            Text(
                text = "MATERYAL",
                color = mutedGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                materials.take(4).forEach { material ->
                    SelectableChip(
                        text = material,
                        isSelected = selectedMaterial == material,
                        onClick = { selectedMaterial = material }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                SelectableChip(
                    text = materials[4], // Tungsten
                    isSelected = selectedMaterial == materials[4],
                    onClick = { selectedMaterial = materials[4] }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. NESNE TÜRÜ SEÇİM ALANI
            Text(
                text = "NESNE TÜRÜ",
                color = mutedGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                objectTypes.forEach { type ->
                    SelectableChip(
                        text = type,
                        isSelected = selectedObjectType == type,
                        onClick = { selectedObjectType = type }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. DARBE YÜZEYİ SEÇİM ALANI
            Text(
                text = "DARBE YÜZEYİ",
                color = mutedGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                surfaces.forEach { surface ->
                    SelectableChip(
                        text = surface,
                        isSelected = selectedSurface == surface,
                        onClick = { selectedSurface = surface }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // İleri Butonu (Yansımalı Altın Degrade Tasarım)
            Button(
                onClick = {
                    onNavigateToEnvironmentControl(selectedMaterial, selectedObjectType, selectedSurface)
                },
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
                        text = "İleri: Çevre Kontrolü",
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

// Seçilebilir Özel Filtre Buton Bileşeni (Lükse Uyumlu Chip)
@Composable
fun SelectableChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isSelected) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color(0xFFFFFDF9),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.5.dp,
                color = if (isSelected) Color(0xFFD4AF37) else Color(0xFFD4AF37).copy(alpha = 0.25f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color(0xFFA67C1E) else Color(0xFF7A7267),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SessionSetupScreenPreview() {
    AltinimSahtemi1Theme {
        SessionSetupScreen()
    }
}