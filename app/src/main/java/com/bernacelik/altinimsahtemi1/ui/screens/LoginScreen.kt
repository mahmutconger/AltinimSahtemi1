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
fun LoginScreen(
    onNavigateBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToGoogleSignIn: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val authUiState by authViewModel.uiState.collectAsState()
    val isLoading = authUiState is AuthUiState.Loading

    // Firebase'den dönen sonucu bir kereliğine tüket: Success -> HomeScreen'e yönlendir, Error -> Toast göster.
    // Yalnızca AuthViewModel Success durumu emit ettiğinde yönlendirme yapılır; buton tıklaması ARTIK doğrudan navigasyon tetiklemiyor.
    LaunchedEffect(authUiState) {
        when (val state = authUiState) {
            is AuthUiState.Success -> {
                onLoginSuccess()
                authViewModel.consumeState()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                authViewModel.consumeState()
            }
            else -> Unit
        }
    }

    // Welcome ve Register ekranlarıyla birebir aynı yansımalı lüks altın gradyanı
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
                    text = "Giriş Yap",
                    color = Color(0xFFF3E5AB),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hesabınıza erişmek için bilgilerinizi girin.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }

        // 2. ALT FORM ALANI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // E-posta Alanı
            Text(text = "E-posta", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

            // Şifre Alanı
            Text(text = "Şifre", color = darkBrownText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

            Spacer(modifier = Modifier.height(12.dp))

            // Şifremi Unuttum
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "Şifremi unuttum",
                    color = Color(0xFFA67C1E),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToForgotPassword() }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Giriş Yap Butonu (Yansımalı Altın Degrade)
            Button(
                onClick = { authViewModel.signIn(email, password) },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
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
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color(0xFF231F1E),
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "GİRİŞ YAP",
                            color = Color(0xFF231F1E),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Veya Çizgisi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFD4AF37).copy(alpha = 0.3f))
                Text("veya", color = mutedGray, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 13.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFD4AF37).copy(alpha = 0.3f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google ile Devam Et Butonu (Altın Çerçeveli Uyumlu Tasarım)
            Button(
                onClick = onNavigateToGoogleSignIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.5.dp, Color(0xFFD4AF37).copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFDF9)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("🌐", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Google ile devam et",
                        color = darkBrownText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Kayıt Ol Yönlendirmesi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "Hesabınız yok mu? ", color = mutedGray, fontSize = 14.sp)
                Text(
                    text = "Kayıt Ol",
                    color = Color(0xFFA67C1E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Login Ekranı Önizlemesi
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onNavigateBack = {},
        onLoginSuccess = {},
        onNavigateToRegister = {},
        onNavigateToGoogleSignIn = {},
        onNavigateToForgotPassword = {}
    )
}