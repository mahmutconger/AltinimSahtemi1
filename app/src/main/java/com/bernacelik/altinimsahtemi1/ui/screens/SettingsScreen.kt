package com.bernacelik.altinimsahtemi1.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLogout: () -> Unit = {},
    onNavigateToTab: (route: String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // --- DURUM YÖNETİMLERİ (STATES) ---
    var isNotificationsEnabled by remember { mutableStateOf(true) }
    var isAutoSyncEnabled by remember { mutableStateOf(true) }
    var currentLanguage by remember { mutableStateOf("Türkçe") }
    var currentGain by remember { mutableStateOf(12) }

    // Bottom Sheet ve Diyalog Kontrolleri
    var showCalibrationSheet by remember { mutableStateOf(false) }
    var showGainSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val selectedTab = "Ayarlar"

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

    // --- DİL ÇEVİRİ SÖZLÜĞÜ ---
    val isTr = currentLanguage == "Türkçe"
    val tSettings = if (isTr) "Ayarlar" else "Settings"
    val tHardware = if (isTr) "DONANIM" else "HARDWARE"
    val tPreferences = if (isTr) "TERCİHLER" else "PREFERENCES"
    val tPrivacySection = if (isTr) "GİZLİLİK" else "PRIVACY"
    val tMicCalib = if (isTr) "Mikrofon Kalibrasyonu" else "Microphone Calibration"
    val tGain = if (isTr) "Kazanç varsayılanı" else "Default Gain"
    val tNotifications = if (isTr) "Bildirimler" else "Notifications"
    val tAutoSync = if (isTr) "Otomatik senkronizasyon" else "Auto-Sync"
    val tLanguage = if (isTr) "Dil" else "Language"
    val tPrivacyPolicy = if (isTr) "Gizlilik politikası" else "Privacy Policy"
    val tDeleteAccount = if (isTr) "Hesabı sil" else "Delete Account"
    val tLogout = if (isTr) "ÇIKIŞ YAP" else "SIGN OUT"
    val tUpdated = if (isTr) "Güncel" else "Calibrated"

    Scaffold(
        containerColor = Color(0xFFF5EFE6), // Ferah şampanya-krem taban
        bottomBar = {
            Surface(
                color = Color(0xFFFFFDF9),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsModernNavItem(icon = "🏠", label = if (isTr) "Anasayfa" else "Home", isSelected = false, onClick = { onNavigateToTab("home") })
                    SettingsModernNavItem(icon = "🎤", label = if (isTr) "Kayıt" else "Record", isSelected = false, onClick = { onNavigateToTab("session_setup") })
                    SettingsModernNavItem(icon = "📂", label = if (isTr) "Kütüphane" else "Library", isSelected = false, onClick = { onNavigateToTab("library") })
                    SettingsModernNavItem(icon = "⚙️", label = if (isTr) "Ayarlar" else "Settings", isSelected = true, onClick = { onNavigateToTab("settings") })
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5EFE6))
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
                    Text(
                        text = tSettings,
                        color = Color(0xFFF3E5AB),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Kullanıcı Profil Kartı (Header içinde şık duruş)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFDF9).copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .clickable { onNavigateToProfile() }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(Color(0xFFF3E5AB), Color(0xFFD4AF37))),
                                    shape = CircleShape
                                )
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1D1917)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("C", color = Color(0xFFF3E5AB), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Can Yılmaz", color = Color(0xFFF3E5AB), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("can@ornek.com", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        Text("➔", color = Color(0xFFF3E5AB), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. ALT İÇERİK ALANI (Krem zemin üstü)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // DONANIM BÖLÜMÜ
                SettingsSectionHeader(tHardware)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    Column {
                        SettingsRow(
                            icon = "🎙️",
                            title = tMicCalib,
                            titleColor = darkBrownText,
                            modifier = Modifier.clickable { showCalibrationSheet = true },
                            rightContent = {
                                Text(tUpdated, color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        )
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f), thickness = 1.dp)
                        SettingsRow(
                            icon = "🎚️",
                            title = tGain,
                            titleColor = darkBrownText,
                            modifier = Modifier.clickable { showGainSheet = true },
                            rightContent = {
                                Text("+$currentGain dB", color = darkBrownText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // TERCİHLER BÖLÜMÜ
                SettingsSectionHeader(tPreferences)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    Column {
                        SettingsRow(icon = "🔔", title = tNotifications, titleColor = darkBrownText, rightContent = {
                            Switch(
                                checked = isNotificationsEnabled,
                                onCheckedChange = {
                                    isNotificationsEnabled = it
                                    Toast.makeText(
                                        context,
                                        if (it) "Bildirimler açıldı" else "Bildirimler kapatıldı",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF231F1E),
                                    checkedTrackColor = Color(0xFFD4AF37),
                                    uncheckedThumbColor = mutedGray,
                                    uncheckedTrackColor = Color(0xFFF5EFE6)
                                )
                            )
                        })
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f), thickness = 1.dp)
                        SettingsRow(icon = "☁️", title = tAutoSync, titleColor = darkBrownText, rightContent = {
                            Switch(
                                checked = isAutoSyncEnabled,
                                onCheckedChange = {
                                    isAutoSyncEnabled = it
                                    Toast.makeText(
                                        context,
                                        if (it) "Otomatik senkronizasyon açıldı" else "Otomatik senkronizasyon kapatıldı",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF231F1E),
                                    checkedTrackColor = Color(0xFFD4AF37),
                                    uncheckedThumbColor = mutedGray,
                                    uncheckedTrackColor = Color(0xFFF5EFE6)
                                )
                            )
                        })
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f), thickness = 1.dp)
                        SettingsRow(
                            icon = "🌐",
                            title = tLanguage,
                            titleColor = darkBrownText,
                            modifier = Modifier.clickable { showLanguageSheet = true },
                            rightContent = {
                                Text(currentLanguage, color = darkBrownText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // GİZLİLİK BÖLÜMÜ
                SettingsSectionHeader(tPrivacySection)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    Column {
                        SettingsRow(
                            icon = "📄",
                            title = tPrivacyPolicy,
                            titleColor = darkBrownText,
                            modifier = Modifier.clickable { showPrivacyDialog = true },
                            rightContent = {
                                Text("➔", color = Color(0xFFA67C1E), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        )
                        HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f), thickness = 1.dp)
                        SettingsRow(
                            icon = "🗑️",
                            title = tDeleteAccount,
                            titleColor = Color(0xFFDC2626),
                            modifier = Modifier.clickable { showDeleteAccountDialog = true },
                            rightContent = {
                                Text("➔", color = Color(0xFFDC2626), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Çıkış Yap Butonu (Yansımalı Altın Degrade Tasarım)
                Button(
                    onClick = onLogout,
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
                            text = tLogout,
                            color = Color(0xFF231F1E),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // ==================== BOTTOM SHEETS & ALERTS ====================

    if (showCalibrationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCalibrationSheet = false },
            containerColor = Color(0xFFFFFDF9),
            contentColor = darkBrownText
        ) {
            var calibProgress by remember { mutableStateOf(0f) }
            var isCalibrating by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = if (isTr) "Mikrofon Kalibrasyonu" else "Microphone Calibration", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkBrownText)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = if (isTr) "Ortam gürültüsünü ölçmek ve frekans sönümlenme testini optimize etmek için lütfen sessiz bir ortamda kalın." else "Please remain quiet to let the device analyze background frequency.", fontSize = 14.sp, color = mutedGray, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(32.dp))
                LinearProgressIndicator(progress = { calibProgress }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFFD4AF37), trackColor = Color(0xFFF5EFE6))
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = if (isCalibrating) "${(calibProgress * 100).toInt()}%" else "Ready", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        if (!isCalibrating) {
                            isCalibrating = true
                            coroutineScope.launch {
                                for (i in 1..100) {
                                    delay(20)
                                    calibProgress = i / 100f
                                }
                                showCalibrationSheet = false
                                Toast.makeText(context, if (isTr) "Mikrofon kalibrasyonu başarıyla tamamlandı!" else "Microphone calibrated successfully!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(luxuryGoldBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = if (isCalibrating) (if (isTr) "Kalibre Ediliyor..." else "Calibrating...") else (if (isTr) "Kalibrasyonu Başlat" else "Start Calibration"), color = darkBrownText, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    if (showGainSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGainSheet = false },
            containerColor = Color(0xFFFFFDF9),
            contentColor = darkBrownText
        ) {
            var sliderValue by remember { mutableStateOf(currentGain.toFloat()) }

            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = tGain, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkBrownText)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = if (isTr) "Akustik kayıtlar esnasında mikrofondan alınacak kazanç desibel değerini manuel olarak tanımlayın." else "Manually adjust default hardware decibel booster for recordings.", fontSize = 14.sp, color = mutedGray, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(32.dp))
                Text(text = "+${sliderValue.toInt()} dB", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA67C1E))
                Spacer(modifier = Modifier.height(16.dp))
                Slider(value = sliderValue, onValueChange = { sliderValue = it }, valueRange = 0f..24f, steps = 24, colors = SliderDefaults.colors(thumbColor = Color(0xFFD4AF37), activeTrackColor = Color(0xFFD4AF37), inactiveTrackColor = Color(0xFFF5EFE6)))

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        currentGain = sliderValue.toInt()
                        showGainSheet = false
                        Toast.makeText(context, if (isTr) "Kazanç değeri +${currentGain}dB olarak ayarlandı." else "Gain updated to +${currentGain}dB.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(luxuryGoldBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isTr) "Değeri Kaydet" else "Save Value", color = darkBrownText, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            containerColor = Color(0xFFFFFDF9),
            contentColor = darkBrownText
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(text = tLanguage, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = darkBrownText, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth().clickable { currentLanguage = "Türkçe"; showLanguageSheet = false; Toast.makeText(context, "Dil Türkçe olarak değiştirildi.", Toast.LENGTH_SHORT).show() }.padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Türkçe (TR)", color = darkBrownText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    if (currentLanguage == "Türkçe") Text("✓", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.2f))

                Row(modifier = Modifier.fillMaxWidth().clickable { currentLanguage = "English"; showLanguageSheet = false; Toast.makeText(context, "Language set to English.", Toast.LENGTH_SHORT).show() }.padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("English (EN)", color = darkBrownText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    if (currentLanguage == "English") Text("✓", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = Color(0xFFFFFDF9),
            titleContentColor = darkBrownText,
            textContentColor = mutedGray,
            title = { Text(text = tPrivacyPolicy, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFA67C1E)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(text = if (isTr) "1. AudioCollect, altınınızın çıkardığı akustik tını rezonanslarını analiz ederek, sistem kütüphanesindeki orijinal darphane kalıpları ile eşleştirir.\n\n2. Kaydedilen hiçbir ses verisi rızanız dışında üçüncü şahıslarla paylaşılmaz ve bulut yedeklemelerimiz uçtan uca şifrelenir.\n\n3. [ÖNEMLİ UYARI]: Bu uygulama %100 oranında bir finansal veya fiziksel kesinlik taahhüt etmez." else "1. AudioCollect processes acoustic resonance patterns...", fontSize = 13.sp, lineHeight = 18.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(if (isTr) "Okudum, Anladım" else "Dismiss", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = Color(0xFFFFFDF9),
            titleContentColor = Color(0xFFDC2626),
            textContentColor = mutedGray,
            title = { Text(text = if (isTr) "Hesabınızı Silmek İstediğinize Emin misiniz?" else "Permanently Delete Account?", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text(text = if (isTr) "Bu işlem geri alınamaz." else "This action is irreversible.", fontSize = 13.sp) },
            dismissButton = { TextButton(onClick = { showDeleteAccountDialog = false }) { Text(if (isTr) "Vazgeç" else "Cancel", color = darkBrownText) } },
            confirmButton = {
                TextButton(onClick = { showDeleteAccountDialog = false; onLogout() }) { Text(if (isTr) "Evet, Hesabımı Sil" else "Delete Permanent", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold) }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(text: String) {
    val mutedGray = Color(0xFF7A7267)
    Text(text = text, color = mutedGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

@Composable
fun SettingsRow(icon: String, title: String, modifier: Modifier = Modifier, titleColor: Color = Color(0xFF231F1E), rightContent: @Composable () -> Unit) {
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = titleColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        rightContent()
    }
}

@Composable
fun SettingsModernNavItem(icon: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val mutedGray = Color(0xFF7A7267)
    val darkBrownText = Color(0xFF231F1E)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color.Transparent)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) Color(0xFFD4AF37).copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 18.sp)
            if (isSelected) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = darkBrownText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AltinimSahtemi1Theme {
        SettingsScreen()
    }
}