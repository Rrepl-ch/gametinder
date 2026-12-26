package com.gametinder.app

import android.app.Application
import com.gametinder.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GameTinderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GameTinderApp)
            modules(appModule)
        }
    }
}
