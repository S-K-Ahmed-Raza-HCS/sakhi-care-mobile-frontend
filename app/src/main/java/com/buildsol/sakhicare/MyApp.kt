package com.buildsol.sakhicare

import android.app.Application
import com.buildsol.sakhicare.di.appModule
import com.buildsol.sakhicare.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApp)
            modules(
                appModule,
                presentationModule
            )
        }
    }
}