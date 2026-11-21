package com.ia.tawsilfood.delivery

import android.app.Application
import com.ia.tawsilfood.auth.ensureOrderChannel

class DeliveryApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ensureOrderChannel(this)
    }
}
