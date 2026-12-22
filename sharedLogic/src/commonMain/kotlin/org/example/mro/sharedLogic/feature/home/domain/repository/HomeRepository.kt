package org.example.mro.sharedLogic.feature.home.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData

interface HomeRepository {
    suspend fun getHomePageData(partyId: String? = null, currencyCode: String? = null, authToken: String? = null): NetworkResult<HomePageData>
    suspend fun getCategoryMaster(): NetworkResult<List<Category>>
    suspend fun getUnreadNotificationsCount(partyId: String, authToken: String? = null): Int
    suspend fun getUnreadChatsCount(authToken: String? = null): Int
    suspend fun getActiveSubscriptionDetail(partyId: String, authToken: String? = null): String?
}
