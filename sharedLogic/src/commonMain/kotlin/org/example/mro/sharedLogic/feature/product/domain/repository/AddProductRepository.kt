package org.example.mro.sharedLogic.feature.product.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.data.model.AddProductRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.AddServiceRequestDto
import org.example.mro.sharedLogic.feature.product.domain.model.DeliveryOption
import org.example.mro.sharedLogic.feature.product.domain.model.ServiceCategory

interface AddProductRepository {
    suspend fun getDeliveryMaster(authToken: String?): NetworkResult<List<DeliveryOption>>
    suspend fun getServiceMaster(authToken: String?): NetworkResult<List<ServiceCategory>>
    suspend fun uploadImage(
        byteArray: ByteArray,
        fileName: String,
        isProduct: Boolean,
        authToken: String?
    ): NetworkResult<String>
    suspend fun addProduct(request: AddProductRequestDto, authToken: String?): NetworkResult<String>
    suspend fun addService(request: AddServiceRequestDto, authToken: String?): NetworkResult<String>
}
