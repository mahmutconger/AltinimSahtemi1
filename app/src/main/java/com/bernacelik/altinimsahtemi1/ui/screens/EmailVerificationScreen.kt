package com.bernacelik.altinimsahtemi1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernacelik.altinimsahtemi1.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun EmailVerificationScreen(
    email: String = "can@ornek.com",
    onVerifySuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val codeLength = 6
    val codeValues = remember { mutableStateListOf(*Array(codeLength) { "" }) }
    val focusRequesters = remember { List(codeLength) { FocusRequester() } }

    // Tekrar gönder sayacı (60 saniyeden geri sayım)
    var secondsLeft by remember { mutableStateOf(60) }
    var canResend by remember { mutableStateOf(false) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        } else {
            canResend = true
        }
    }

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
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // 1. ÜST KOYU LÜKS HEADER BÖLGESİ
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
                            .padding(top = 12.dp)
                            .clickable { onNavigateBack() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("←", color = Color(0xFFF3E5AB), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Geri", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Güvenlik Kalkanı İkonu
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color(0xFFD4AF37).copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛡️", fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "E-postanı Doğrula",
                        color = Color(0xFFF3E5AB),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("$email ", color = Color(0xFFF3E5AB), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("adresine 6 haneli kod gönderdik.", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                }
            }

            // 2. ALT KOD GİRİŞ VE İŞLEM ALANI (Krem zemin üstü)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // 6 Haneli Kod Giriş Kutucukları (OTP)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 0 until codeLength) {
                        OutlinedTextField(
                            value = codeValues[i],
                            onValueChange = { value ->
                                if (value.length <= 1) {
                                    codeValues[i] = value
                                    // Karakter girildiyse otomatik sonraki kutuya odaklan
                                    if (value.isNotEmpty() && i < codeLength - 1) {
                                        focusRequesters[i + 1].requestFocus()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.85f)
                                .focusRequester(focusRequesters[i])
                                .border(
                                    width = 1.5.dp,
                                    color = if (codeValues[i].isNotEmpty()) Color(0xFFD4AF37) else Color(0xFFD4AF37).copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFFFDF9),
                                unfocusedContainerColor = Color(0xFFFFFDF9),
                                focusedTextColor = darkBrownText,
                                unfocusedTextColor = darkBrownText,
                                focusedBorderColor = Color(0xFFD4AF37),
                                unfocusedBorderColor = Color.Transparent
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Center,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                // İlk kutuya otomatik odaklanma
                LaunchedEffect(Unit) {
                    focusRequesters[0].requestFocus()
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Kod Tekrar Gönderme Alanı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kod gelmedi mi? ", color = mutedGray, fontSize = 14.sp)
                    Text(
                        text = if (canResend) "Tekrar gönder" else "Tekrar gönder ($secondsLeft s)",
                        color = if (canResend) Color(0xFFA67C1E) else mutedGray.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable(enabled = canResend) {
                            secondsLeft = 60
                            canResend = false
                            Toast.makeText(context, "Doğrulama kodu yeniden gönderildi!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Alt Kısım: Doğrula Butonu (Yansımalı Altın Degrade Tasarım)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Button(
                onClick = {
                    val enteredCode = codeValues.joinToString("")
                    if (enteredCode.length == codeLength) {
                        onVerifySuccess()
                    } else {
                        Toast.makeText(context, "Lütfen 6 haneli kodun tamamını girin.", Toast.LENGTH_SHORT).show()
                    }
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
                        text = "DOĞRULA",
                        color = Color(0xFF231F1E),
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
fun EmailVerificationScreenPreview() {
    AltinimSahtemi1Theme {
        EmailVerificationScreen(
            onVerifySuccess = {},
            onNavigateBack = {}
        )
    }
}