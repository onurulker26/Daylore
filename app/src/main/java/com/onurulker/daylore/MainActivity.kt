package com.onurulker.daylore

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.onurulker.daylore.notification.DailyNotificationWorker
import com.onurulker.daylore.notification.NotificationHelper
import com.onurulker.daylore.ui.DayloreApp
import com.onurulker.daylore.ui.screen.SplashScreen
import com.onurulker.daylore.ui.theme.DayloreTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DailyNotificationWorker.schedule(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // ── 1. Sistem splash screen (anlık, temanın windowSplashScreen* değerleri) ──
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Bildirim kanalı
        NotificationHelper.createNotificationChannel(this)

        // Android 13+ bildirim izni
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            DailyNotificationWorker.schedule(this)
        }

        setContent {
            DayloreTheme {
                // ── 2. Compose animasyonlu splash screen ──────────────────────
                var splashDone by remember { mutableStateOf(false) }
                
                // Onboarding state
                var onboardingDone by remember { 
                    mutableStateOf(com.onurulker.daylore.util.PreferencesHelper.isOnboardingCompleted(this@MainActivity)) 
                }

                if (!splashDone) {
                    SplashScreen(onFinished = { splashDone = true })
                } else if (!onboardingDone) {
                    com.onurulker.daylore.ui.screen.OnboardingScreen(onFinish = {
                        com.onurulker.daylore.util.PreferencesHelper.setOnboardingCompleted(this@MainActivity, true)
                        onboardingDone = true
                    })
                } else {
                    DayloreApp()
                }
            }
        }
    }
}