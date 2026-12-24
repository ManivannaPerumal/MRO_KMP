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
            ProductDetailUiIntent.ToggleShowPrice -> _uiState.update { it.copy(isShowPriceClicked = true) }
            ProductDetailUiIntent.ToggleFavourite -> toggleFavourite()
            ProductDetailUiIntent.FollowSeller -> followSeller()
            ProductDetailUiIntent.ContactSeller -> contactSeller()
            ProductDetailUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadProductDetail(productId: String) {
        val buyerPartyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        val authToken = authLocalDataSource.authToken.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getProductInfoUseCase(productId, buyerPartyId, authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, productDetail = result.data, isShowPriceClicked = false) }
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
        val authToken = authLocalDataSource.authToken
        if (buyerPartyId.isBlank()) {
            viewModelScope.launch {
                _uiEffect.emit(ProductDetailUiEffect.ShowToast("Please log in to add to favourites"))
            }
            return
        }
        viewModelScope.launch {
            val newFavStatus = !detail.isFavourite
            _uiState.update { it.copy(productDetail = detail.copy(isFavourite = newFavStatus)) }
            when (val result = toggleFavouriteUseCase(detail.id, buyerPartyId, newFavStatus, authToken)) {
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

    private fun followSeller() {
        val detail = _uiState.value.productDetail ?: return
        if (authLocalDataSource.partyId.isBlank()) {
            viewModelScope.launch {
                _uiEffect.emit(ProductDetailUiEffect.ShowToast("Please log in to follow seller"))
            }
            return
        }
        viewModelScope.launch {
            val newFollowing = !detail.isFollowing
            _uiState.update { it.copy(productDetail = detail.copy(isFollowing = newFollowing)) }
            _uiEffect.emit(ProductDetailUiEffect.ShowToast(if (newFollowing) "Following ${detail.sellerName}" else "Unfollowed ${detail.sellerName}"))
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
