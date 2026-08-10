package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.MainViewModel

// Kütüphane Veri Modeli - Tamamen korundu
data class RecordItem(
    val id: Int,
    val material: String,
    val objectType: String,
    val time: String,
    val details: String,
    val color: Color,
    val dateGroup: String, // "BUGÜN" veya "DÜN"
    val audioFilePath: String? = null // Bu tarama sırasında kaydedilen .m4a dosyasının tam yolu; oynatma için kullanılır
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldLibraryScreen(
    records: List<RecordItem>,
    onNavigateToRecord: () -> Unit,
    onNavigateToTab: (route: String) -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }

    // Detay penceresi için durum yönetimleri
    var selectedRecordForDetail by remember { mutableStateOf<RecordItem?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }

    // Ekrandan tamamen ayrılırken (ör. alt bar ile başka sekmeye geçilirken) çalan sesin arkada devam etmemesi için durdurulur
    DisposableEffect(Unit) {
        onDispose { viewModel.stopPlayback() }
    }

    val filters = listOf("Tümü", "24 Ayar", "22 Ayar", "14 Ayar", "Sahte")

    // Arama ve Akıllı Filtreleme İşlemi
    val filteredRecords = records.filter { record ->
        val matchesSearch = record.material.contains(searchText, ignoreCase = true) || record.objectType.contains(searchText, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Tümü" -> true
            "24 Ayar" -> record.material.contains("24K", ignoreCase = true) || record.material.contains("24 Ayar", ignoreCase = true)
            "22 Ayar" -> record.material.contains("22K", ignoreCase = true) || record.material.contains("22 Ayar", ignoreCase = true)
            "14 Ayar" -> record.material.contains("14K", ignoreCase = true) || record.material.contains("14 Ayar", ignoreCase = true)
            "Sahte" -> record.material.contains("Sahte", ignoreCase = true) ||
                    record.material.contains("Pirinç", ignoreCase = true) ||
                    record.material.contains("Tungsten", ignoreCase = true)
            else -> true
        }
        matchesSearch && matchesFilter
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
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    LibraryBottomNavItem(icon = "🏠", label = "Anasayfa", isSelected = false, onClick = { onNavigateToTab("home") })
                    LibraryBottomNavItem(icon = "🎤", label = "Kayıt", isSelected = false, onClick = { onNavigateToTab("session_setup") })
                    LibraryBottomNavItem(icon = "📂", label = "Kütüphane", isSelected = true, onClick = { onNavigateToTab("library") })
                    LibraryBottomNavItem(icon = "⚙️", label = "Ayarlar", isSelected = false, onClick = { onNavigateToTab("settings") })
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5EFE6))
        ) {
            // 1. ÜST KOYU LÜKS HEADER BÖLGESİ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(darkHeaderBrush)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kütüphane",
                            color = Color(0xFFF3E5AB),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Geçmiş akustik tarama kayıtlarınız",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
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
            }

            if (records.isEmpty()) {
                // --- BOŞ KÜTÜPHANE GÖRÜNÜMÜ ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color(0xFFFFFDF9), RoundedCornerShape(20.dp))
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📄", fontSize = 32.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Henüz kayıt yok", color = darkBrownText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "İlk kaydınızı oluşturduğunuzda burada listelenecek.",
                        color = mutedGray, fontSize = 14.sp, textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onNavigateToRecord,
                        modifier = Modifier.width(200.dp).height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(luxuryGoldBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎤", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kayıt Başlat", color = darkBrownText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            } else {
                // --- DOLU KÜTÜPHANE GÖRÜNÜMÜ ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                ) {
                    // Arama Çubuğu
                    TextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("Kayıtlarda ara...", color = mutedGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFFFFDF9),
                            unfocusedContainerColor = Color(0xFFFFFDF9),
                            focusedTextColor = darkBrownText,
                            unfocusedTextColor = darkBrownText,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = { Text("🔍", modifier = Modifier.padding(start = 12.dp)) },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Yan Tarafa Kaydırılabilen Filtre Slider Alanı (LazyRow)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filters) { filter ->
                            val isSelected = selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (isSelected) Color(0xFFD4AF37).copy(alpha = 0.2f) else Color(0xFFFFFDF9),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) Color(0xFFD4AF37) else Color(0xFFD4AF37).copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = filter,
                                    color = if (isSelected) Color(0xFFA67C1E) else mutedGray,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Kayıtlar Listesi
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)
                    ) {
                        // Bugün Grubu
                        val todayRecords = filteredRecords.filter { it.dateGroup == "BUGÜN" }
                        if (todayRecords.isNotEmpty()) {
                            item {
                                Text("BUGÜN", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            items(todayRecords) { record ->
                                GoldRecordCard(
                                    record = record,
                                    onClick = {
                                        selectedRecordForDetail = record
                                        showDetailDialog = true
                                    }
                                )
                            }
                        }

                        // Dün Grubu
                        val yesterdayRecords = filteredRecords.filter { it.dateGroup == "DÜN" }
                        if (yesterdayRecords.isNotEmpty()) {
                            item {
                                Text("DÜN", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            items(yesterdayRecords) { record ->
                                GoldRecordCard(
                                    record = record,
                                    onClick = {
                                        selectedRecordForDetail = record
                                        showDetailDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================== AKUSTİK RAPOR DİYALOG PENCERESİ ====================
    if (showDetailDialog && selectedRecordForDetail != null) {
        val record = selectedRecordForDetail!!
        val isFake = record.color == Color(0xFFDC2626)

        // Bu kaydın sesi şu an çalıyor mu? (viewModel.playingFilePath, ekranda seçili olan diyalogdaki dosyayla karşılaştırılır)
        val playingFilePath by viewModel.playingFilePath.collectAsState()
        val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()
        val isThisRecordPlaying = isAudioPlaying && playingFilePath == record.audioFilePath

        AlertDialog(
            onDismissRequest = {
                viewModel.stopPlayback()
                showDetailDialog = false
            },
            containerColor = Color(0xFFFFFDF9),
            titleContentColor = darkBrownText,
            textContentColor = mutedGray,
            title = {
                Text(text = "Akustik Analiz Detayı", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFA67C1E))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Mikrofon tını darbe frekans genliği sonuçları aşağıda listelenmiştir.", fontSize = 13.sp, color = mutedGray)

                    // Kayıt Dinleme Butonu: bu kayda ait gerçek .m4a dosyasını MainViewModel -> AudioPlayerManager üzerinden çalar/duraklatır
                    val audioFilePath = record.audioFilePath
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFD4AF37).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .clickable(enabled = audioFilePath != null) {
                                audioFilePath?.let { viewModel.togglePlayback(it) }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFD4AF37).copy(alpha = if (audioFilePath != null) 0.9f else 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isThisRecordPlaying) "⏸️" else "▶️", fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = when {
                                audioFilePath == null -> "Bu kayıt için ses dosyası bulunamadı"
                                isThisRecordPlaying -> "Kayıt çalınıyor - duraklatmak için dokun"
                                else -> "Kaydı dinlemek için dokun"
                            },
                            color = darkBrownText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.2f), thickness = 1.dp)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Materyal:", color = mutedGray, fontSize = 13.sp)
                        Text(record.material, color = darkBrownText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cisim Tipi:", color = mutedGray, fontSize = 13.sp)
                        Text(record.objectType, color = darkBrownText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Detaylar:", color = mutedGray, fontSize = 13.sp)
                        Text(record.details, color = darkBrownText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Güven Endeksi:", color = mutedGray, fontSize = 13.sp)
                        Text(if (isFake) "%24.5 (Riskli)" else "%99.1 (Kararlı)", color = if (isFake) Color(0xFFDC2626) else Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.stopPlayback()
                    showDetailDialog = false
                }) {
                    Text("Kapat", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun GoldRecordCard(
    record: RecordItem,
    onClick: () -> Unit
) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFDF9), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(record.color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, record.color, RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(record.material, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(" • ", color = mutedGray)
                    Text(record.objectType, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${record.time} • ${record.details}",
                    color = mutedGray, fontSize = 11.sp
                )
            }
        }
        Text("➔", color = Color(0xFFA67C1E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LibraryBottomNavItem(icon: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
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

@Preview(showBackground = true)
@Composable
fun GoldLibraryScreenPreview() {
    AltinimSahtemi1Theme {
        GoldLibraryScreen(
            records = listOf(
                RecordItem(1, "24 Ayar", "Külçe", "14:30", "Tam Eşleşme", Color(0xFFD4AF37), "BUGÜN"),
                RecordItem(2, "Sahte", "Ziynet", "11:15", "Düşük Frekans", Color(0xFFDC2626), "DÜN")
            ),
            onNavigateToRecord = {},
            onNavigateToTab = {},
            onNavigateToProfile = {}
        )
    }
}