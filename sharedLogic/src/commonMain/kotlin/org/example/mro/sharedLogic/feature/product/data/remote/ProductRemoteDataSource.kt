package org.example.mro.sharedLogic.feature.product.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.ProductDetailResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.SearchProductResponseDto

class ProductRemoteDataSource(private val client: HttpClient) {

    suspend fun getProductInfo(
        productId: String,
        buyerPartyId: String? = null,
        authToken: String? = null
    ): ProductDetailResponseDto {
        return client.get(ApiConstants.PRODUCT_INFO) {
            parameter("productId", productId)
            buyerPartyId?.takeIf { it.isNotBlank() }?.let { parameter("buyerPartyId", it) }
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }

    suspend fun searchProducts(
        query: String,
        categoryId: String? = null,
        authToken: String? = null
    ): SearchProductResponseDto {
        return client.get(ApiConstants.PRODUCT_SEARCH) {
            parameter("search", query)
            categoryId?.takeIf { it.isNotBlank() }?.let { parameter("catID", it) }
            authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
        }.body()
    }

    suspend fun toggleFavourite(
        productId: String,
        buyerPartyId: String,
        isFav: Boolean = true,
        authToken: String? = null
    ): Boolean {
        return try {
            val response = client.post(ApiConstants.ADD_FAVOURITE) {
                parameter("buyerPartyId", buyerPartyId)
                parameter("productId", productId)
                parameter("serviceId", "")
                parameter("favourite", isFav)
                authToken?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
            }
            response.status.value == 200
        } catch (_: Exception) {
            false
        }
    }
}
