package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.product.data.remote.ProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.repository.ProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetProductInfoUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.SearchProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.ToggleFavouriteUseCase
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val productModule = module {
    singleOf(::ProductRemoteDataSource)
    singleOf(::ProductRepositoryImpl) bind ProductRepository::class

    factoryOf(::GetProductInfoUseCase)
    factoryOf(::SearchProductsUseCase)
    factoryOf(::ToggleFavouriteUseCase)

    factoryOf(::ProductDetailViewModel)
}
