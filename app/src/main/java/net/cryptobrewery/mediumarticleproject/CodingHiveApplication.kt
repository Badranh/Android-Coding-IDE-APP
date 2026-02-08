package net.cryptobrewery.mediumarticleproject

import android.app.Application
import net.cryptobrewery.mediumarticleproject.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CodingHiveApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CodingHiveApplication)
            modules(appModule)
        }
    }
}
