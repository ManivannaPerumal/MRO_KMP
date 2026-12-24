package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.product.data.remote.AddProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.remote.ProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.repository.AddProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.data.repository.ProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.domain.repository.AddProductRepository
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddProductUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddServiceUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetDeliveryMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetProductInfoUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetServiceMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.SearchProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.ToggleFavouriteUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.UploadProductImageUseCase
import org.example.mro.sharedLogic.feature.product.presentation.AddProductViewModel
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val productModule = module {
    singleOf(::ProductRemoteDataSource)
    singleOf(::ProductRepositoryImpl) bind ProductRepository::class

    singleOf(::AddProductRemoteDataSource)
    singleOf(::AddProductRepositoryImpl) bind AddProductRepository::class

    factoryOf(::GetProductInfoUseCase)
    factoryOf(::SearchProductsUseCase)
    factoryOf(::ToggleFavouriteUseCase)

    factoryOf(::AddProductUseCase)
    factoryOf(::AddServiceUseCase)
    factoryOf(::GetDeliveryMasterUseCase)
    factoryOf(::GetServiceMasterUseCase)
    factoryOf(::UploadProductImageUseCase)

    factoryOf(::ProductDetailViewModel)
    factoryOf(::AddProductViewModel)
}
