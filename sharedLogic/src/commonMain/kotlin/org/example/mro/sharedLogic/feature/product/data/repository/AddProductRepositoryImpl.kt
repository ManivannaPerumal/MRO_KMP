package org.example.mro.sharedLogic.feature.product.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.data.model.AddProductRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.AddServiceRequestDto
import org.example.mro.sharedLogic.feature.product.data.remote.AddProductRemoteDataSource
import org.example.mro.sharedLogic.feature.product.domain.model.DeliveryOption
import org.example.mro.sharedLogic.feature.product.domain.model.ServiceCategory
import org.example.mro.sharedLogic.feature.product.domain.repository.AddProductRepository

class AddProductRepositoryImpl(
    private val remoteDataSource: AddProductRemoteDataSource
) : AddProductRepository {

    override suspend fun getDeliveryMaster(authToken: String?): NetworkResult<List<DeliveryOption>> {
        return try {
            val response = remoteDataSource.getDeliveryMaster(authToken)
            val list = response.content?.deliveryList ?: emptyList()
            val options = list.mapNotNull { dto ->
                dto.deliveryId?.let { id ->
                    DeliveryOption(
                        deliveryId = id,
                        deliveryLabel = dto.deliveryLabel.orEmpty()
                    )
                }
            }
            NetworkResult.Success(options)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch delivery master", throwable = e)
        }
    }

    override suspend fun getServiceMaster(authToken: String?): NetworkResult<List<ServiceCategory>> {
        return try {
            val response = remoteDataSource.getServiceMaster(authToken)
            val list = response.content?.serviceMasterList ?: emptyList()
            val categories = list.map { dto ->
                ServiceCategory(
                    serviceTypeId = dto.serviceTypeId.orEmpty(),
                    serviceName = dto.serviceName.orEmpty(),
                    serviceDescription = dto.serviceDescription.orEmpty()
                )
            }
            NetworkResult.Success(categories)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch service master", throwable = e)
        }
    }

    override suspend fun uploadImage(
        byteArray: ByteArray,
        fileName: String,
        isProduct: Boolean,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.uploadImage(byteArray, fileName, isProduct, authToken)
            val path = response.content?.imagePath.orEmpty()
            if (response.responseCode == 200 && path.isNotBlank()) {
                NetworkResult.Success(path)
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to upload image")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to upload image", throwable = e)
        }
    }

    override suspend fun addProduct(
        request: AddProductRequestDto,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.addProduct(request, authToken)
            if (response.responseCode == 200) {
                NetworkResult.Success(response.responseMsg ?: "Product posted successfully!")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to post product")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "An unexpected error occurred while posting product", throwable = e)
        }
    }

    override suspend fun addService(
        request: AddServiceRequestDto,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.addService(request, authToken)
            if (response.responseCode == 200) {
                NetworkResult.Success(response.responseMsg ?: "Service posted successfully!")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to post service")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "An unexpected error occurred while posting service", throwable = e)
        }
    }
}
