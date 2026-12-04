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
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetProductInfoUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.ToggleFavouriteUseCase

class ProductDetailViewModel(
    private val getProductInfoUseCase: GetProductInfoUseCase,
    private val toggleFavouriteUseCase: ToggleFavouriteUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<ProductDetailUiEffect>()
    val uiEffect: SharedFlow<ProductDetailUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: ProductDetailUiIntent) {
        when (intent) {
            is ProductDetailUiIntent.LoadProductDetail -> loadProductDetail(intent.productId)
            ProductDetailUiIntent.ToggleFavourite -> toggleFavourite()
            ProductDetailUiIntent.ContactSeller -> contactSeller()
            ProductDetailUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadProductDetail(productId: String) {
        val buyerPartyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getProductInfoUseCase(productId, buyerPartyId)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, productDetail = result.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun toggleFavourite() {
        val detail = _uiState.value.productDetail ?: return
        val buyerPartyId = authLocalDataSource.partyId
        if (buyerPartyId.isBlank()) {
            viewModelScope.launch {
                _uiEffect.emit(ProductDetailUiEffect.ShowToast("Please log in to add to favourites"))
            }
            return
        }
        viewModelScope.launch {
            val newFavStatus = !detail.isFavourite
            _uiState.update { it.copy(productDetail = detail.copy(isFavourite = newFavStatus)) }
            when (val result = toggleFavouriteUseCase(detail.id, buyerPartyId)) {
                is NetworkResult.Success -> {
                    _uiEffect.emit(ProductDetailUiEffect.ShowToast(if (newFavStatus) "Added to favourites" else "Removed from favourites"))
                }
                is NetworkResult.Error -> {
                    // Revert state on error
                    _uiState.update { it.copy(productDetail = detail.copy(isFavourite = !newFavStatus), error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun contactSeller() {
        val detail = _uiState.value.productDetail ?: return
        viewModelScope.launch {
            if (detail.sellerMobile.isNotBlank()) {
                _uiEffect.emit(ProductDetailUiEffect.CallSeller(detail.sellerMobile))
            } else if (detail.sellerPartyId.isNotBlank()) {
                _uiEffect.emit(ProductDetailUiEffect.OpenChat(detail.sellerPartyId, detail.sellerName))
            }
        }
    }
}
