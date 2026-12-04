package org.example.mro.sharedLogic.feature.product.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.ProductDetailResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.SearchProductResponseDto

class ProductRemoteDataSource(private val client: HttpClient) {

    suspend fun getProductInfo(productId: String, buyerPartyId: String? = null): ProductDetailResponseDto {
        return client.get(ApiConstants.PRODUCT_INFO) {
            parameter("productId", productId)
            buyerPartyId?.let { parameter("buyerPartyId", it) }
        }.body()
    }

    suspend fun searchProducts(query: String, categoryId: String? = null): SearchProductResponseDto {
        return client.get(ApiConstants.PRODUCT_SEARCH) {
            parameter("search", query)
            categoryId?.let { parameter("catID", it) }
        }.body()
    }

    suspend fun toggleFavourite(productId: String, buyerPartyId: String): Boolean {
        return client.post(ApiConstants.ADD_FAVOURITE) {
            parameter("buyerPartyId", buyerPartyId)
            contentType(ContentType.Application.Json)
            setBody(mapOf("productId" to productId))
        }.body()
    }
}
