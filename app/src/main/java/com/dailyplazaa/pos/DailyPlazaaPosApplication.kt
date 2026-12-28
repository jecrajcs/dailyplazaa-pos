package com.dailyplazaa.pos

import android.app.Application
import com.dailyplazaa.pos.core.database.DailyPlazaPosDatabase
import com.dailyplazaa.pos.core.domain.ports.CrashReporterPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.platform.locale.LocaleHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider

@HiltAndroidApp
class DailyPlazaaPosApplication : Application() {

    @Inject lateinit var repositoryProvider: Provider<PosRepositoryPort>
    @Inject lateinit var crashReporterProvider: Provider<CrashReporterPort>

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            val crashReporter = crashReporterProvider.get()
            crashReporter.setCustomKey("app_version", BuildConfig.VERSION_NAME)
            crashReporter.setCustomKey("db_schema_version", DailyPlazaPosDatabase.SCHEMA_VERSION.toString())
            crashReporter.setCustomKey("language", LocaleHelper.getSavedLanguage(this@DailyPlazaaPosApplication))
            crashReporter.setEnabled(!BuildConfig.DEBUG)
            repositoryProvider.get().seedDemoDataIfEmpty()
        }
    }
}
