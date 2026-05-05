package com.meta.wearable.dat.externalsampleapps.cameraaccess

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RayBanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}