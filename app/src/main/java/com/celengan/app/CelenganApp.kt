package com.celengan.app

import android.app.Application
import com.celengan.app.core.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CelenganApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.syncManager.schedulePeriodicSync()
        appScope.launch {
            container.categoryRepository.ensureDefaultCategories()
        }
    }
}
