package org.example.mro.sharedLogic.feature.subscription.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.subscription.domain.model.ActiveSubscriptionDetail
import org.example.mro.sharedLogic.feature.subscription.domain.model.SubscriptionPlan
import org.example.mro.sharedLogic.feature.subscription.domain.repository.SubscriptionRepository

class GetSubscriptionPlansUseCase(
    private val repository: SubscriptionRepository
) {
    suspend operator fun invoke(partyId: String, authToken: String?): NetworkResult<List<SubscriptionPlan>> {
        return repository.getSubscriptionPlans(partyId, authToken)
    }
}

class GetActiveSubscriptionUseCase(
    private val repository: SubscriptionRepository
) {
    suspend operator fun invoke(partyId: String, authToken: String?): NetworkResult<ActiveSubscriptionDetail> {
        return repository.getActiveSubscription(partyId, authToken)
    }
}

class CreateSubscriptionUseCase(
    private val repository: SubscriptionRepository
) {
    suspend operator fun invoke(
        partyId: String,
        plan: SubscriptionPlan,
        paymentId: String = "",
        paymentStatus: String = "SUCCESS",
        authToken: String?
    ): NetworkResult<String> {
        return repository.createSubscription(partyId, plan, paymentId, paymentStatus, authToken)
    }
}
