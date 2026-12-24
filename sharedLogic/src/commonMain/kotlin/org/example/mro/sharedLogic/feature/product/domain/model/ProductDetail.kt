package org.example.mro.sharedLogic.feature.product.domain.model

data class ProductDetail(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val currency: String,
    val images: List<String>,
    val sellerPartyId: String,
    val sellerName: String,
    val sellerMobile: String,
    val categoryName: String,
    val parentCategoryId: String = "",
    val productType: String = "New",
    val serialModelNumber: String = "",
    val industrialType: String = "",
    val minQty: String = "1",
    val deliveryLabel: String = "",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val country: String = "",
    val isFavourite: Boolean = false,
    val isFollowing: Boolean = false,
    val isSoldOut: Boolean = false
)
