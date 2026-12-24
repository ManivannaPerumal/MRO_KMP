package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.product.data.remote.AddProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.remote.ProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.remote.SellerProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.remote.SellerServiceRemoteDataSource
import org.example.mro.sharedLogic.feature.product.data.repository.AddProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.data.repository.ProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.data.repository.SellerProductRepositoryImpl
import org.example.mro.sharedLogic.feature.product.data.repository.SellerServiceRepositoryImpl
import org.example.mro.sharedLogic.feature.product.domain.repository.AddProductRepository
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerProductRepository
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerServiceRepository
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddProductUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddServiceUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.DeleteSellerProductUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.DeleteServiceUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetDeliveryMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetMyServicesUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetProductInfoUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetSellerProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetServiceMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.SearchProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.ToggleFavouriteUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.UpdateSoldOutUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.UploadProductImageUseCase
import org.example.mro.sharedLogic.feature.product.presentation.AddProductViewModel
import org.example.mro.sharedLogic.feature.product.presentation.CategorySearchViewModel
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.example.mro.sharedLogic.feature.product.presentation.SellerProductViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val productModule = module {
    singleOf(::ProductRemoteDataSource)
    singleOf(::ProductRepositoryImpl) bind ProductRepository::class

    singleOf(::AddProductRemoteDataSource)
    singleOf(::AddProductRepositoryImpl) bind AddProductRepository::class

    singleOf(::SellerProductRemoteDataSource)
    singleOf(::SellerProductRepositoryImpl) bind SellerProductRepository::class

    singleOf(::SellerServiceRemoteDataSource)
    singleOf(::SellerServiceRepositoryImpl) bind SellerServiceRepository::class

    factoryOf(::GetProductInfoUseCase)
    factoryOf(::SearchProductsUseCase)
    factoryOf(::ToggleFavouriteUseCase)

    factoryOf(::AddProductUseCase)
    factoryOf(::AddServiceUseCase)
    factoryOf(::GetDeliveryMasterUseCase)
    factoryOf(::GetServiceMasterUseCase)
    factoryOf(::UploadProductImageUseCase)

    factoryOf(::GetSellerProductsUseCase)
    factoryOf(::DeleteSellerProductUseCase)
    factoryOf(::UpdateSoldOutUseCase)

    factoryOf(::GetMyServicesUseCase)
    factoryOf(::DeleteServiceUseCase)

    factoryOf(::ProductDetailViewModel)
    factoryOf(::AddProductViewModel)
    factoryOf(::SellerProductViewModel)
    factoryOf(::CategorySearchViewModel)
}
