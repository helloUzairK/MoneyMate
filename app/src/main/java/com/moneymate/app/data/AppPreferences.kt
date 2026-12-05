package com.moneymate.app.data

import android.content.Context
import com.moneymate.app.domain.ThemeMode
import com.moneymate.app.domain.themeModeOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("moneymate_prefs", Context.MODE_PRIVATE)

    private val _baseCurrency = MutableStateFlow(prefs.getString(KEY_BASE_CURRENCY, "USD") ?: "USD")
    val baseCurrency = _baseCurrency.asStateFlow()

    private val _themeMode = MutableStateFlow(themeModeOf(prefs.getString(KEY_THEME_MODE, ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name))
    val themeMode = _themeMode.asStateFlow()

    private val _hideBalances = MutableStateFlow(prefs.getBoolean(KEY_HIDE_BALANCES, false))
    val hideBalances = _hideBalances.asStateFlow()

    private val _onboardingDone = MutableStateFlow(prefs.getBoolean(KEY_ONBOARDING_DONE, false))
    val onboardingDone = _onboardingDone.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString(KEY_USER_NAME, "") ?: "")
    val userName = _userName.asStateFlow()

    private val _pinEnabled = MutableStateFlow(prefs.getString(KEY_PIN_HASH, null) != null)
    val pinEnabled = _pinEnabled.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC, false))
    val biometricEnabled = _biometricEnabled.asStateFlow()

    private val _checklistDismissed = MutableStateFlow(prefs.getBoolean(KEY_CHECKLIST_DISMISSED, false))
    val checklistDismissed = _checklistDismissed.asStateFlow()

    private val _lastBackupAt = MutableStateFlow(prefs.getLong(KEY_LAST_BACKUP, 0L))
    val lastBackupAt = _lastBackupAt.asStateFlow()

    fun setBaseCurrency(code: String) {
        val upper = code.uppercase()
        prefs.edit().putString(KEY_BASE_CURRENCY, upper).apply()
        _baseCurrency.value = upper
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setHideBalances(hide: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_BALANCES, hide).apply()
        _hideBalances.value = hide
    }

    fun toggleHideBalances() = setHideBalances(!_hideBalances.value)

    fun setUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name.trim()).apply()
        _userName.value = name.trim()
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _onboardingDone.value = true
    }

    fun setChecklistDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_CHECKLIST_DISMISSED, dismissed).apply()
        _checklistDismissed.value = dismissed
    }

    fun markBackupDone() {
        val now = System.currentTimeMillis()
        prefs.edit().putLong(KEY_LAST_BACKUP, now).apply()
        _lastBackupAt.value = now
    }

    // ---- App lock ----

    fun setPin(pin: String) {
        prefs.edit().putString(KEY_PIN_HASH, hash(pin)).apply()
        _pinEnabled.value = true
    }

    fun clearPin() {
        prefs.edit().remove(KEY_PIN_HASH).putBoolean(KEY_BIOMETRIC, false).apply()
        _pinEnabled.value = false
        _biometricEnabled.value = false
    }

    fun verifyPin(pin: String): Boolean =
        prefs.getString(KEY_PIN_HASH, null) == hash(pin)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
        _biometricEnabled.value = enabled
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _baseCurrency.value = "USD"
        _themeMode.value = ThemeMode.LIGHT
        _hideBalances.value = false
        _userName.value = ""
        _pinEnabled.value = false
        _biometricEnabled.value = false
        _checklistDismissed.value = false
        _lastBackupAt.value = 0L
        _onboardingDone.value = false
    }

    private fun hash(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(("mm-salt-v1:$pin").toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_BASE_CURRENCY = "base_currency"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_HIDE_BALANCES = "hide_balances"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_BIOMETRIC = "biometric"
        private const val KEY_CHECKLIST_DISMISSED = "checklist_dismissed"
        private const val KEY_LAST_BACKUP = "last_backup"
    }
}
