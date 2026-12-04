package org.example.mro.sharedLogic.feature.product.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.data.model.ProductDetailDto
import org.example.mro.sharedLogic.feature.product.data.remote.ProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val remoteDataSource: ProductRemoteDataSource
) : ProductRepository {

    override suspend fun getProductInfo(productId: String, buyerPartyId: String?): NetworkResult<ProductDetail> {
        return try {
            val response = remoteDataSource.getProductInfo(productId, buyerPartyId)
            val dto = response.data ?: return NetworkResult.Error(message = response.message ?: "Product not found")
            NetworkResult.Success(mapDtoToDetail(dto))
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch product details", throwable = e)
        }
    }

    override suspend fun searchProducts(query: String, categoryId: String?): NetworkResult<List<ProductDetail>> {
        return try {
            val response = remoteDataSource.searchProducts(query, categoryId)
            val dtos = response.products ?: emptyList()
            NetworkResult.Success(dtos.map { mapDtoToDetail(it) })
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Search failed", throwable = e)
        }
    }

    override suspend fun toggleFavourite(productId: String, buyerPartyId: String): NetworkResult<Boolean> {
        return try {
            val success = remoteDataSource.toggleFavourite(productId, buyerPartyId)
            NetworkResult.Success(success)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to update favourite status", throwable = e)
        }
    }

    private fun mapDtoToDetail(dto: ProductDetailDto): ProductDetail {
        return ProductDetail(
            id = dto.productId ?: "",
            name = dto.productName ?: "",
            description = dto.description ?: "",
            price = dto.price ?: "0",
            currency = dto.currency ?: "INR",
            images = dto.images ?: emptyList(),
            sellerPartyId = dto.sellerPartyId ?: "",
            sellerName = dto.sellerName ?: "",
            sellerMobile = dto.sellerMobile ?: "",
            categoryName = dto.categoryName ?: "",
            isFavourite = dto.isFavourite == true,
            isSoldOut = dto.isSoldOut == true
        )
    }
}
