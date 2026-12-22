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
    val location: String = "",
    val soldOut: String = "N",
    val favourite: Int = 0
)

data class ServiceSummary(
    val id: String,
    val name: String,
    val price: String,
    val currency: String,
    val imageUrl: String,
    val sellerName: String = "",
    val available: String = "Y"
)

data class CategorySection(
    val categoryId: String = "",
    val categoryName: String,
    val products: List<ProductSummary> = emptyList()
)

data class HomePageData(
    val banners: List<Banner> = emptyList(),
    val categories: List<Category> = emptyList(),
    val featuredProducts: List<ProductSummary> = emptyList(),
    val newProducts: List<ProductSummary> = emptyList(),
    val services: List<ServiceSummary> = emptyList(),
    val categorySections: List<CategorySection> = emptyList(),
    val appLink: String = ""
)
