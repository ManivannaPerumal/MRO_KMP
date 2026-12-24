package org.example.mro.sharedLogic.feature.product.domain.model

data class SellerProductItem(
    val productId: String,
    val productName: String,
    val price: Double,
    val currency: String,
    val productImage: String,
    val productSubImage: String = "",
    val productDescription: String = "",
    val parentCategoryId: String = "",
    val subCategoryId: String = "",
    val categoryName: String = "",
    val productType: String = "New",
    val serialModelNumber: String = "",
    val industrialType: String = "",
    val minQty: String = "1",
    val deliveryLabel: String = "",
    val isSoldOut: Boolean = false,
    val favouriteCount: Int = 0,
    val sellerPartyId: String = "",
    val sellerName: String = "",
    val sellerContactNumber: String = ""
)
