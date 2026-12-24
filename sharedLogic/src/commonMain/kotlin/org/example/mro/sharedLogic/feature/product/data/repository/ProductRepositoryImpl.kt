package org.example.mro.sharedLogic.feature.product.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.ProductDetailDto
import org.example.mro.sharedLogic.feature.product.data.remote.ProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val remoteDataSource: ProductRemoteDataSource
) : ProductRepository {

    override suspend fun getProductInfo(
        productId: String,
        buyerPartyId: String?,
        authToken: String?
    ): NetworkResult<ProductDetail> {
        return try {
            val response = remoteDataSource.getProductInfo(productId, buyerPartyId, authToken)
            val dto = response.content ?: return NetworkResult.Error(message = response.responseMsg ?: "Product not found")
            NetworkResult.Success(mapDtoToDetail(dto))
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch product details", throwable = e)
        }
    }

    override suspend fun searchProducts(
        query: String,
        categoryId: String?,
        authToken: String?
    ): NetworkResult<List<ProductDetail>> {
        return try {
            val response = remoteDataSource.searchProducts(query, categoryId, authToken)
            val dtos = response.content?.productsList?.content ?: emptyList()
            NetworkResult.Success(dtos.map { mapDtoToDetail(it) })
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Search failed", throwable = e)
        }
    }

    override suspend fun toggleFavourite(
        productId: String,
        buyerPartyId: String,
        isFav: Boolean,
        authToken: String?
    ): NetworkResult<Boolean> {
        return try {
            val success = remoteDataSource.toggleFavourite(productId, buyerPartyId, isFav, authToken)
            NetworkResult.Success(success)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to update favourite status", throwable = e)
        }
    }

    private fun mapDtoToDetail(dto: ProductDetailDto): ProductDetail {
        val imageList = mutableListOf<String>()

        val mainImg = dto.productImage.orEmpty()
        if (mainImg.isNotBlank()) {
            val fullMain = if (mainImg.startsWith("http")) mainImg else "${ApiConstants.BASE_URL}${if (mainImg.startsWith("/")) "" else "/"}$mainImg"
            imageList.add(fullMain)
        }

        val subImgs = dto.productSubImage.orEmpty()
        if (subImgs.isNotBlank()) {
            subImgs.split(",").forEach { sub ->
                val trimmed = sub.trim()
                if (trimmed.length > 3) {
                    val fullSub = if (trimmed.startsWith("http")) trimmed else "${ApiConstants.BASE_URL}${if (trimmed.startsWith("/")) "" else "/"}$trimmed"
                    imageList.add(fullSub)
                }
            }
        }

        return ProductDetail(
            id = dto.productId?.toString().orEmpty(),
            name = dto.productName.orEmpty(),
            description = dto.productDescription.orEmpty(),
            price = dto.price ?: 0.0,
            currency = dto.currency?.uppercase() ?: "SGD",
            images = imageList,
            sellerPartyId = dto.sellerPartyId?.toString().orEmpty(),
            sellerName = dto.sellerName.orEmpty(),
            sellerMobile = dto.sellerContactNumber.orEmpty(),
            categoryName = dto.categoryName.orEmpty(),
            parentCategoryId = dto.parentCategoryId?.toString().orEmpty(),
            productType = dto.productType ?: "New",
            serialModelNumber = dto.serialModelNumber.orEmpty(),
            industrialType = dto.industrialType.orEmpty(),
            minQty = dto.minQty ?: "1",
            deliveryLabel = dto.deliveryLabel.orEmpty(),
            address = dto.address.orEmpty(),
            city = dto.city.orEmpty(),
            pincode = dto.pincode.orEmpty(),
            country = dto.country.orEmpty(),
            isFavourite = dto.favourite == 1,
            isFollowing = dto.following == 1,
            isSoldOut = dto.soldOut.equals("Y", ignoreCase = true)
        )
    }
}
