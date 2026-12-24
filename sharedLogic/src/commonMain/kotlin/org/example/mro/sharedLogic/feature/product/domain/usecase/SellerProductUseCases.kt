package org.example.mro.sharedLogic.feature.product.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.SellerProductItem
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerProductRepository

class GetSellerProductsUseCase(
    private val repository: SellerProductRepository
) {
    suspend operator fun invoke(
        partyId: String,
        search: String = "",
        authToken: String?
    ): NetworkResult<List<SellerProductItem>> {
        return repository.getSellerProducts(partyId, search, authToken)
    }
}

class DeleteSellerProductUseCase(
    private val repository: SellerProductRepository
) {
    suspend operator fun invoke(
        productId: String,
        sellerPartyId: String,
        authToken: String?
    ): NetworkResult<String> {
        return repository.deleteProduct(productId, sellerPartyId, authToken)
    }
}

class UpdateSoldOutUseCase(
    private val repository: SellerProductRepository
) {
    suspend operator fun invoke(
        productId: String,
        partyId: String,
        soldOut: Boolean,
        authToken: String?
    ): NetworkResult<String> {
        return repository.updateSoldOut(productId, partyId, soldOut, authToken)
    }
}
