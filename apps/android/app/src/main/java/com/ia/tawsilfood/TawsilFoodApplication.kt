package com.ia.tawsilfood

import android.app.Application
import org.maplibre.android.MapLibre

class TawsilFoodApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
    }
}
