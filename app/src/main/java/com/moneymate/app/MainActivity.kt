package com.moneymate.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneymate.app.ui.MoneyMateRoot
import com.moneymate.app.ui.screens.lock.PinLockScreen
import com.moneymate.app.ui.theme.MoneyMateTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MoneyMateApp
        setContent {
            val themeMode by app.container.prefs.themeMode.collectAsStateWithLifecycle()
            val locked by app.container.locked.collectAsStateWithLifecycle()
            val pinEnabled by app.container.prefs.pinEnabled.collectAsStateWithLifecycle()

            MoneyMateTheme(themeMode = themeMode) {
                if (locked && pinEnabled) {
                    PinLockScreen(
                        prefs = app.container.prefs,
                        onUnlocked = { app.container.locked.value = false }
                    )
                } else {
                    MoneyMateRoot()
                }
            }
        }
    }
}
