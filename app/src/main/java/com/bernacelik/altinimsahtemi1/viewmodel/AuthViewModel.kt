package com.bernacelik.altinimsahtemi1.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernacelik.altinimsahtemi1.data.AuthRepository
import com.bernacelik.altinimsahtemi1.data.AuthUser
import com.bernacelik.altinimsahtemi1.data.FirebaseAuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** LoginScreen/RegisterScreen'in gözlemlediği kimlik doğrulama arayüz durumu. */
sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val user: AuthUser) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

/**
 * LoginScreen ve RegisterScreen tarafından kendi ekran ölçeklerinde (her ekran `viewModel()` ile
 * kendi örneğini oluşturur) kullanılır; MainViewModel gibi NavHost seviyesinde paylaşılmaz.
 * Çünkü giriş/kayıt durumu yalnızca o ekranın yaşam süresi boyunca anlamlıdır ve ekrandan
 * çıkılınca (başarı ya da geri tuşu) doğal olarak temizlenmelidir.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        if (!validateInput(email, password)) return
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.signIn(email.trim(), password).fold(
                onSuccess = { user -> _uiState.value = AuthUiState.Success(user) },
                onFailure = { error -> _uiState.value = AuthUiState.Error(error.message ?: "Giriş başarısız oldu.") }
            )
        }
    }

    fun signUp(email: String, password: String, displayName: String? = null) {
        if (!validateInput(email, password)) return
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.signUp(email.trim(), password, displayName).fold(
                onSuccess = { user -> _uiState.value = AuthUiState.Success(user) },
                onFailure = { error -> _uiState.value = AuthUiState.Error(error.message ?: "Kayıt başarısız oldu.") }
            )
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.value = AuthUiState.Idle
    }

    fun signInWithGoogle(idToken: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.signInWithGoogle(idToken).fold(
                onSuccess = { user -> _uiState.value = AuthUiState.Success(user) },
                onFailure = { error -> _uiState.value = AuthUiState.Error(error.message ?: "Google ile giriş başarısız oldu.") }
            )
        }
    }

    /**
     * Success/Error durumu bir kez tüketildikten (yönlendirme yapıldıktan ya da Toast gösterildikten)
     * sonra ekranı Idle'a döndürür. Bu olmadan, kullanıcı aynı hatalı bilgilerle tekrar denediğinde
     * StateFlow eşit (aynı) Error değerini tekrar yaymayacağı için Toast ikinci kez görünmez.
     */
    fun consumeState() {
        _uiState.value = AuthUiState.Idle
    }

    private fun validateInput(email: String, password: String): Boolean {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.value = AuthUiState.Error("Lütfen geçerli bir e-posta adresi girin.")
            return false
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Şifre en az 6 karakter olmalıdır.")
            return false
        }
        return true
    }
}
