package org.example.mro.sharedLogic.feature.subscription.presentation

import org.example.mro.sharedLogic.feature.subscription.domain.model.ActiveSubscriptionDetail
import org.example.mro.sharedLogic.feature.subscription.domain.model.SubscriptionPlan

data class SubscriptionUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val activeSubscription: ActiveSubscriptionDetail? = null,
    val plans: List<SubscriptionPlan> = emptyList(),
    val selectedPlanIndex: Int = 0,
    val error: String? = null
) {
    val selectedPlan: SubscriptionPlan?
        get() = plans.getOrNull(selectedPlanIndex)
}

sealed interface SubscriptionUiIntent {
    data object LoadData : SubscriptionUiIntent
    data class SelectPlan(val index: Int) : SubscriptionUiIntent
    data object SubmitSubscription : SubscriptionUiIntent
    data object ClearError : SubscriptionUiIntent
}

sealed interface SubscriptionUiEffect {
    data class ShowToast(val message: String) : SubscriptionUiEffect
    data object SubscriptionSuccess : SubscriptionUiEffect
}
