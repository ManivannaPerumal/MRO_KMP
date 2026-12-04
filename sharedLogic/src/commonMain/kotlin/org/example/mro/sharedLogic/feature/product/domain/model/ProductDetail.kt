package org.example.mro.sharedLogic.feature.product.domain.model

data class ProductDetail(
    val id: String,
    val name: String,
    val description: String,
    val price: String,
    val currency: String,
    val images: List<String>,
    val sellerPartyId: String,
    val sellerName: String,
    val sellerMobile: String,
    val categoryName: String,
    val isFavourite: Boolean = false,
    val isSoldOut: Boolean = false
)
