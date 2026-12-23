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
import org.example.mro.sharedLogic.core.network.NetworkConnectivityObserver
import org.example.mro.sharedLogic.core.network.NetworkState
import org.example.mro.sharedLogic.feature.home.domain.usecase.*

class HomeViewModel(
    private val getHomePageDataUseCase: GetHomePageDataUseCase,
    private val getUnreadNotificationsCountUseCase: GetUnreadNotificationsCountUseCase,
    private val getUnreadChatsCountUseCase: GetUnreadChatsCountUseCase,
    private val getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase,
    private val authLocalDataSource: AuthLocalDataSource,
    private val networkConnectivityObserver: NetworkConnectivityObserver? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<HomeUiEffect>()
    val uiEffect: SharedFlow<HomeUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadHomeData()
        observeNetworkConnectivity()
    }

    fun onIntent(intent: HomeUiIntent) {
        when (intent) {
            HomeUiIntent.LoadHomeData -> loadHomeData()
            HomeUiIntent.RefreshHomeData -> refreshHomeData()
            HomeUiIntent.ToggleCategoriesExpand -> _uiState.update { it.copy(isCategoriesExpanded = !it.isCategoriesExpanded) }
            is HomeUiIntent.OnSearchQueryChanged -> _uiState.update { it.copy(searchQuery = intent.query) }
            is HomeUiIntent.SelectCategory -> _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
            is HomeUiIntent.SelectCountry -> selectCountry(intent.countryName, intent.countryCode, intent.currencyCode)
            HomeUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun observeNetworkConnectivity() {
        val observer = networkConnectivityObserver ?: return
        viewModelScope.launch {
            observer.networkState.collect { state ->
                when (state) {
                    NetworkState.Unavailable -> {
                        _uiState.update { it.copy(isOfflineMode = true) }
                    }
                    NetworkState.Available -> {
                        if (_uiState.value.isOfflineMode) {
                            _uiState.update { it.copy(isOfflineMode = false) }
                            refreshHomeData()
                        }
                    }
                }
            }
        }
    }

    private fun selectCountry(name: String, code: String, currency: String) {
        authLocalDataSource.countryCode = code
        authLocalDataSource.currencyCode = currency
        _uiState.update {
            it.copy(selectedCountryName = name, selectedCountryCode = code)
        }
        loadHomeData()
    }

    private fun loadHomeData() {
        val partyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        val currencyCode = authLocalDataSource.currencyCode.takeIf { it.isNotBlank() } ?: "INR"
        val authToken = authLocalDataSource.authToken.takeIf { it.isNotBlank() }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            var notifCount = 0
            var chatCount = 0
            if (partyId != null) {
                try {
                    notifCount = getUnreadNotificationsCountUseCase(partyId, authToken)
                } catch (_: Exception) {}
                try {
                    getActiveSubscriptionUseCase(partyId, authToken)
                } catch (_: Exception) {}
            }
            try {
                chatCount = getUnreadChatsCountUseCase(authToken)
            } catch (_: Exception) {}

            getHomePageDataUseCase(partyId, currencyCode, authToken).collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isOfflineMode = false,
                                homePageData = result.data,
                                unreadNotificationsCount = notifCount,
                                unreadChatsCount = chatCount
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isOfflineMode = true,
                                error = if (it.homePageData.banners.isEmpty()) result.message else null,
                                unreadNotificationsCount = notifCount,
                                unreadChatsCount = chatCount
                            )
                        }
                    }
                    NetworkResult.Loading -> {
                        if (_uiState.value.homePageData.banners.isEmpty()) {
                            _uiState.update { state -> state.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }

    private fun refreshHomeData() {
        val partyId = authLocalDataSource.partyId.takeIf { it.isNotBlank() }
        val currencyCode = authLocalDataSource.currencyCode.takeIf { it.isNotBlank() } ?: "INR"
        val authToken = authLocalDataSource.authToken.takeIf { it.isNotBlank() }

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }

            getHomePageDataUseCase(partyId, currencyCode, authToken).collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                isOfflineMode = false,
                                homePageData = result.data
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                isOfflineMode = true
                            )
                        }
                    }
                    NetworkResult.Loading -> {}
                }
            }
        }
    }

    fun observeUiState(onState: (HomeUiState) -> Unit): () -> Unit {
        val job = viewModelScope.launch {
            _uiState.collect { onState(it) }
        }
        return { job.cancel() }
    }

    fun observeUiEffect(onEffect: (HomeUiEffect) -> Unit): () -> Unit {
        val job = viewModelScope.launch {
            _uiEffect.collect { onEffect(it) }
        }
        return { job.cancel() }
    }
}
