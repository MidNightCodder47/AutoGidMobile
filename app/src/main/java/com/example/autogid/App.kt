package com.example.autogid

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey("8f181e9a-58db-485d-ba3e-51ed36b6c5e9")
        MapKitFactory.initialize(this)
    }
}