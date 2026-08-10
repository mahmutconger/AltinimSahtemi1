package com.bernacelik.altinimsahtemi1.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// Bir Context'ten (örn. LocalContext) en yakın Activity'yi bulur; izin diyaloğu gerekçesini (rationale) sorgulamak için gereklidir
internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

// Mikrofon (RECORD_AUDIO) izninin olası durumları
internal enum class MicrophonePermissionUiState {
    GRANTED,            // İzin verildi, kayıt/izleme yapılabilir
    NOT_REQUESTED,      // Henüz kullanıcıya sorulmadı
    SHOW_RATIONALE,     // Kullanıcı bir kez reddetti, gerekçe gösterip tekrar sorulabilir
    PERMANENTLY_DENIED  // Kullanıcı "Bir daha sorma" ile reddetti, sadece Ayarlar'dan açılabilir
}

internal data class MicrophonePermissionState(
    val uiState: MicrophonePermissionUiState,
    val requestPermission: () -> Unit
)

/**
 * RECORD_AUDIO runtime iznini izler ve gerektiğinde ekran ilk açıldığında otomatik olarak sorar.
 * Hem AudioRecordScreen hem de EnvironmentControlScreen mikrofona gerçekten eriştiği için
 * aynı izin mantığını paylaşırlar.
 */
@Composable
internal fun rememberMicrophonePermissionState(): MicrophonePermissionState {
    val context = LocalContext.current
    val activity = context.findActivity()

    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    // Kullanıcı izni en az bir kez reddettiyse true olur; NOT_REQUESTED ile SHOW_RATIONALE durumlarını ayırt etmek için kullanılır
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasRecordAudioPermission = isGranted
        if (!isGranted) {
            permissionDeniedOnce = true
        }
    }

    // Ekran ilk açıldığında izin henüz verilmemişse sistem izin diyaloğu otomatik gösterilir
    LaunchedEffect(Unit) {
        if (!hasRecordAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // shouldShowRequestPermissionRationale: kullanıcı "Bir daha sorma" seçmediyse true döner (kalıcı red değilse)
    val canShowRationale = activity?.let {
        ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
    } ?: false

    val uiState = when {
        hasRecordAudioPermission -> MicrophonePermissionUiState.GRANTED
        !permissionDeniedOnce -> MicrophonePermissionUiState.NOT_REQUESTED
        canShowRationale -> MicrophonePermissionUiState.SHOW_RATIONALE
        else -> MicrophonePermissionUiState.PERMANENTLY_DENIED
    }

    return MicrophonePermissionState(
        uiState = uiState,
        requestPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    )
}

// Mikrofon izni verilmediğinde gerçek kayıt/izleme arayüzü yerine gösterilen bilgilendirme paneli
@Composable
internal fun MicrophonePermissionRequiredPanel(
    uiState: MicrophonePermissionUiState,
    luxuryGoldBrush: Brush,
    darkBrownText: Color,
    mutedGray: Color,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFFDF9), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🎙️", fontSize = 36.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Mikrofon İzni Gerekli",
                color = darkBrownText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Duruma göre kullanıcıya gösterilecek gerekçe/bilgilendirme metni
            Text(
                text = when (uiState) {
                    MicrophonePermissionUiState.PERMANENTLY_DENIED ->
                        "Mikrofon izni reddedildi. Altın numunesinin akustik analizini yapabilmemiz için lütfen Ayarlar üzerinden mikrofon iznini elle açın."
                    else ->
                        "Altının orijinalliğini akustik olarak analiz edebilmemiz için mikrofonunuza erişmemiz gerekiyor. İzin vermeden ses kaydı başlatılamaz."
                },
                color = mutedGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .background(brush = luxuryGoldBrush, shape = RoundedCornerShape(24.dp))
                    .clickable {
                        if (uiState == MicrophonePermissionUiState.PERMANENTLY_DENIED) {
                            onOpenSettings()
                        } else {
                            onRequestPermission()
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (uiState == MicrophonePermissionUiState.PERMANENTLY_DENIED) {
                        "Ayarları Aç"
                    } else {
                        "Mikrofon İznini Ver"
                    },
                    color = Color(0xFF231F1E),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
