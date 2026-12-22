package org.example.mro

import android.app.Application
import org.example.mro.sharedLogic.di.initKoin

class MROApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
