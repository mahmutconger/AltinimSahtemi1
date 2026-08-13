package com.bernacelik.altinimsahtemi1.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.bernacelik.altinimsahtemi1.ui.theme.*
import com.bernacelik.altinimsahtemi1.viewmodel.AuthUiState
import com.bernacelik.altinimsahtemi1.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun GoogleSignInScreen(
    onSignInSuccess: () -> Unit,
    onCancel: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authUiState by authViewModel.uiState.collectAsState()
    val isLoading = authUiState is AuthUiState.Loading

    // Firebase Auth State listener
    LaunchedEffect(authUiState) {
        when (val state = authUiState) {
            is AuthUiState.Success -> {
                onSignInSuccess()
                authViewModel.consumeState()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                authViewModel.consumeState()
                onCancel() // Geri dön
            }
            else -> Unit
        }
    }

    // Google Sign-In tetikle
    LaunchedEffect(Unit) {
        launchGoogleSignIn(context, coroutineScope, authViewModel, onCancel)
    }

    val darkBrownText = Color(0xFF231F1E)
    val mutedGray = Color(0xFF7A7267)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5EFE6)), // Ferah şampanya-krem taban
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .border(
                    width = 1.5.dp,
                    color = Color(0xFFD4AF37).copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Google Logosu Simgesi
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color(0xFFF5EFE6), CircleShape)
                        .border(1.dp, Color(0xFF4285F4).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                CircularProgressIndicator(
                    color = Color(0xFFD4AF37),
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Google Girişi Başlatılıyor",
                    color = darkBrownText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Lütfen Google hesabınızı seçin...",
                    color = mutedGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun launchGoogleSignIn(
    context: android.content.Context,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    authViewModel: AuthViewModel,
    onCancel: () -> Unit
) {
    val credentialManager = CredentialManager.create(context)
    // Firebase / Google Cloud Console'daki Web Client ID (google-services.json -> client_type: 3)
    val webClientId = "948401168902-7nu1145i46lqn9jf4nbbsse9e554rasg.apps.googleusercontent.com"

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false) // Kullanıcının tüm Google hesaplarını görmesi için
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(false)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    coroutineScope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential is CustomCredential && 
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                authViewModel.signInWithGoogle(idToken)
            } else {
                Toast.makeText(context, "Desteklenmeyen kimlik bilgisi.", Toast.LENGTH_SHORT).show()
                onCancel()
            }
        } catch (e: GetCredentialException) {
            // Kullanıcı pencereyi kapattıysa veya iptal ettiyse geri dön
            Log.e("GoogleSignIn", "Google Giriş İptal veya Hata: ${e.message}", e)
            onCancel()
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "Beklenmeyen Hata: ${e.message}", e)
            onCancel()
        }
    }
}