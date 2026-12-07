package com.hilgers

import android.app.Application
import com.hilgers.data.DataModule
import com.hilgers.domain.DomainModule
import com.hilgers.presentation.PresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BaseApplication)
            modules(DomainModule().module, DataModule().module, PresentationModule().module)
        }
    }
}
