package org.example.mro.sharedLogic.feature.product.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail

interface ProductRepository {
    suspend fun getProductInfo(productId: String, buyerPartyId: String? = null, authToken: String? = null): NetworkResult<ProductDetail>
    suspend fun searchProducts(query: String, categoryId: String? = null, authToken: String? = null): NetworkResult<List<ProductDetail>>
    suspend fun toggleFavourite(productId: String, buyerPartyId: String, isFav: Boolean = true, authToken: String? = null): NetworkResult<Boolean>
}
