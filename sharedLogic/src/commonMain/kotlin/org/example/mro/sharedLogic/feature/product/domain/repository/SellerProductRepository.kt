package org.example.mro.sharedLogic.feature.product.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.SellerProductItem

interface SellerProductRepository {
    suspend fun getSellerProducts(partyId: String, search: String, authToken: String?): NetworkResult<List<SellerProductItem>>
    suspend fun deleteProduct(productId: String, sellerPartyId: String, authToken: String?): NetworkResult<String>
    suspend fun updateSoldOut(productId: String, partyId: String, soldOut: Boolean, authToken: String?): NetworkResult<String>
}
