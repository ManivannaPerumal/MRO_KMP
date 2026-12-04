package org.example.mro.sharedLogic.feature.home.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.home.data.model.CategoryDto
import org.example.mro.sharedLogic.feature.home.data.model.HomePageResponseDto

class HomeRemoteDataSource(private val client: HttpClient) {

    suspend fun getHomePageData(partyId: String? = null): HomePageResponseDto {
        return client.get(ApiConstants.PRODUCT_HOME) {
            partyId?.let { parameter("partyId", it) }
        }.body()
    }

    suspend fun getCategoryMaster(): List<CategoryDto> {
        return client.get(ApiConstants.GET_CATEGORY_MASTER).body()
    }
}
