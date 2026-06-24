package com.example.androidproj

import android.app.Application
import com.example.androidproj.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AndroidProjApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidContext(this@AndroidProjApp)
            modules(appModule)
        }
    }
}
