package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.subscription.data.remote.SubscriptionRemoteDataSource
import org.example.mro.sharedLogic.feature.subscription.data.repository.SubscriptionRepositoryImpl
import org.example.mro.sharedLogic.feature.subscription.domain.repository.SubscriptionRepository
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.CreateSubscriptionUseCase
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetActiveSubscriptionUseCase
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetSubscriptionPlansUseCase
import org.example.mro.sharedLogic.feature.subscription.presentation.SubscriptionViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val subscriptionModule = module {
    singleOf(::SubscriptionRemoteDataSource)
    singleOf(::SubscriptionRepositoryImpl) bind SubscriptionRepository::class

    factoryOf(::GetSubscriptionPlansUseCase)
    factoryOf(::GetActiveSubscriptionUseCase)
    factoryOf(::CreateSubscriptionUseCase)

    factoryOf(::SubscriptionViewModel)
}
