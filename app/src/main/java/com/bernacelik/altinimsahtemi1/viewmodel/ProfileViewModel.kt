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
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferencesManager = UserPreferencesManager(application.applicationContext)

    // DataStore'daki Flow'u StateFlow'a çevirir; ekran her açıldığında en güncel değerle başlar
    val userProfile: StateFlow<UserProfileData> = userPreferencesManager.userProfile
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
