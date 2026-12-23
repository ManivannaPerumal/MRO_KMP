package org.example.mro.sharedLogic.feature.subscription.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.subscription.data.model.CreateSubscriptionRequestDto
import org.example.mro.sharedLogic.feature.subscription.data.remote.SubscriptionRemoteDataSource
import org.example.mro.sharedLogic.feature.subscription.domain.model.ActiveSubscriptionDetail
import org.example.mro.sharedLogic.feature.subscription.domain.model.SubscriptionPlan
import org.example.mro.sharedLogic.feature.subscription.domain.repository.SubscriptionRepository

class SubscriptionRepositoryImpl(
    private val remoteDataSource: SubscriptionRemoteDataSource
) : SubscriptionRepository {

    override suspend fun getSubscriptionPlans(partyId: String, authToken: String?): NetworkResult<List<SubscriptionPlan>> {
        return try {
            val response = remoteDataSource.getSubscriptionPlans(partyId, authToken)
            val dtos = response.content?.sellerSubscriptionPlans ?: emptyList()
            val plans = dtos.map { dto ->
                SubscriptionPlan(
                    planId = dto.planId.orEmpty(),
                    planName = dto.planName.orEmpty(),
                    planDetail = dto.planDetail.orEmpty(),
                    planValidity = dto.planValidity ?: "30",
                    currency = dto.currency?.uppercase() ?: "SGD",
                    planAmount = dto.planAmount ?: 0.0,
                    discountPercentage = dto.discountPercentage ?: 0.0,
                    discountAmount = dto.discountAmount ?: 0.0,
                    taxPercentage = dto.taxPercentage ?: 0.0
                )
            }
            NetworkResult.Success(plans)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch subscription plans", throwable = e)
        }
    }

    override suspend fun getActiveSubscription(
        partyId: String,
        authToken: String?
    ): NetworkResult<ActiveSubscriptionDetail> {
        return try {
            val response = remoteDataSource.getActiveSubscription(partyId, authToken)
            val dto = response.content?.activeSubscription
            if (response.responseCode == 200 && dto != null) {
                val endDate = dto.planEndDate.orEmpty()
                val validDate = if (endDate.contains(" ")) endDate.split(" ").first() else endDate
                val activeDetail = ActiveSubscriptionDetail(
                    subscriptionId = dto.subscriptionId?.toString().orEmpty(),
                    planId = dto.planId.orEmpty(),
                    currency = dto.currency?.uppercase() ?: "SGD",
                    amountPaid = dto.amountPaid ?: 0.0,
                    planStartDate = dto.planStartDate.orEmpty(),
                    planEndDate = endDate,
                    validUntilDate = validDate,
                    status = dto.subscriptionStatusId.orEmpty()
                )
                NetworkResult.Success(activeDetail)
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "No active subscription")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch active subscription", throwable = e)
        }
    }

    override suspend fun createSubscription(
        partyId: String,
        plan: SubscriptionPlan,
        paymentId: String,
        paymentStatus: String,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val request = CreateSubscriptionRequestDto(
                partyId = partyId.toLongOrNull() ?: 0L,
                planId = plan.planId,
                currency = plan.currency,
                planAmount = plan.planAmount,
                discountPercentage = plan.discountPercentage,
                discountAmount = plan.discountAmount,
                taxPercentage = plan.taxPercentage,
                amountPaid = plan.planAmount,
                paymentId = paymentId,
                paymentStatus = paymentStatus
            )
            val response = remoteDataSource.createSubscription(request, authToken)
            if (response.responseCode == 200) {
                val successMessage = if (plan.isFree) "Subscribed successfully!" else "Paid & Subscribed successfully!"
                NetworkResult.Success(response.responseMsg ?: successMessage)
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to activate subscription")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to create subscription", throwable = e)
        }
    }
}
