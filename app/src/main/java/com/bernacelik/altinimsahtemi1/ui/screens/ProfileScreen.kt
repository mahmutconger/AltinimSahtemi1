package com.bernacelik.altinimsahtemi1.ui.screens

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.ProfileViewModel

// "Ad Soyad", "E-posta" ve "Telefon" satırlarındaki ✏️ butonlarının hangi alanı düzenleyeceğini belirtir
private enum class EditableField(val label: String) {
    NAME("Ad Soyad"), EMAIL("E-posta"), PHONE("Telefon")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    recordCount: Int = 12,
    isKuyumcu: Boolean = true,
    onNavigateBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current

    val userRole = if (isKuyumcu) "Kuyumcu Üye" else "Bireysel Kullanıcı"
    val groupLabel = if (isKuyumcu) "Kuyumcu" else "Bireysel"

    // Ad/e-posta/telefon/profil fotoğrafı artık DataStore'dan okunuyor; süreç kapansa veya ekran döndürülse de kaybolmaz
    val userProfile by viewModel.userProfile.collectAsState()
    var isTwoFactorEnabled by remember { mutableStateOf(true) }

    // Düzenleme diyaloğu: hangi alanın düzenlendiğini (null = kapalı) ve o an yazılan taslak metni tutar
    var editingField by remember { mutableStateOf<EditableField?>(null) }
    var editDialogValue by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) viewModel.updateProfileImage(uri) }
    )

    val bitmap = remember(userProfile.profileImageUri) {
        userProfile.profileImageUri?.let { uriString ->
            try {
                val uri = Uri.parse(uriString)
                if (Build.VERSION.SDK_INT < 28) {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                }
            } catch (e: Exception) { null }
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
                // Üst Bar (Geri tuşu ve başlık)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "←",
                        color = Color(0xFFF3E5AB),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateBack() }
                            .padding(end = 16.dp)
                    )
                    Text("Profil Bilgileri", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Profil Fotoğrafı ve Bilgileri Alanı (Header içinde şık duruş)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, Color(0xFFD4AF37), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .background(
                                        brush = Brush.linearGradient(listOf(Color(0xFFF3E5AB), Color(0xFFD4AF37))),
                                        shape = CircleShape
                                    )
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D1917)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userProfile.name.firstOrNull()?.uppercase() ?: "?",
                                    color = Color(0xFFF3E5AB), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(userProfile.name, color = Color(0xFFF3E5AB), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(userRole, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 2. ALT İÇERİK ALANI (Krem zemin üstü)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // İstatistik Kartları Satırı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProfileStatCard(modifier = Modifier.weight(1f), count = "$recordCount", label = "Toplam Tarama")
                ProfileStatCard(modifier = Modifier.weight(1f), count = groupLabel, label = "Üye Grubu")
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text("KİŞİSEL BİLGİLER", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EditableProfileInfoRow("Ad Soyad", userProfile.name) {
                        editingField = EditableField.NAME
                        editDialogValue = userProfile.name
                    }
                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f))
                    EditableProfileInfoRow("E-posta", userProfile.email) {
                        editingField = EditableField.EMAIL
                        editDialogValue = userProfile.email
                    }
                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f))
                    EditableProfileInfoRow("Telefon", userProfile.phone) {
                        editingField = EditableField.PHONE
                        editDialogValue = userProfile.phone
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text("HESAP GÜVENLİĞİ", color = mutedGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            ) {
                Column {
                    ProfileSettingsRow("🔒", "Şifre Değiştir") { }
                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.15f))
                    ProfileSettingsRow("🛡️", "İki Adımlı Doğrulama", isTwoFactorEnabled) {
                        isTwoFactorEnabled = !isTwoFactorEnabled
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Oturumu Kapat Butonu (Yansımalı Altın / Risk Vurgulu Tasarım)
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
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFEE2E2), Color(0xFFFECACA), Color(0xFFDC2626).copy(alpha = 0.2f))))
                        .border(1.5.dp, Color(0xFFDC2626).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OTURUMU KAPAT",
                        color = Color(0xFFDC2626),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // ==================== AD/E-POSTA/TELEFON DÜZENLEME DİYALOĞU ====================
    // ✏️ butonlarından biri tıklandığında açılır; "Kaydet" ViewModel üzerinden DataStore'a yazar.
    editingField?.let { field ->
        AlertDialog(
            onDismissRequest = { editingField = null },
            containerColor = Color(0xFFFFFDF9),
            titleContentColor = Color(0xFF231F1E),
            textContentColor = Color(0xFF7A7267),
            title = {
                Text(text = "${field.label} Düzenle", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFA67C1E))
            },
            text = {
                OutlinedTextField(
                    value = editDialogValue,
                    onValueChange = { editDialogValue = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD4AF37),
                        unfocusedBorderColor = Color(0xFFD4AF37).copy(alpha = 0.4f),
                        focusedTextColor = Color(0xFF231F1E),
                        unfocusedTextColor = Color(0xFF231F1E)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (field) {
                        EditableField.NAME -> viewModel.updateName(editDialogValue)
                        EditableField.EMAIL -> viewModel.updateEmail(editDialogValue)
                        EditableField.PHONE -> viewModel.updatePhone(editDialogValue)
                    }
                    editingField = null
                }) {
                    Text("Kaydet", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingField = null }) {
                    Text("İptal", color = Color(0xFF7A7267))
                }
            }
        )
    }
}

@Composable
fun ProfileStatCard(modifier: Modifier = Modifier, count: String, label: String) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, color = Color(0xFFA67C1E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = mutedGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun EditableProfileInfoRow(label: String, value: String, onEditClick: () -> Unit) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = mutedGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Text("✏️", modifier = Modifier.clickable { onEditClick() }, fontSize = 16.sp)
    }
}

@Composable
fun ProfileSettingsRow(icon: String, title: String, isActive: Boolean? = null, onClick: () -> Unit) {
    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Text(title, color = darkBrownText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        if (isActive != null) {
            Text(
                text = if (isActive) "Aktif" else "Devre Dışı",
                color = if (isActive) Color(0xFF10B981) else mutedGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text("➔", color = Color(0xFFA67C1E), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AltinimSahtemi1Theme {
        ProfileScreen()
    }
}