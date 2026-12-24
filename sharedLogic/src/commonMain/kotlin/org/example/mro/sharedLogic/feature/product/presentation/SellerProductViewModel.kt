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
import org.example.mro.sharedLogic.feature.product.domain.usecase.DeleteSellerProductUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.DeleteServiceUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetMyServicesUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetSellerProductsUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.UpdateSoldOutUseCase

class SellerProductViewModel(
    private val getSellerProductsUseCase: GetSellerProductsUseCase,
    private val deleteSellerProductUseCase: DeleteSellerProductUseCase,
    private val getMyServicesUseCase: GetMyServicesUseCase,
    private val deleteServiceUseCase: DeleteServiceUseCase,
    private val updateSoldOutUseCase: UpdateSoldOutUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(SellerProductUiState())
    val uiState: StateFlow<SellerProductUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<SellerProductUiEffect>()
    val uiEffect: SharedFlow<SellerProductUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadData()
    }

    fun onIntent(intent: SellerProductUiIntent) {
        when (intent) {
            is SellerProductUiIntent.InitMode -> {
                _uiState.update { it.copy(isProductMode = intent.isProduct, searchQuery = "") }
                loadData()
            }
            SellerProductUiIntent.LoadProducts -> loadData()
            SellerProductUiIntent.RefreshProducts -> refreshData()
            is SellerProductUiIntent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                loadData(intent.query)
            }
            is SellerProductUiIntent.DeleteProduct -> deleteProduct(intent.productId)
            is SellerProductUiIntent.DeleteService -> deleteService(intent.serviceId)
            is SellerProductUiIntent.ToggleSoldOut -> toggleSoldOut(intent.productId, intent.soldOut)
            SellerProductUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadData(searchQuery: String = _uiState.value.searchQuery) {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            if (_uiState.value.isProductMode) {
                when (val result = getSellerProductsUseCase(partyId, searchQuery, authToken)) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                products = result.data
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
            } else {
                when (val result = getMyServicesUseCase(partyId, searchQuery, authToken)) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                services = result.data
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
    }

    private fun refreshData() {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }

            if (_uiState.value.isProductMode) {
                when (val result = getSellerProductsUseCase(partyId, _uiState.value.searchQuery, authToken)) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                products = result.data
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                error = result.message
                            )
                        }
                    }
                    NetworkResult.Loading -> {}
                }
            } else {
                when (val result = getMyServicesUseCase(partyId, _uiState.value.searchQuery, authToken)) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                services = result.data
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                error = result.message
                            )
                        }
                    }
                    NetworkResult.Loading -> {}
                }
            }
        }
    }

    private fun deleteProduct(productId: String) {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }

            when (val result = deleteSellerProductUseCase(productId, partyId, authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.data))
                    loadData()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun deleteService(serviceId: String) {
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }

            when (val result = deleteServiceUseCase(serviceId, authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.data))
                    loadData()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun toggleSoldOut(productId: String, soldOut: Boolean) {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            when (val result = updateSoldOutUseCase(productId, partyId, soldOut, authToken)) {
                is NetworkResult.Success -> {
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.data))
                    loadData()
                }
                is NetworkResult.Error -> {
                    _uiEffect.emit(SellerProductUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }
}
