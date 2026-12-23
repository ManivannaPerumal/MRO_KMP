package org.example.mro.sharedLogic.feature.subscription.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.subscription.domain.model.ActiveSubscriptionDetail
import org.example.mro.sharedLogic.feature.subscription.domain.model.SubscriptionPlan

interface SubscriptionRepository {
    suspend fun getSubscriptionPlans(partyId: String, authToken: String?): NetworkResult<List<SubscriptionPlan>>
    suspend fun getActiveSubscription(partyId: String, authToken: String?): NetworkResult<ActiveSubscriptionDetail>
    suspend fun createSubscription(
        partyId: String,
        plan: SubscriptionPlan,
        paymentId: String = "",
        paymentStatus: String = "SUCCESS",
        authToken: String?
    ): NetworkResult<String>
}
