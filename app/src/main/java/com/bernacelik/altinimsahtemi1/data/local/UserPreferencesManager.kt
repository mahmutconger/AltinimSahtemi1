package com.bernacelik.altinimsahtemi1.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Uygulama boyunca tek bir DataStore örneği kullanılması için Context uzantısı olarak tanımlanır
private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * ProfileScreen'de gösterilen kullanıcı bilgilerinin anlık görüntüsü.
 * DataStore'da henüz hiç değer yazılmamışsa (ilk açılış) varsayılan (mockup) değerler kullanılır.
 */
data class UserProfileData(
    val name: String = DEFAULT_NAME,
    val email: String = DEFAULT_EMAIL,
    val phone: String = DEFAULT_PHONE,
    val profileImageUri: String? = null
) {
    companion object {
        const val DEFAULT_NAME = "Can Yılmaz"
        const val DEFAULT_EMAIL = "can@ornek.com"
        const val DEFAULT_PHONE = "+90 555 123 4567"
    }
}

/**
 * ProfileScreen'deki ad, e-posta, telefon ve profil fotoğrafı URI'sini
 * Jetpack DataStore (Preferences) ile diske kalıcı olarak yazar/okur.
 * Bu sayede uygulama süreci kapansa (kill) veya ekran döndürülse bile veriler kaybolmaz.
 */
class UserPreferencesManager(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("profile_name")
        val EMAIL = stringPreferencesKey("profile_email")
        val PHONE = stringPreferencesKey("profile_phone")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
    }

    val userProfile: Flow<UserProfileData> = context.userPreferencesDataStore.data.map { prefs ->
        UserProfileData(
            name = prefs[Keys.NAME] ?: UserProfileData.DEFAULT_NAME,
            email = prefs[Keys.EMAIL] ?: UserProfileData.DEFAULT_EMAIL,
            phone = prefs[Keys.PHONE] ?: UserProfileData.DEFAULT_PHONE,
            profileImageUri = prefs[Keys.PROFILE_IMAGE_URI]
        )
    }

    suspend fun saveName(name: String) {
        context.userPreferencesDataStore.edit { it[Keys.NAME] = name }
    }

    suspend fun saveEmail(email: String) {
        context.userPreferencesDataStore.edit { it[Keys.EMAIL] = email }
    }

    suspend fun savePhone(phone: String) {
        context.userPreferencesDataStore.edit { it[Keys.PHONE] = phone }
    }

    suspend fun saveProfileImageUri(uri: String) {
        context.userPreferencesDataStore.edit { it[Keys.PROFILE_IMAGE_URI] = uri }
    }

    suspend fun clearProfile() {
        context.userPreferencesDataStore.edit {
            it.remove(Keys.NAME)
            it.remove(Keys.EMAIL)
            it.remove(Keys.PHONE)
            it.remove(Keys.PROFILE_IMAGE_URI)
        }
    }
}
