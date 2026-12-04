package org.example.mro.sharedLogic.di

import org.koin.dsl.module

val appModules = listOf(
    coreModule,
    authModule,
    homeModule,
    productModule
)
