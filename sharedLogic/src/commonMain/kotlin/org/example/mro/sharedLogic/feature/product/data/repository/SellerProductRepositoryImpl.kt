package org.example.mro.sharedLogic.feature.product.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.remote.SellerProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.domain.model.SellerProductItem
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerProductRepository

class SellerProductRepositoryImpl(
    private val remoteDataSource: SellerProductRemoteDataSource
) : SellerProductRepository {

    override suspend fun getSellerProducts(
        partyId: String,
        search: String,
        authToken: String?
    ): NetworkResult<List<SellerProductItem>> {
        return try {
            val response = remoteDataSource.getSellerProducts(partyId, search, authToken)
            val dtos = response.content?.sellerProducts?.content ?: emptyList()
            val products = dtos.map { dto ->
                val rawImage = dto.productImage.orEmpty()
                val fullImage = if (rawImage.isBlank()) "" else if (rawImage.startsWith("http")) rawImage else "${ApiConstants.BASE_URL}${if (rawImage.startsWith("/")) "" else "/"}$rawImage"
                SellerProductItem(
                    productId = dto.productId?.toString().orEmpty(),
                    productName = dto.productName.orEmpty(),
                    price = dto.price ?: 0.0,
                    currency = dto.currency?.uppercase() ?: "SGD",
                    productImage = fullImage,
                    productSubImage = dto.productSubImage.orEmpty(),
                    productDescription = dto.productDescription.orEmpty(),
                    parentCategoryId = dto.parentCategoryId?.toString().orEmpty(),
                    subCategoryId = dto.subCategoryId?.toString().orEmpty(),
                    categoryName = dto.categoryName.orEmpty(),
                    productType = dto.productType ?: "New",
                    serialModelNumber = dto.serialModelNumber.orEmpty(),
                    industrialType = dto.industrialType.orEmpty(),
                    minQty = dto.minQty ?: "1",
                    deliveryLabel = dto.deliveryLabel.orEmpty(),
                    isSoldOut = dto.soldOut.equals("Y", ignoreCase = true),
                    favouriteCount = dto.favouriteCount ?: 0,
                    sellerPartyId = dto.sellerPartyId?.toString().orEmpty(),
                    sellerName = dto.sellerName.orEmpty(),
                    sellerContactNumber = dto.sellerContactNumber.orEmpty()
                )
            }
            NetworkResult.Success(products)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch seller products", throwable = e)
        }
    }

    override suspend fun deleteProduct(
        productId: String,
        sellerPartyId: String,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.deleteProduct(productId, sellerPartyId, authToken)
            if (response.responseCode == 200) {
                NetworkResult.Success(response.responseMsg ?: "Product deleted successfully!")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to delete product")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to delete product", throwable = e)
        }
    }

    override suspend fun updateSoldOut(
        productId: String,
        partyId: String,
        soldOut: Boolean,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val soldOutStr = if (soldOut) "Y" else "N"
            val response = remoteDataSource.updateSoldOut(productId, partyId, soldOutStr, authToken)
            if (response.responseCode == 200) {
                val msg = if (soldOut) "Product marked as Sold Out!" else "Product reposted successfully!"
                NetworkResult.Success(response.responseMsg ?: msg)
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to update product status")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to update product status", throwable = e)
        }
    }
}
