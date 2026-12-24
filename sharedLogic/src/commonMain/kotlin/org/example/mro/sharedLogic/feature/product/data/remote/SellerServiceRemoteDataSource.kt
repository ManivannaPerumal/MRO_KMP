package org.example.mro.sharedLogic.feature.product.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.AddProductResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.MyServiceListResponseDto

class SellerServiceRemoteDataSource(private val client: HttpClient) {

    suspend fun getMyServices(
        partyId: String,
        search: String = "",
        authToken: String? = null
    ): MyServiceListResponseDto {
        return client.get(ApiConstants.MY_SERVICES) {
            parameter("buyerPartyId", partyId)
            if (search.isNotBlank()) parameter("search", search)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun deleteService(
        serviceId: String,
        authToken: String? = null
    ): AddProductResponseDto {
        return client.delete(ApiConstants.DELETE_SERVICE) {
            parameter("serviceId", serviceId)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }
}
