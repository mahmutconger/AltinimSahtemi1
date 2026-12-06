package com.bernacelik.altinimsahtemi1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.AuthUiState
import com.bernacelik.altinimsahtemi1.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (String, String, Boolean) -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isJewelerSelected by remember { mutableStateOf(true) }
    var isDisclaimerChecked by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val authUiState by authViewModel.uiState.collectAsState()
    val isLoading = authUiState is AuthUiState.Loading

    // Firebase'den dönen sonucu bir kereliğine tüket: Success -> bir sonraki adıma (e-posta doğrulama) geç, Error -> Toast göster.
    LaunchedEffect(authUiState) {
        when (val state = authUiState) {
            is AuthUiState.Success -> {
                onRegisterSuccess(name, email, isJewelerSelected)
                authViewModel.consumeState()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                authViewModel.consumeState()
            }
            else -> Unit
        }
    }

    // Welcome ekranıyla birebir aynı yansımalı lüks altın gradyanı
    val goldAccentBrush = Brush.horizontalGradient(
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
        // 1. ÜST KOYU LÜKS HEADER BÖLGESİ (Geri tuşu ve başlık)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(darkHeaderBrush)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column {
                // Geri Butonu
                Row(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .clickable { onNavigateBack() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("←", color = Color(0xFFF3E5AB), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Geri", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Hesap Oluştur",
                    color = Color(0xFFF3E5AB),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kuyumcu veya bireysel olarak kayıt olun.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }

        // 2. ALT FORM ALANI (Krem zemin üstüne lüks kart ve alanlar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Ad Soyad
            Text("Ad Soyad", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            TextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                placeholder = { Text("Can Yılmaz", color = mutedGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFFFFDF9),
                    unfocusedContainerColor = Color(0xFFFFFDF9),
                    focusedTextColor = darkBrownText,
                    unfocusedTextColor = darkBrownText,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // E-posta
            Text("E-posta", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            TextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                placeholder = { Text("example@mail.com", color = mutedGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFFFFDF9),
                    unfocusedContainerColor = Color(0xFFFFFDF9),
                    focusedTextColor = darkBrownText,
                    unfocusedTextColor = darkBrownText,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Şifre
            Text("Şifre", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            TextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("********", color = mutedGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFFFFDF9),
                    unfocusedContainerColor = Color(0xFFFFFDF9),
                    focusedTextColor = darkBrownText,
                    unfocusedTextColor = darkBrownText,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Rol Seçimi
            Text("Rol", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .background(
                            if (isJewelerSelected) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color(0xFFFFFDF9),
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            1.5.dp,
                            if (isJewelerSelected) Color(0xFFD4AF37) else Color(0xFFD4AF37).copy(alpha = 0.3f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { isJewelerSelected = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Kuyumcu",
                        color = if (isJewelerSelected) Color(0xFFA67C1E) else mutedGray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .background(
                            if (!isJewelerSelected) Color(0xFFD4AF37).copy(alpha = 0.15f) else Color(0xFFFFFDF9),
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            1.5.dp,
                            if (!isJewelerSelected) Color(0xFFD4AF37) else Color(0xFFD4AF37).copy(alpha = 0.3f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { isJewelerSelected = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Bireysel",
                        color = if (!isJewelerSelected) Color(0xFFA67C1E) else mutedGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hukuki Feragatname Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isDisclaimerChecked,
                    onCheckedChange = { isDisclaimerChecked = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD4AF37))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sonuçların %100 kesinlik taşımadığını kabul ediyorum.",
                    color = mutedGray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hesap Oluştur Butonu (Welcome Ekranındaki Gibi Yansımalı Altın Degrade)
            val isFormValid = isDisclaimerChecked && name.isNotBlank()
            Button(
                onClick = { authViewModel.signUp(email = email, password = password, displayName = name) },
                enabled = isFormValid && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = mutedGray.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isFormValid) goldAccentBrush
                            else Brush.linearGradient(listOf(Color.LightGray, Color.Gray))
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = if (isFormValid) Color(0xFF231F1E) else Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "HESAP OLUŞTUR",
                            color = if (isFormValid) Color(0xFF231F1E) else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(
        onNavigateBack = {},
        onRegisterSuccess = { _, _, _ -> }
    )
}