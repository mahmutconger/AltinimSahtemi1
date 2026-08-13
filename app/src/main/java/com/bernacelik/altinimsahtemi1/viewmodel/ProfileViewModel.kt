package com.bernacelik.altinimsahtemi1.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bernacelik.altinimsahtemi1.data.local.UserPreferencesManager
import com.bernacelik.altinimsahtemi1.data.local.UserProfileData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferencesManager = UserPreferencesManager(application.applicationContext)

    // DataStore'daki akışı Firebase Auth verileriyle harmanlayıp StateFlow'a dönüştürür.
    // Eğer kullanıcı giriş yapmışsa ve henüz yerel ayar kaydedilmemişse Firebase bilgilerini kullanır.
    val userProfile: StateFlow<UserProfileData> = userPreferencesManager.userProfile
        .map { localProfile ->
            val firebaseUser = FirebaseAuth.getInstance().currentUser
            if (firebaseUser != null) {
                val displayName = if (localProfile.name == UserProfileData.DEFAULT_NAME) {
                    firebaseUser.displayName ?: UserProfileData.DEFAULT_NAME
                } else {
                    localProfile.name
                }
                
                val email = if (localProfile.email == UserProfileData.DEFAULT_EMAIL) {
                    firebaseUser.email ?: UserProfileData.DEFAULT_EMAIL
                } else {
                    localProfile.email
                }
                
                localProfile.copy(name = displayName, email = email)
            } else {
                localProfile
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserProfileData()
        )

    fun updateName(name: String) {
        viewModelScope.launch { userPreferencesManager.saveName(name) }
    }

    fun updateEmail(email: String) {
        viewModelScope.launch { userPreferencesManager.saveEmail(email) }
    }

    fun updatePhone(phone: String) {
        viewModelScope.launch { userPreferencesManager.savePhone(phone) }
    }

    /**
     * Galeriden (Photo Picker) yeni bir fotoğraf seçildiğinde çağrılır.
     * Sistem, seçilen içerik URI'sine erişimi normalde sadece o an açık olan aktivite/süreç için verir;
     * uygulama yeniden başlatıldıktan sonra da aynı fotoğrafı yükleyebilmek için okuma izni
     * takePersistableUriPermission ile kalıcı hale getirilir, ardından URI string olarak DataStore'a yazılır.
     */
    fun updateProfileImage(uri: Uri) {
        viewModelScope.launch {
            try {
                getApplication<Application>().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Bazı kaynak sağlayıcılar kalıcı izni desteklemeyebilir; bu durumda URI yine de kaydedilir
                // ama yalnızca mevcut oturum boyunca (uygulama süreci kapanana kadar) yüklenebilir olur.
                Log.w(TAG, "Kalıcı URI izni alınamadı: $uri", e)
            }
            userPreferencesManager.saveProfileImageUri(uri.toString())
        }
    }

    companion object {
        private const val TAG = "ProfileViewModel"
    }
}
