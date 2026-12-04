package org.example.mro.sharedLogic.feature.home.domain.model

data class Category(
    val id: String,
    val name: String,
    val imageUrl: String
)

data class Banner(
    val id: String,
    val imageUrl: String,
    val targetUrl: String? = null
)

data class ProductSummary(
    val id: String,
    val name: String,
    val price: String,
    val currency: String,
    val imageUrl: String,
    val sellerName: String,
    val location: String
)

data class HomePageData(
    val banners: List<Banner> = emptyList(),
    val categories: List<Category> = emptyList(),
    val featuredProducts: List<ProductSummary> = emptyList(),
    val newProducts: List<ProductSummary> = emptyList()
)
