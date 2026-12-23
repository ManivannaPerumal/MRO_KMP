package org.example.mro

import android.app.Application
import org.example.mro.sharedLogic.core.network.NetworkConnectivityObserver
import org.example.mro.sharedLogic.di.initKoin
import org.example.mro.ui.utils.AndroidNetworkConnectivityObserver
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single<NetworkConnectivityObserver> { AndroidNetworkConnectivityObserver(get()) }
}

class MROApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MROApplication)
            modules(androidModule)
        }
    }
}
