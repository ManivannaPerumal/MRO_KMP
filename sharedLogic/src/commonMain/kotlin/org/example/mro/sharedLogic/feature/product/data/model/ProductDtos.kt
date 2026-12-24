package org.example.mro.sharedLogic.feature.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailDto(
    @SerialName("productId") val productId: Long? = null,
    @SerialName("sellerPartyId") val sellerPartyId: Long? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("sellerContactNumber") val sellerContactNumber: String? = null,
    @SerialName("subCategoryId") val subCategoryId: Long? = null,
    @SerialName("parentCategoryId") val parentCategoryId: Long? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("favourite") val favourite: Int? = null,
    @SerialName("following") val following: Int? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("productImage") val productImage: String? = null,
    @SerialName("productSubImage") val productSubImage: String? = null,
    @SerialName("price") val price: Double? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("productDescription") val productDescription: String? = null,
    @SerialName("productType") val productType: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("serialModelNumber") val serialModelNumber: String? = null,
    @SerialName("industrialType") val industrialType: String? = null,
    @SerialName("soldOut") val soldOut: String? = null,
    @SerialName("deliveryId") val deliveryId: Int? = null,
    @SerialName("deliveryLabel") val deliveryLabel: String? = null,
    @SerialName("minQty") val minQty: String? = null
)

@Serializable
data class ProductDetailResponseDto(
    @SerialName("content") val content: ProductDetailDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class SearchProductResponseDto(
    @SerialName("content") val content: SearchProductContentContainerDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class SearchProductContentContainerDto(
    @SerialName("productsList") val productsList: SearchProductsPageDto? = null
)

@Serializable
data class SearchProductsPageDto(
    @SerialName("content") val content: List<ProductDetailDto>? = null
)
