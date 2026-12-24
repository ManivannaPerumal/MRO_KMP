package org.example.mro.sharedLogic.feature.product.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository

class GetProductInfoUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(
        productId: String,
        buyerPartyId: String? = null,
        authToken: String? = null
    ): NetworkResult<ProductDetail> {
        if (productId.isBlank()) {
            return NetworkResult.Error(message = "Product ID is missing")
        }
        return repository.getProductInfo(productId, buyerPartyId, authToken)
    }
}

class SearchProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(
        query: String,
        categoryId: String? = null,
        authToken: String? = null
    ): NetworkResult<List<ProductDetail>> {
        return repository.searchProducts(query, categoryId, authToken)
    }
}

class ToggleFavouriteUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(
        productId: String,
        buyerPartyId: String,
        isFav: Boolean = true,
        authToken: String? = null
    ): NetworkResult<Boolean> {
        return repository.toggleFavourite(productId, buyerPartyId, isFav, authToken)
    }
}
