package org.example.mro.sharedLogic.feature.home.presentation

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
import org.example.mro.sharedLogic.feature.home.domain.usecase.GetHomePageDataUseCase

class HomeViewModel(
    private val getHomePageDataUseCase: GetHomePageDataUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<HomeUiEffect>()
    val uiEffect: SharedFlow<HomeUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadHomeData()
    }

    fun onIntent(intent: HomeUiIntent) {
        when (intent) {
            HomeUiIntent.LoadHomeData -> loadHomeData()
            HomeUiIntent.RefreshHomeData -> refreshHomeData()
            is HomeUiIntent.OnSearchQueryChanged -> _uiState.update { it.copy(searchQuery = intent.query) }
            is HomeUiIntent.SelectCategory -> _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
            HomeUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun loadHomeData() {
        val partyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getHomePageDataUseCase(partyId)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, homePageData = result.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun refreshHomeData() {
        val partyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            when (val result = getHomePageDataUseCase(partyId)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isRefreshing = false, homePageData = result.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isRefreshing = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }
}
