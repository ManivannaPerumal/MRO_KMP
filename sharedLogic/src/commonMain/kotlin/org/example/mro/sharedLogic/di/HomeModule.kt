package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.home.data.local.HomeLocalDataSource
import org.example.mro.sharedLogic.feature.home.data.remote.HomeRemoteDataSource
import org.example.mro.sharedLogic.feature.home.data.repository.HomeRepositoryImpl
import org.example.mro.sharedLogic.feature.home.domain.repository.HomeRepository
import org.example.mro.sharedLogic.feature.home.domain.usecase.*
import org.example.mro.sharedLogic.feature.home.presentation.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    singleOf(::HomeLocalDataSource)
    singleOf(::HomeRemoteDataSource)
    singleOf(::HomeRepositoryImpl) bind HomeRepository::class

    factoryOf(::GetHomePageDataUseCase)
    factoryOf(::GetCategoryMasterUseCase)
    factoryOf(::GetUnreadNotificationsCountUseCase)
    factoryOf(::GetUnreadChatsCountUseCase)
    factoryOf(::GetActiveSubscriptionUseCase)

    factoryOf(::HomeViewModel)
}
