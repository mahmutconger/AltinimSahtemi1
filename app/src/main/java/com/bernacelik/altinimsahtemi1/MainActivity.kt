package com.bernacelik.altinimsahtemi1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.bernacelik.altinimsahtemi1.ui.screens.AppRootWithTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kenar boşluklarını ve ekran yerleşimini modernleştirmek için
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            // Global tema, kaydırılabilir yapı ve navigasyon yöneticisi
            AppRootWithTheme()
        }
    }
}