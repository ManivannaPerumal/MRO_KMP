package org.example.mro.sharedLogic.feature.product.presentation

import org.example.mro.sharedLogic.feature.product.domain.model.SellerProductItem
import org.example.mro.sharedLogic.feature.product.domain.model.SellerServiceItem

data class SellerProductUiState(
    val isProductMode: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val products: List<SellerProductItem> = emptyList(),
    val services: List<SellerServiceItem> = emptyList(),
    val isDeleting: Boolean = false,
    val error: String? = null
)

sealed interface SellerProductUiIntent {
    data class InitMode(val isProduct: Boolean) : SellerProductUiIntent
    data object LoadProducts : SellerProductUiIntent
    data object RefreshProducts : SellerProductUiIntent
    data class OnSearchQueryChanged(val query: String) : SellerProductUiIntent
    data class DeleteProduct(val productId: String) : SellerProductUiIntent
    data class DeleteService(val serviceId: String) : SellerProductUiIntent
    data class ToggleSoldOut(val productId: String, val soldOut: Boolean) : SellerProductUiIntent
    data object ClearError : SellerProductUiIntent
}

sealed interface SellerProductUiEffect {
    data class ShowToast(val message: String) : SellerProductUiEffect
}
