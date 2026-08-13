plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // Room için: @Entity/@Dao/@Database anotasyonlarından kod üretir
    alias(libs.plugins.google.services) // Firebase: google-services.json'ı okuyup yapılandırmayı derleme sırasında enjekte eder
}

android {
    // Paket adımızı ve namespace'imizi güncelliyoruz
    namespace = "com.bernacelik.altinimsahtemi1"
    compileSdk = 35 // Android Studio 8.7.2 için en kararlı ve önerilen SDK sürümü

    defaultConfig {
        applicationId = "com.bernacelik.altinimsahtemi1"
        minSdk = 24
        targetSdk = 35 // compileSdk ile uyumlu hale getiriyoruz
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Kataloğu bypass edip Gradle 8.7.2 ile mükemmel çalışan kararlı sürümleri doğrudan tanımlıyoruz:
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0") // Veya güncel sürümün

    // Jetpack Compose Sürümleri (BOM ile yönetilir)
    implementation(platform("androidx.compose:compose-bom:2024.02.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Navigasyon Kütüphanesi
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Room Veritabanı (kayıtların cihaz kapansa/uygulama silinse bile kalıcı olması için)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1") // Flow/suspend fonksiyon desteği (Dao'lar coroutine ile çalışır)
    ksp("androidx.room:room-compiler:2.6.1") // @Dao arayüzlerinin implementasyonunu derleme zamanında üretir

    // Preferences DataStore (ProfileScreen'deki ad/e-posta/telefon/profil fotoğrafı gibi basit anahtar-değer verilerini kalıcı tutmak için)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Firebase (BOM ile sürümleri yönetiyoruz)
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-storage")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1") // Firebase'in Task<T> döndüren API'lerinde suspend fun ... .await() kullanabilmek için

    // Credential Manager & Google ID (Google ile Giriş için)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // Test Kütüphaneleri (Bunlar kalabilir)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.02"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}