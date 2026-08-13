package com.bernacelik.altinimsahtemi1.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

/**
 * AuthRepository'nin Firebase Authentication tabanlı implementasyonu.
 * FirebaseAuth Task<T> döndürdüğü için kotlinx-coroutines-play-services'in sağladığı
 * .await() uzantısıyla suspend fonksiyonlara çeviriyoruz.
 */
class FirebaseAuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    override suspend fun signUp(email: String, password: String, displayName: String?): Result<AuthUser> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Kayıt tamamlandı ama kullanıcı bilgisi alınamadı."))

            if (!displayName.isNullOrBlank()) {
                // Görünen isim ikincil bir bilgidir: burada başarısız olsa bile hesap zaten oluşturulduğu için
                // kayıt işlemini bütünüyle başarısız saymıyoruz, sadece sessizce yutuyoruz.
                try {
                    firebaseUser.updateProfile(
                        UserProfileChangeRequest.Builder().setDisplayName(displayName).build()
                    ).await()
                } catch (e: Exception) {
                    // Görünen isim güncellenemedi; hesap oluşturma yine de başarılı sayılır.
                }
            }

            Result.success(firebaseUser.toAuthUser())
        } catch (e: Exception) {
            Result.failure(AuthException(mapFirebaseErrorToMessage(e), e))
        }
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Giriş yapıldı ama kullanıcı bilgisi alınamadı."))
            Result.success(firebaseUser.toAuthUser())
        } catch (e: Exception) {
            Result.failure(AuthException(mapFirebaseErrorToMessage(e), e))
        }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Google ile giriş yapıldı ama kullanıcı bilgisi alınamadı."))
            Result.success(firebaseUser.toAuthUser())
        } catch (e: Exception) {
            Result.failure(AuthException(mapFirebaseErrorToMessage(e), e))
        }
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(uid = uid, email = email, displayName = displayName)

    // Firebase'in teknik istisnalarını kullanıcıya doğrudan gösterilebilir Türkçe mesajlara çevirir.
    private fun mapFirebaseErrorToMessage(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Şifre çok zayıf. En az 6 karakter kullanmalısınız."
        is FirebaseAuthUserCollisionException -> "Bu e-posta adresi zaten kayıtlı. Giriş yapmayı deneyin."
        is FirebaseAuthInvalidCredentialsException -> "E-posta adresi veya şifre hatalı."
        is FirebaseAuthInvalidUserException -> "Bu kullanıcı bulunamadı veya hesap devre dışı bırakılmış."
        is FirebaseNetworkException -> "İnternet bağlantınızı kontrol edip tekrar deneyin."
        else -> e.localizedMessage ?: "Beklenmeyen bir hata oluştu. Lütfen tekrar deneyin."
    }
}

/** mapFirebaseErrorToMessage ile üretilen Türkçe mesajı taşır; orijinal Firebase istisnası "cause" olarak saklanır (loglama için). */
class AuthException(message: String, cause: Throwable) : Exception(message, cause)
