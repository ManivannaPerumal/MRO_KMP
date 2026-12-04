package org.example.mro.sharedLogic.feature.home.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData

interface HomeRepository {
    suspend fun getHomePageData(partyId: String? = null): NetworkResult<HomePageData>
    suspend fun getCategoryMaster(): NetworkResult<List<Category>>
}
