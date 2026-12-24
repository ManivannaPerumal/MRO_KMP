package org.example.mro.sharedLogic.feature.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SellerProductResponseDto(
    @SerialName("content") val content: SellerProductContentContainerDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class SellerProductContentContainerDto(
    @SerialName("sellerProducts") val sellerProducts: SellerProductsPageDto? = null
)

@Serializable
data class SellerProductsPageDto(
    @SerialName("content") val content: List<SellerProductItemDto>? = null
)

@Serializable
data class SellerProductItemDto(
    @SerialName("productId") val productId: Long? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("price") val price: Double? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("productImage") val productImage: String? = null,
    @SerialName("productSubImage") val productSubImage: String? = null,
    @SerialName("productDescription") val productDescription: String? = null,
    @SerialName("parentCategoryId") val parentCategoryId: Long? = null,
    @SerialName("subCategoryId") val subCategoryId: Long? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("productType") val productType: String? = null,
    @SerialName("serialModelNumber") val serialModelNumber: String? = null,
    @SerialName("industrialType") val industrialType: String? = null,
    @SerialName("minQty") val minQty: String? = null,
    @SerialName("deliveryLabel") val deliveryLabel: String? = null,
    @SerialName("soldOut") val soldOut: String? = null,
    @SerialName("favouriteCount") val favouriteCount: Int? = null,
    @SerialName("sellerPartyId") val sellerPartyId: Long? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("sellerContactNumber") val sellerContactNumber: String? = null
)

@Serializable
data class UpdateSoldOutRequestDto(
    @SerialName("productId") val productId: String,
    @SerialName("partyId") val partyId: String,
    @SerialName("soldOut") val soldOut: String
)

@Serializable
data class DeleteProductRequestDto(
    @SerialName("productId") val productId: String,
    @SerialName("sellerPartyId") val sellerPartyId: String
)
