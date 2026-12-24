package org.example.mro.sharedLogic.feature.home.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    @SerialName("categoryId") val categoryId: Long? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("categoryImageUrl") val categoryImageUrl: String? = null,
    @SerialName("categoryImage") val categoryImage: String? = null
) {
    val image: String? get() = categoryImageUrl ?: categoryImage
}

@Serializable
data class CategoryMasterResponseDto(
    @SerialName("content") val content: CategoryMasterContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class CategoryMasterContentDto(
    @SerialName("categoryMasterList") val categoryMasterList: List<CategoryDto>? = null
)

@Serializable
data class BannerDto(
    @SerialName("banner_id") val bannerId1: Long? = null,
    @SerialName("bannerId") val bannerId2: Long? = null,
    @SerialName("imageId") val imageId: Long? = null,
    @SerialName("banner_image_url") val bannerImageUrl1: String? = null,
    @SerialName("bannerImageUrl") val bannerImageUrl2: String? = null,
    @SerialName("image_url") val imageUrl1: String? = null,
    @SerialName("imageUrl") val imageUrl2: String? = null,
    @SerialName("bannerLink") val bannerLink: String? = null,
    @SerialName("redirectUrl") val redirectUrl: String? = null
) {
    val id: Long? get() = bannerId1 ?: bannerId2 ?: imageId
    val image: String? get() = bannerImageUrl1 ?: bannerImageUrl2 ?: imageUrl1 ?: imageUrl2
    val link: String? get() = bannerLink ?: redirectUrl
}

@Serializable
data class ProductSummaryDto(
    @SerialName("productId") val productId: Long? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("productImage") val productImage: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("soldOut") val soldOut: String? = null,
    @SerialName("favourite") val favourite: Int? = null,
    @SerialName("parentCategoryId") val parentCategoryId: Long? = null
) {
    val imageUrl: String? get() = productImage ?: image
}

@Serializable
data class ServiceSummaryDto(
    @SerialName("serviceId") val serviceId: Long? = null,
    @SerialName("serviceName") val serviceName: String? = null,
    @SerialName("serviceTypeName") val serviceTypeName: String? = null,
    @SerialName("companyName") val companyName: String? = null,
    @SerialName("contactName") val contactName: String? = null,
    @SerialName("serviceImageUrl") val serviceImageUrl: String? = null,
    @SerialName("serviceImage") val serviceImage: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("sellerName") val sellerName: String? = null,
    @SerialName("serviceAvailable") val serviceAvailable: String? = null
) {
    val name: String? get() = serviceName ?: serviceTypeName ?: companyName ?: contactName
    val image: String? get() = serviceImageUrl ?: serviceImage
}

@Serializable
data class CategorySectionDto(
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("list") val list: List<ProductSummaryDto>? = null
)

@Serializable
data class ProductListContentDto(
    @SerialName("content") val content: List<ProductSummaryDto>? = null
)

@Serializable
data class ServiceListContentDto(
    @SerialName("content") val content: List<ServiceSummaryDto>? = null
)

@Serializable
data class HomePageContentDto(
    @SerialName("bannerMaster") val bannerMaster: List<BannerDto>? = null,
    @SerialName("sliderImages") val sliderImages: List<BannerDto>? = null,
    @SerialName("topCategoryList") val topCategoryList: List<CategoryDto>? = null,
    @SerialName("newProductsList") val newProductsList: ProductListContentDto? = null,
    @SerialName("homeScreenCategoryProductList") val homeScreenCategoryProductList: List<CategorySectionDto>? = null,
    @SerialName("newServicesList") val newServicesList: ServiceListContentDto? = null,
    @SerialName("appLink") val appLink: String? = null
) {
    val banners: List<BannerDto> get() = if (!bannerMaster.isNullOrEmpty()) bannerMaster else (sliderImages ?: emptyList())
}

@Serializable
data class HomePageResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("content") val content: HomePageContentDto? = null
)

@Serializable
data class NotificationDto(
    @SerialName("notificationId") val notificationId: Long? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("isRead") val isRead: String? = null
)

@Serializable
data class NotificationListContentDto(
    @SerialName("notifications") val notifications: List<NotificationDto>? = null
)

@Serializable
data class NotificationListResponseDto(
    @SerialName("content") val content: NotificationListContentDto? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ChatListDto(
    @SerialName("chatId") val chatId: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("unreadCount") val unreadCount: Int? = null
)

@Serializable
data class ActiveSubscriptionDto(
    @SerialName("subscription_id") val subscriptionId: Long? = null,
    @SerialName("plan_end_date") val planEndDate: String? = null,
    @SerialName("payment_status") val paymentStatus: String? = null
)

@Serializable
data class ActiveSubscriptionContentDto(
    @SerialName("activeSubscription") val activeSubscription: ActiveSubscriptionDto? = null
)

@Serializable
data class ActiveSubscriptionResponseDto(
    @SerialName("content") val content: ActiveSubscriptionContentDto? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)
