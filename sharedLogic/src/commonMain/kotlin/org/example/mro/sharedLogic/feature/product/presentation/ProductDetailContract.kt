package org.example.mro.sharedLogic.feature.product.presentation

import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail

data class ProductDetailUiState(
    val isLoading: Boolean = false,
    val isShowPriceClicked: Boolean = false,
    val productDetail: ProductDetail? = null,
    val error: String? = null
)

sealed interface ProductDetailUiIntent {
    data class LoadProductDetail(val productId: String) : ProductDetailUiIntent
    data object ToggleShowPrice : ProductDetailUiIntent
    data object ToggleFavourite : ProductDetailUiIntent
    data object FollowSeller : ProductDetailUiIntent
    data object ContactSeller : ProductDetailUiIntent
    data object ClearError : ProductDetailUiIntent
}

sealed interface ProductDetailUiEffect {
    data class CallSeller(val mobileNumber: String) : ProductDetailUiEffect
    data class OpenChat(val sellerPartyId: String, val sellerName: String) : ProductDetailUiEffect
    data class ShowToast(val message: String) : ProductDetailUiEffect
}
