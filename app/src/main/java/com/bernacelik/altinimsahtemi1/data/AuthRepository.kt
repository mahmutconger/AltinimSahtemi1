package com.bernacelik.altinimsahtemi1.data

/**
 * Firebase'e özgü sınıflardan (FirebaseUser, FirebaseAuthException...) bağımsız,
 * uygulama genelinde (ViewModel/UI) kullanılan sade kullanıcı modeli.
 */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String? = null
)

/**
 * Kimlik doğrulama işlemlerinin soyut sözleşmesi.
 * AuthViewModel bu arayüze bağımlıdır, somut Firebase implementasyonuna (FirebaseAuthRepositoryImpl) değil;
 * böylece ileride farklı bir auth sağlayıcısına geçilse (ya da test için sahte bir implementasyon yazılsa)
 * bile ViewModel/UI katmanı hiç değişmez.
 */
interface AuthRepository {

    /** Şu an oturum açmış kullanıcı varsa uid'si, yoksa null. */
    val currentUserId: String?

    suspend fun signUp(email: String, password: String, displayName: String? = null): Result<AuthUser>

    suspend fun signIn(email: String, password: String): Result<AuthUser>

    fun signOut()

    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>

    // ==================== TODO: GOOGLE İLE GİRİŞ (GOOGLE SIGN-IN) ====================
    // Bu proje şu an GoogleSignInScreen'de sahte (mock) bir hesap seçim listesi kullanıyor ve
    // google-services.json'daki OAuth Web Client ID (client_type: 3) henüz bu akış için bağlanmadı.
    // Gerçek entegrasyon aşağıdaki gibi kurulur (eski, kullanımdan kaldırılmış GoogleSignInClient/
    // GoogleSignInOptions API'si DEĞİL, güncel Credential Manager tercih edilmeli):
    //
    //   1) Gradle: "androidx.credentials:credentials", "androidx.credentials:credentials-play-services-auth"
    //      ve "com.google.android.libraries.identity.googleid:googleid" bağımlılıkları eklenir.
    //   2) UI tarafında (GoogleSignInScreen), CredentialManager.create(context) ile bir CredentialManager
    //      oluşturulur; GetSignInWithGoogleOption.Builder(webClientId) ile bir istek hazırlanır
    //      (webClientId, google-services.json içindeki "client_type": 3 olan OAuth Client ID'sidir).
    //   3) credentialManager.getCredential(context, request) çağrılır (suspend); dönen sonuçtan
    //      GoogleIdTokenCredential.createFrom(credential.data) ile idToken çıkarılır.
    //   4) idToken bu repository'ye taşınıp GoogleAuthProvider.getCredential(idToken, null) ile
    //      bir Firebase AuthCredential'a çevrilir ve firebaseAuth.signInWithCredential(credential)
    //      çağrılır — tıpkı signIn(email, password) gibi bir Result<AuthUser> döner.
    //
    // suspend fun signInWithGoogle(idToken: String): Result<AuthUser>
}
