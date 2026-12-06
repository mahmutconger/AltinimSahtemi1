package com.bernacelik.altinimsahtemi1.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bernacelik.altinimsahtemi1.ui.theme.AltinimSahtemi1Theme
import com.bernacelik.altinimsahtemi1.ui.theme.GoldPrimary
import com.bernacelik.altinimsahtemi1.viewmodel.MainViewModel
import com.google.firebase.auth.FirebaseAuth
import com.bernacelik.altinimsahtemi1.data.local.UserProfileData

@Composable
fun AppRootWithTheme() {
    // TÜM UYGULAMA SABİT LÜKS AYDINLIK TEMA SARMALAYICISI İÇİNDE ÇALIŞIR
    AltinimSahtemi1Theme(darkTheme = false) {
        val navController = rememberNavController()
        // MainViewModel Activity/NavHost seviyesinde tek sefer oluşturulur ve tüm ekranlara parametre olarak aktarılır.
        // Böylece libraryRecords ve isKuyumcuUser gibi global durumlar ekran döndürme (configuration change) sırasında kaybolmaz.
        val mainViewModel: MainViewModel = viewModel()
        val libraryRecords by mainViewModel.libraryRecords.collectAsState()
        val isKuyumcuUser by mainViewModel.isKuyumcuUser.collectAsState()
        val userProfile by mainViewModel.userProfile.collectAsState()

        val performLogout = {
            FirebaseAuth.getInstance().signOut()
            mainViewModel.clearLocalRecords()
            navController.navigate("welcome") { popUpTo("home") { inclusive = true } }
        }

        val startDestination = remember {
            if (FirebaseAuth.getInstance().currentUser != null) "home" else "welcome"
        }

        NavHost(navController = navController, startDestination = startDestination) {

            composable("welcome") {
                WelcomeScreen(
                    onNavigateToLogin = { navController.navigate("login") },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }

            composable("login") {
                LoginScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLoginSuccess = {
                        mainViewModel.syncFromCloud()
                        mainViewModel.syncPendingRecords()
                        navController.navigate("home") { popUpTo("welcome") { inclusive = true } }
                    },
                    onNavigateToRegister = { navController.navigate("register") },
                    onNavigateToGoogleSignIn = { navController.navigate("google_signin") },
                    onNavigateToForgotPassword = { navController.navigate("forgot_password") }
                )
            }

            composable("forgot_password") {
                ForgotPasswordScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onResetSuccess = { navController.popBackStack() }
                )
            }

            composable("register") {
                RegisterScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onRegisterSuccess = { registeredName, registeredEmail, isJeweler ->
                        mainViewModel.setKuyumcuUser(isJeweler)
                        mainViewModel.syncFromCloud()
                        mainViewModel.syncPendingRecords()
                        if (isJeweler) {
                            navController.navigate("approval_pending") { popUpTo("welcome") { inclusive = true } }
                        } else {
                            navController.navigate("home") { popUpTo("welcome") { inclusive = true } }
                        }
                    }
                )
            }

            composable(
                route = "email_verification/{isKuyumcu}",
                arguments = listOf(navArgument("isKuyumcu") { type = NavType.BoolType })
            ) { backStackEntry ->
                val isKuyumcuArg = backStackEntry.arguments?.getBoolean("isKuyumcu") ?: false
                LaunchedEffect(isKuyumcuArg) { mainViewModel.setKuyumcuUser(isKuyumcuArg) }
                EmailVerificationScreen(
                    email = FirebaseAuth.getInstance().currentUser?.email ?: "can@ornek.com",
                    onVerifySuccess = {
                        mainViewModel.syncFromCloud()
                        mainViewModel.syncPendingRecords()
                        if (isKuyumcuArg) navController.navigate("approval_pending") { popUpTo("email_verification/{isKuyumcu}") { inclusive = true } }
                        else navController.navigate("home") { popUpTo("email_verification/{isKuyumcu}") { inclusive = true } }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("approval_pending") { ApprovalPendingScreen(businessName = "Can kuyumculuk", taxNumber = "••••4821") }

            composable("home") {
                HomeScreen(libraryRecords, userProfile, { navController.navigate("session_setup") }, { route -> navigateToTab(navController, route) }, { navController.navigate("profile") })
            }

            composable("session_setup") {
                SessionSetupScreen(userProfile, { navController.popBackStack() }, { m, o, s -> navController.navigate("environment_control/$m/$o/$s") }, { navController.navigate("profile") })
            }

            composable(
                route = "environment_control/{material}/{objectType}/{surface}",
                arguments = listOf(navArgument("material") { type = NavType.StringType }, navArgument("objectType") { type = NavType.StringType }, navArgument("surface") { type = NavType.StringType })
            ) { backStackEntry ->
                val m = backStackEntry.arguments?.getString("material") ?: "24K"
                val o = backStackEntry.arguments?.getString("objectType") ?: "Gram"
                val s = backStackEntry.arguments?.getString("surface") ?: "Mermer"
                EnvironmentControlScreen(m, o, s, { navController.popBackStack() }, { navController.navigate("audio_record/$m/$o/$s") }, { navController.navigate("profile") }, mainViewModel)
            }

            composable(
                route = "audio_record/{material}/{objectType}/{surface}",
                arguments = listOf(navArgument("material") { type = NavType.StringType }, navArgument("objectType") { type = NavType.StringType }, navArgument("surface") { type = NavType.StringType })
            ) { backStackEntry ->
                val m = backStackEntry.arguments?.getString("material") ?: "24K"
                val o = backStackEntry.arguments?.getString("objectType") ?: "Gram"
                val s = backStackEntry.arguments?.getString("surface") ?: "Mermer"
                AudioRecordScreen(m, o, s, { navController.popBackStack() }, { dur -> navController.navigate("audio_result/$m/$o/$s/$dur") }, { navController.navigate("profile") }, mainViewModel)
            }

            composable(
                route = "audio_result/{material}/{objectType}/{surface}/{duration}",
                arguments = listOf(navArgument("material") { type = NavType.StringType }, navArgument("objectType") { type = NavType.StringType }, navArgument("surface") { type = NavType.StringType }, navArgument("duration") { type = NavType.StringType })
            ) { backStackEntry ->
                val m = backStackEntry.arguments?.getString("material") ?: "24K"
                val o = backStackEntry.arguments?.getString("objectType") ?: "Gram"
                val s = backStackEntry.arguments?.getString("surface") ?: "Mermer"
                val d = backStackEntry.arguments?.getString("duration") ?: "00:00:00"
                AudioResultScreen(
                    material = m,
                    objectType = o,
                    onNavigateToReview = { navController.navigate("record_review/$m/$o/$s/$d") },
                    onNavigateToHome = {
                        // Kullanıcı kaydetmeden akıştan çıkıyor: henüz Room'a kaydedilmemiş .m4a dosyası silinir
                        mainViewModel.deleteLastRecordedFile()
                        navController.navigate("home") { popUpTo("home") { inclusive = true } }
                    },
                    viewModel = mainViewModel
                )
            }

            composable(
                route = "record_review/{material}/{objectType}/{surface}/{duration}",
                arguments = listOf(navArgument("material") { type = NavType.StringType }, navArgument("objectType") { type = NavType.StringType }, navArgument("surface") { type = NavType.StringType }, navArgument("duration") { type = NavType.StringType })
            ) { backStackEntry ->
                val m = backStackEntry.arguments?.getString("material") ?: "24K"
                val o = backStackEntry.arguments?.getString("objectType") ?: "Gram"
                val s = backStackEntry.arguments?.getString("surface") ?: "Mermer"
                val d = backStackEntry.arguments?.getString("duration") ?: "00:00:00"
                RecordReviewScreen(
                    duration = d,
                    audioFilePath = mainViewModel.lastRecordedFilePath,
                    onSaveAndUpload = {
                        mainViewModel.addLibraryRecord(
                            RecordItem(
                                id = 0, // MainViewModel.addLibraryRecord gerçek id'yi kendisi atar
                                material = m,
                                objectType = o,
                                time = d,
                                details = "$s zemin taraması",
                                color = GoldPrimary,
                                dateGroup = "BUGÜN",
                                audioFilePath = mainViewModel.lastRecordedFilePath
                            )
                        )
                        navController.navigate("library") { popUpTo("home") { inclusive = false } }
                    },
                    onDiscardAndRepeat = {
                        // "SİL VE TEKRARLA": henüz Room'a kaydedilmemiş .m4a dosyası silinir
                        mainViewModel.deleteLastRecordedFile()
                        navController.navigate("session_setup") { popUpTo("home") { inclusive = false } }
                    },
                    onNavigateToProfile = { navController.navigate("profile") },
                    viewModel = mainViewModel
                )
            }

            composable("library") {
                GoldLibraryScreen(
                    records = libraryRecords,
                    onNavigateToRecord = { navController.navigate("session_setup") },
                    onNavigateToTab = { route -> navigateToTab(navController, route) },
                    onNavigateToProfile = { navController.navigate("profile") },
                    viewModel = mainViewModel
                )
            }

            // AYARLAR SAYFASI: Dark mode parametreleri kaldırıldı
            composable("settings") {
                SettingsScreen(
                    userProfile = userProfile,
                    onLogout = { performLogout() },
                    onNavigateToTab = { route -> navigateToTab(navController, route) },
                    onNavigateToProfile = { navController.navigate("profile") }
                )
            }

            composable("google_signin") {
                GoogleSignInScreen(
                    onSignInSuccess = {
                        mainViewModel.syncFromCloud()
                        mainViewModel.syncPendingRecords()
                        navController.navigate("home") { popUpTo("welcome") { inclusive = true } }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            composable("profile") {
                ProfileScreen(
                    libraryRecords.size,
                    isKuyumcuUser,
                    { navController.popBackStack() },
                    { performLogout() }
                )
            }
        }
    }
}

fun navigateToTab(navController: androidx.navigation.NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}