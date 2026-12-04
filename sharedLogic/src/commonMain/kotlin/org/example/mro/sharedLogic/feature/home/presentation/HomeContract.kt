package org.example.mro.sharedLogic.feature.home.presentation

import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val homePageData: HomePageData = HomePageData(),
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val error: String? = null
)

sealed interface HomeUiIntent {
    data object LoadHomeData : HomeUiIntent
    data object RefreshHomeData : HomeUiIntent
    data class OnSearchQueryChanged(val query: String) : HomeUiIntent
    data class SelectCategory(val categoryId: String) : HomeUiIntent
    data object ClearError : HomeUiIntent
}

sealed interface HomeUiEffect {
    data class NavigateToProductDetail(val productId: String) : HomeUiEffect
    data class NavigateToCategoryProducts(val categoryId: String, val categoryName: String) : HomeUiEffect
    data class NavigateToSearch(val query: String) : HomeUiEffect
    data class ShowToast(val message: String) : HomeUiEffect
}
