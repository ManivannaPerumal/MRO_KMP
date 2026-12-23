package org.example.mro.sharedLogic.feature.subscription.presentation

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
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.CreateSubscriptionUseCase
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetActiveSubscriptionUseCase
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetSubscriptionPlansUseCase

class SubscriptionViewModel(
    private val getSubscriptionPlansUseCase: GetSubscriptionPlansUseCase,
    private val getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase,
    private val createSubscriptionUseCase: CreateSubscriptionUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<SubscriptionUiEffect>()
    val uiEffect: SharedFlow<SubscriptionUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadData()
    }

    fun onIntent(intent: SubscriptionUiIntent) {
        when (intent) {
            SubscriptionUiIntent.LoadData -> loadData()
            is SubscriptionUiIntent.SelectPlan -> selectPlan(intent.index)
            SubscriptionUiIntent.SubmitSubscription -> submitSubscription()
            SubscriptionUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    fun loadData() {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // 1. Fetch Active Subscription
            if (partyId.isNotBlank()) {
                when (val activeResult = getActiveSubscriptionUseCase(partyId, authToken)) {
                    is NetworkResult.Success -> {
                        _uiState.update { it.copy(activeSubscription = activeResult.data) }
                    }
                    else -> {}
                }
            }

            // 2. Fetch Plans List with partyId
            when (val plansResult = getSubscriptionPlansUseCase(partyId, authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            plans = plansResult.data,
                            selectedPlanIndex = 0
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = plansResult.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun selectPlan(index: Int) {
        if (index in 0 until _uiState.value.plans.size) {
            _uiState.update { it.copy(selectedPlanIndex = index) }
        }
    }

    private fun submitSubscription() {
        val state = _uiState.value
        val selectedPlan = state.selectedPlan ?: return
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }

            when (val result = createSubscriptionUseCase(
                partyId = partyId,
                plan = selectedPlan,
                paymentId = "",
                paymentStatus = "SUCCESS",
                authToken = authToken
            )) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _uiEffect.emit(SubscriptionUiEffect.ShowToast(result.data))
                    _uiEffect.emit(SubscriptionUiEffect.SubscriptionSuccess)
                    // Reload active subscription data
                    loadData()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                    _uiEffect.emit(SubscriptionUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }
}
