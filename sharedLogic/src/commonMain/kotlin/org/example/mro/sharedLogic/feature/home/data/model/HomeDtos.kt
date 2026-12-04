package org.example.mro.sharedLogic.feature.home.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    @SerialName("categoryId") val categoryId: String? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("categoryImage") val categoryImage: String? = null
)

@Serializable
data class BannerDto(
    @SerialName("bannerId") val bannerId: String? = null,
    @SerialName("bannerImage") val bannerImage: String? = null,
    @SerialName("bannerLink") val bannerLink: String? = null
)

@Serializable
data class ProductSummaryDto(
    @SerialName("productId") val productId: String? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("location") val location: String? = null
)

@Serializable
data class HomePageResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("banners") val banners: List<BannerDto>? = null,
    @SerialName("categories") val categories: List<CategoryDto>? = null,
    @SerialName("featuredProducts") val featuredProducts: List<ProductSummaryDto>? = null,
    @SerialName("newProducts") val newProducts: List<ProductSummaryDto>? = null
)
