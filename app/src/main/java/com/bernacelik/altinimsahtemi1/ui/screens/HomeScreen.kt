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

@Composable
fun HomeScreen(
    records: List<RecordItem>,
    onNavigateToSetup: () -> Unit,
    onNavigateToTab: (route: String) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    var showGlobalAnalysisDialog by remember { mutableStateOf(false) }

    val totalRecordsCount = records.size
    val count24K = records.count { it.material.contains("24K", ignoreCase = true) || it.material.contains("24 Ayar", ignoreCase = true) }
    val count22K = records.count { it.material.contains("22K", ignoreCase = true) || it.material.contains("22 Ayar", ignoreCase = true) }
    val count14K = records.count { it.material.contains("14K", ignoreCase = true) || it.material.contains("14 Ayar", ignoreCase = true) }
    val countFake = records.count { it.material.contains("Sahte", ignoreCase = true) || it.material.contains("Pirinç", ignoreCase = true) || it.material.contains("Tungsten", ignoreCase = true) }

    val successRate = if (totalRecordsCount > 0) {
        ((totalRecordsCount - countFake).toFloat() / totalRecordsCount * 100).toInt()
    } else {
        100
    }

    // Welcome ve Login ekranlarıyla birebir aynı yansımalı lüks altın gradyanı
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

    Scaffold(
        containerColor = Color(0xFFF5EFE6), // İç sayfaların genel ferah krem tabanı
        bottomBar = {
            Surface(
                color = Color(0xFFFFFDF9),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    HomeBottomNavItem(icon = "🏠", label = "Anasayfa", isSelected = true, onClick = { onNavigateToTab("home") })
                    HomeBottomNavItem(icon = "🎤", label = "Kayıt", isSelected = false, onClick = { onNavigateToTab("session_setup") })
                    HomeBottomNavItem(icon = "📂", label = "Kütüphane", isSelected = false, onClick = { onNavigateToTab("library") })
                    HomeBottomNavItem(icon = "⚙️", label = "Ayarlar", isSelected = false, onClick = { onNavigateToTab("settings") })
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Merhaba, Can",
                                color = Color(0xFFF3E5AB),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "4 Günlük akustik tarama serisine sahipsin!",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }

                        // Sağ üst köşede yansımalı altın çerçeveli "C" harfli profil butonu
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(Color(0xFFF3E5AB), Color(0xFFD4AF37))),
                                    shape = CircleShape
                                )
                                .padding(2.dp) // Çerçeve payı
                                .clip(CircleShape)
                                .background(Color(0xFF1D1917))
                                .clickable { onNavigateToProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "C",
                                color = Color(0xFFF3E5AB),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Header İçindeki Günün Hedefleri Kartı
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9).copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Günün Hedefleri", color = Color(0xFFF3E5AB), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Tamamlanan: $totalRecordsCount Analiz", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Güvenilirlik Oranı: %$successRate", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFFD4AF37).copy(alpha = 0.25f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🛡️", fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            // 2. ALT FERAH KREM / ŞAMPANYA İÇERİK ALANI
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5EFE6))
                    .padding(24.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // İstatistik Kartları Satırı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Toplam Tarama", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("$totalRecordsCount", color = darkBrownText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Aktif Veri", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Başarı Skoru", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("%$successRate", color = darkBrownText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Doğrulanmış", color = Color(0xFFA67C1E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Koleksiyon Kategorileri Alanı
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Koleksiyon Kategorileri", color = darkBrownText, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                        Text(
                            text = "Analizleri gör",
                            color = Color(0xFFA67C1E),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showGlobalAnalysisDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeCategoryRow(icon = "🌟", title = "24 Ayar Altın", count = "$count24K Kayıt")
                        HomeCategoryRow(icon = "💎", title = "22 Ayar Altın", count = "$count22K Kayıt")
                        HomeCategoryRow(icon = "💵", title = "14 Ayar Altın", count = "$count14K Kayıt", subtitle = "Doğrulanmış kalite")
                        HomeCategoryRow(icon = "⚠️", title = "Sahte / Şüpheli", count = "$countFake Kayıt", subtitle = "Yüksek riskli tarama", isAlert = true)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Yeni Kayıt Oturumu Başlat Butonu (Yansımalı Altın Degrade)
                    Button(
                        onClick = onNavigateToSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎙️", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Yeni Kayıt Oturumu Başlat", color = Color(0xFF231F1E), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Donanım: Dahili Mikrofon (Aktif • 44.1 kHz)",
                        color = mutedGray,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    if (showGlobalAnalysisDialog) {
        AlertDialog(
            onDismissRequest = { showGlobalAnalysisDialog = false },
            containerColor = Color(0xFFFFFDF9),
            titleContentColor = darkBrownText,
            textContentColor = mutedGray,
            title = {
                Text(text = "Genel Akustik Analiz Raporu", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFA67C1E))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Kütüphanenizde biriken tüm akustik tarama oturumlarının istatistiksel dağılımı aşağıda özetlenmiştir.",
                        fontSize = 13.sp,
                        color = mutedGray
                    )
                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.2f), thickness = 1.dp)

                    HomeScreenAnalysisRow(label = "Toplam Taranan:", value = "$totalRecordsCount Cisim")
                    HomeScreenAnalysisRow(label = "24 Ayar Dağılımı:", value = "%${if (totalRecordsCount > 0) (count24K * 100 / totalRecordsCount) else 0}")
                    HomeScreenAnalysisRow(label = "22 Ayar Dağılımı:", value = "%${if (totalRecordsCount > 0) (count22K * 100 / totalRecordsCount) else 0}")
                    HomeScreenAnalysisRow(label = "14 Ayar Dağılımı:", value = "%${if (totalRecordsCount > 0) (count14K * 100 / totalRecordsCount) else 0}")
                    HomeScreenAnalysisRow(
                        label = "Saptanan Sahte/Riskli:",
                        value = "$countFake Adet",
                        valueColor = if (countFake > 0) Color(0xFFDC2626) else Color(0xFF10B981)
                    )

                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.2f), thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Genel Güvenlik Skoru:", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "%$successRate",
                            color = if (successRate < 70) Color(0xFFDC2626) else Color(0xFF10B981),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGlobalAnalysisDialog = false }) {
                    Text("Kapat", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun HomeCategoryRow(icon: String, title: String, count: String, subtitle: String? = null, isAlert: Boolean = false) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFFDF9))
            .border(1.dp, if (isAlert) Color(0xFFDC2626).copy(alpha = 0.3f) else Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isAlert) Color(0xFFFEE2E2) else Color(0xFFD4AF37).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (subtitle != null) {
                    Text(subtitle, color = if (isAlert) Color(0xFFDC2626) else mutedGray, fontSize = 12.sp)
                }
            }
        }
        Text(count, color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HomeBottomNavItem(icon: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val activeColor = Color(0xFFA67C1E)
    val inactiveColor = Color(0xFF7A7267)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Text(icon, fontSize = 22.sp, color = if (isSelected) activeColor else inactiveColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isSelected) activeColor else inactiveColor,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun HomeScreenAnalysisRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = mutedGray, fontSize = 13.sp)
        Text(
            text = value,
            color = if (valueColor == Color.Unspecified) darkBrownText else valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}