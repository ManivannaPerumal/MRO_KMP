package org.example.mro.sharedLogic.feature.product.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.AddProductResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.SellerProductResponseDto

class SellerProductRemoteDataSource(private val client: HttpClient) {

    suspend fun getSellerProducts(
        partyId: String,
        search: String = "",
        authToken: String? = null
    ): SellerProductResponseDto {
        return client.get(ApiConstants.SELLER_PRODUCTS) {
            parameter("sellerPartyId", partyId)
            if (search.isNotBlank()) parameter("search", search)
            parameter("page", 0)
            parameter("size", 100)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun deleteProduct(
        productId: String,
        sellerPartyId: String,
        authToken: String? = null
    ): AddProductResponseDto {
        return client.delete(ApiConstants.DELETE_PRODUCT) {
            parameter("sellerPartyId", sellerPartyId)
            parameter("productId", productId)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun updateSoldOut(
        productId: String,
        partyId: String,
        soldOut: String,
        authToken: String? = null
    ): AddProductResponseDto {
        return client.put(ApiConstants.UPDATE_SOLDOUT) {
            parameter("productId", productId)
            parameter("sellerPartyId", partyId)
            parameter("soldoutFlag", soldOut)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }
}
