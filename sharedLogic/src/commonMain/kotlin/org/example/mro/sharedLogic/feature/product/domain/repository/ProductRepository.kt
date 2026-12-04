package org.example.mro.sharedLogic.feature.product.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail

interface ProductRepository {
    suspend fun getProductInfo(productId: String, buyerPartyId: String? = null): NetworkResult<ProductDetail>
    suspend fun searchProducts(query: String, categoryId: String? = null): NetworkResult<List<ProductDetail>>
    suspend fun toggleFavourite(productId: String, buyerPartyId: String): NetworkResult<Boolean>
}
