package org.example.mro.sharedLogic.feature.product.presentation

import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.model.ProductSortType

data class CategorySearchUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val selectedCategoryId: String = "",
    val categoryName: String = "",
    val searchQuery: String = "",
    val sortType: ProductSortType = ProductSortType.DATE_NEW_TO_OLD,
    val categories: List<Category> = emptyList(),
    val products: List<ProductDetail> = emptyList(),
    val error: String? = null
)

sealed interface CategorySearchUiIntent {
    data class InitSearch(val categoryId: String, val categoryName: String, val initialQuery: String = "") : CategorySearchUiIntent
    data class OnSearchQueryChanged(val query: String) : CategorySearchUiIntent
    data class SelectCategory(val categoryId: String, val categoryName: String) : CategorySearchUiIntent
    data class SelectSortType(val sortType: ProductSortType) : CategorySearchUiIntent
    data class ToggleFavourite(val productId: String) : CategorySearchUiIntent
    data object Refresh : CategorySearchUiIntent
    data object ClearError : CategorySearchUiIntent
}

sealed interface CategorySearchUiEffect {
    data class ShowToast(val message: String) : CategorySearchUiEffect
}
