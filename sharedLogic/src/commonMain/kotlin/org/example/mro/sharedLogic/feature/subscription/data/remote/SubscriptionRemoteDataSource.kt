package org.example.mro.sharedLogic.feature.subscription.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.subscription.data.model.ActiveSubscriptionResponseDto
import org.example.mro.sharedLogic.feature.subscription.data.model.CreateSubscriptionRequestDto
import org.example.mro.sharedLogic.feature.subscription.data.model.CreateSubscriptionResponseDto
import org.example.mro.sharedLogic.feature.subscription.data.model.SubscriptionPlansResponseDto

class SubscriptionRemoteDataSource(private val client: HttpClient) {

    suspend fun getSubscriptionPlans(partyId: String, authToken: String? = null): SubscriptionPlansResponseDto {
        val validPartyId = partyId.ifBlank { "0" }
        val url = "${ApiConstants.SUBSCRIPTION_PLANS}/$validPartyId"
        return client.get(url) {
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun getActiveSubscription(partyId: String, authToken: String? = null): ActiveSubscriptionResponseDto {
        val validPartyId = partyId.ifBlank { "0" }
        val url = "${ApiConstants.ACTIVE_SUBSCRIPTION}$validPartyId"
        return client.get(url) {
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun createSubscription(
        request: CreateSubscriptionRequestDto,
        authToken: String? = null
    ): CreateSubscriptionResponseDto {
        return client.post(ApiConstants.CREATE_SUBSCRIPTION) {
            contentType(ContentType.Application.Json)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
            setBody(request)
        }.body()
    }
}
