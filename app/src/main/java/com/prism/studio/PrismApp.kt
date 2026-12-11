package com.prism.studio

import android.app.Application
import com.prism.studio.data.SettingsRepository
import com.prism.studio.pipeline.step01_permissions.PermissionGate
import com.prism.studio.pipeline.step02_discovery.AppDiscovery
import com.prism.studio.pipeline.step03_extraction.IconExtractor

class AppContainer(application: Application) {
    val settingsRepository = SettingsRepository(application)
    val permissionGate = PermissionGate(application)
    val appDiscovery = AppDiscovery(application)
    val iconExtractor = IconExtractor(application)
}

class PrismApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
