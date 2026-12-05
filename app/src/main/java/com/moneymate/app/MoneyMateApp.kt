package com.moneymate.app

import android.app.Application
import android.content.Context
import com.moneymate.app.data.AppPreferences
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MoneyMateApp : Application() {

    lateinit var container: AppContainer
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            if (container.prefs.onboardingDone.value) {
                container.repository.seedIfEmpty()
            }
            container.repository.processDueRecurring()
        }
    }
}

class AppContainer(context: Context) {
    val prefs: AppPreferences = AppPreferences(context)
    val database: AppDatabase = AppDatabase.create(context)
    val repository: FinanceRepository = FinanceRepository(database, prefs)

    /** True while the app lock screen should be shown. */
    val locked = MutableStateFlow(prefs.pinEnabled.value)
}
