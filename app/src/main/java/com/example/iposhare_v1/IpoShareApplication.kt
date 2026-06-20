package com.example.iposhare_v1

import android.app.Application
import com.example.iposhare_v1.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class IpoShareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@IpoShareApplication)
            modules(appModule)
        }
    }
}
