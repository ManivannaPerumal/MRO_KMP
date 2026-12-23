package org.example.mro.sharedLogic.feature.home.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val imageUrl: String
)

@Serializable
data class Banner(
    val id: String,
    val imageUrl: String,
    val targetUrl: String? = null
)

@Serializable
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

@Serializable
data class ServiceSummary(
    val id: String,
    val name: String,
    val price: String,
    val currency: String,
    val imageUrl: String,
    val sellerName: String = "",
    val available: String = "Y"
)

@Serializable
data class CategorySection(
    val categoryId: String = "",
    val categoryName: String,
    val products: List<ProductSummary> = emptyList()
)

@Serializable
data class HomePageData(
    val banners: List<Banner> = emptyList(),
    val categories: List<Category> = emptyList(),
    val featuredProducts: List<ProductSummary> = emptyList(),
    val newProducts: List<ProductSummary> = emptyList(),
    val services: List<ServiceSummary> = emptyList(),
    val categorySections: List<CategorySection> = emptyList(),
    val appLink: String = ""
)
