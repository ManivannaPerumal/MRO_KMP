package org.example.mro.sharedLogic.feature.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailDto(
    @SerialName("productId") val productId: String? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("images") val images: List<String>? = null,
    @SerialName("sellerPartyId") val sellerPartyId: String? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("sellerMobile") val sellerMobile: String? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("isFavourite") val isFavourite: Boolean? = null,
    @SerialName("isSoldOut") val isSoldOut: Boolean? = null
)

@Serializable
data class ProductDetailResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("data") val data: ProductDetailDto? = null
)

@Serializable
data class SearchProductResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("products") val products: List<ProductDetailDto>? = null
)
