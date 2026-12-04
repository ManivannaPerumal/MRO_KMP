package org.example.mro.sharedLogic.di

import com.russhwolf.settings.Settings
import org.example.mro.sharedLogic.core.AppDispatchers
import org.example.mro.sharedLogic.core.DefaultAppDispatchers
import org.example.mro.sharedLogic.core.NetworkClientFactory
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreModule = module {
    single<AppDispatchers> { DefaultAppDispatchers() }
    single { NetworkClientFactory.createHttpClient() }
    single<Settings> { Settings() }
    singleOf(::AuthLocalDataSource)
}
