package com.alex.iscrypto

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

private const val ROOM_DATABASE_ENCRYPTION_LIBRARY = "sqlcipher"

@HiltAndroidApp
class IsCryptoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        System.loadLibrary(ROOM_DATABASE_ENCRYPTION_LIBRARY)
    }
}