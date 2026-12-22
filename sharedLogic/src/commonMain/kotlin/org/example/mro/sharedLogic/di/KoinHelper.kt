package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.feature.home.presentation.HomeViewModel
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class KoinHelper : KoinComponent {
    fun getAuthViewModel(): AuthViewModel = get()
    fun getHomeViewModel(): HomeViewModel = get()
    fun getProductDetailViewModel(): ProductDetailViewModel = get()
}
