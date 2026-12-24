package org.example.mro.sharedLogic.feature.home.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.home.data.model.*

class HomeRemoteDataSource(private val client: HttpClient) {

    suspend fun getHomePageData(
        buyerPartyId: String? = null,
        currencyCode: String? = null,
        authToken: String? = null
    ): HomePageResponseDto {
        return client.get(ApiConstants.PRODUCT_HOME) {
            buyerPartyId?.let { if (it.isNotBlank()) parameter("buyerPartyId", it) }
            currencyCode?.let { if (it.isNotBlank()) parameter("currencyCode", it) }
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }

    suspend fun getCategoryMaster(): CategoryMasterResponseDto {
        return client.get(ApiConstants.GET_CATEGORY_MASTER).body()
    }

    suspend fun getUnreadNotifications(partyId: String, authToken: String? = null): NotificationListResponseDto {
        return client.get("${ApiConstants.UNREAD_NOTIFICATIONS}$partyId") {
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }

    suspend fun getChatList(authToken: String? = null): List<ChatListDto> {
        return client.get(ApiConstants.CHAT_LIST) {
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }

    suspend fun getActiveSubscription(partyId: String, authToken: String? = null): ActiveSubscriptionResponseDto {
        return client.get("${ApiConstants.ACTIVE_SUBSCRIPTION}$partyId") {
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }
}
