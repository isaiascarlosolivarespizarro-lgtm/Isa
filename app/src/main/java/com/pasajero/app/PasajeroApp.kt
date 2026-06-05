package com.pasajero.app

import android.app.Application
import org.osmdroid.config.Configuration

/**
 * Application entry point. Initializes osmdroid configuration and is the place
 * where Firebase will be initialized in the future (currently DEMO mode only).
 */
class PasajeroApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // osmdroid needs a user agent and a cache path.
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = getExternalFilesDir(null) ?: filesDir
            osmdroidTileCache = osmdroidBasePath.resolve("tiles")
        }
        // TODO(firebase): FirebaseApp.initializeApp(this) when backend is wired up.
    }
}
