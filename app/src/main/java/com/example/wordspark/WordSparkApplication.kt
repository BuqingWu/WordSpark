package com.example.wordspark

import android.app.Application
import com.example.wordspark.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Custom Application class initializing Koin dependency injection at startup.
 */
class WordSparkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WordSparkApplication)
            modules(appModule)
        }
    }
}