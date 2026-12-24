package org.example.mro.sharedLogic.feature.product.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.home.domain.usecase.GetCategoryMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.model.ProductSortType
import org.example.mro.sharedLogic.feature.product.domain.usecase.SearchProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.ToggleFavouriteUseCase

class CategorySearchViewModel(
    private val searchProductsUseCase: SearchProductsUseCase,
    private val getCategoryMasterUseCase: GetCategoryMasterUseCase,
    private val toggleFavouriteUseCase: ToggleFavouriteUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategorySearchUiState())
    val uiState: StateFlow<CategorySearchUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<CategorySearchUiEffect>()
    val uiEffect: SharedFlow<CategorySearchUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadCategoryMaster()
    }

    fun onIntent(intent: CategorySearchUiIntent) {
        when (intent) {
            is CategorySearchUiIntent.InitSearch -> {
                _uiState.update {
                    it.copy(
                        selectedCategoryId = intent.categoryId,
                        categoryName = intent.categoryName,
                        searchQuery = intent.initialQuery
                    )
                }
                searchProducts()
            }
            is CategorySearchUiIntent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                searchProducts()
            }
            is CategorySearchUiIntent.SelectCategory -> {
                _uiState.update {
                    it.copy(
                        selectedCategoryId = intent.categoryId,
                        categoryName = intent.categoryName
                    )
                }
                searchProducts()
            }
            is CategorySearchUiIntent.SelectSortType -> {
                _uiState.update { it.copy(sortType = intent.sortType) }
                sortProductsList(intent.sortType)
            }
            is CategorySearchUiIntent.ToggleFavourite -> toggleFavourite(intent.productId)
            CategorySearchUiIntent.Refresh -> searchProducts()
            CategorySearchUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadCategoryMaster() {
        viewModelScope.launch {
            when (val result = getCategoryMasterUseCase()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(categories = result.data) }
                }
                else -> {}
            }
        }
    }

    private fun searchProducts() {
        val catId = _uiState.value.selectedCategoryId.takeIf { it.isNotBlank() }
        val query = _uiState.value.searchQuery
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = searchProductsUseCase(query, catId, authToken)) {
                is NetworkResult.Success -> {
                    val sortedList = applySort(result.data, _uiState.value.sortType)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            products = sortedList
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.message
                        )
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun sortProductsList(sortType: ProductSortType) {
        val currentProducts = _uiState.value.products
        _uiState.update { it.copy(products = applySort(currentProducts, sortType)) }
    }

    private fun applySort(list: List<ProductDetail>, sortType: ProductSortType): List<ProductDetail> {
        return when (sortType) {
            ProductSortType.PRICE_LOW_TO_HIGH -> list.sortedBy { it.price }
            ProductSortType.PRICE_HIGH_TO_LOW -> list.sortedByDescending { it.price }
            ProductSortType.DATE_OLD_TO_NEW -> list
            ProductSortType.DATE_NEW_TO_OLD -> list
        }
    }

    private fun toggleFavourite(productId: String) {
        val buyerPartyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken
        if (buyerPartyId.isBlank()) {
            viewModelScope.launch {
                _uiEffect.emit(CategorySearchUiEffect.ShowToast("Please log in to add to favourites"))
            }
            return
        }
        viewModelScope.launch {
            val currentList = _uiState.value.products
            val index = currentList.indexWhere { it.id == productId }
            if (index != -1) {
                val item = currentList[index]
                val newFavStatus = !item.isFavourite
                val updatedList = currentList.toMutableList()
                updatedList[index] = item.copy(isFavourite = newFavStatus)
                _uiState.update { it.copy(products = updatedList) }

                when (val result = toggleFavouriteUseCase(productId, buyerPartyId, newFavStatus, authToken)) {
                    is NetworkResult.Success -> {
                        _uiEffect.emit(CategorySearchUiEffect.ShowToast(if (newFavStatus) "Added to favourites" else "Removed from favourites"))
                    }
                    is NetworkResult.Error -> {
                        // Revert on error
                        updatedList[index] = item
                        _uiState.update { it.copy(products = updatedList) }
                        _uiEffect.emit(CategorySearchUiEffect.ShowToast(result.message))
                    }
                    NetworkResult.Loading -> {}
                }
            }
        }
    }

    private inline fun <T> List<T>.indexWhere(predicate: (T) -> Boolean): Int {
        for (i in indices) {
            if (predicate(this[i])) return i
        }
        return -1
    }
}
