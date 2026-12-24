package org.example.mro.sharedLogic.feature.product.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.remote.SellerServiceRemoteDataSource
import org.example.mro.sharedLogic.feature.product.domain.model.SellerServiceItem
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerServiceRepository

class SellerServiceRepositoryImpl(
    private val remoteDataSource: SellerServiceRemoteDataSource
) : SellerServiceRepository {

    override suspend fun getMyServices(
        partyId: String,
        search: String,
        authToken: String?
    ): NetworkResult<List<SellerServiceItem>> {
        return try {
            val response = remoteDataSource.getMyServices(partyId, search, authToken)
            val dtos = response.content?.serviceInfo ?: emptyList()
            val services = dtos.map { dto ->
                val rawImg = dto.serviceImageUrl.orEmpty()
                val fullImg = if (rawImg.isBlank()) "" else if (rawImg.startsWith("http")) rawImg else "${ApiConstants.BASE_URL}${if (rawImg.startsWith("/")) "" else "/"}$rawImg"
                SellerServiceItem(
                    serviceId = dto.serviceId?.toString().orEmpty(),
                    serviceTitle = dto.serviceTitle.orEmpty(),
                    companyName = dto.companyName.orEmpty(),
                    contactName = dto.contactName.orEmpty(),
                    contactNumber = dto.contactNumber.orEmpty(),
                    emailId = dto.emailId.orEmpty(),
                    price = dto.price?.toString().orEmpty(),
                    currency = dto.currency?.uppercase() ?: "SGD",
                    serviceImageUrl = fullImg,
                    serviceDescription = dto.serviceDescription.orEmpty(),
                    serviceTypeId = dto.serviceTypeId.orEmpty(),
                    serviceTypeName = dto.serviceTypeName.orEmpty(),
                    address = dto.address.orEmpty(),
                    city = dto.city.orEmpty(),
                    pincode = dto.pincode.orEmpty(),
                    country = dto.country.orEmpty(),
                    isAvailable = dto.serviceAvailable.equals("Y", ignoreCase = true)
                )
            }
            NetworkResult.Success(services)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to fetch services", throwable = e)
        }
    }

    override suspend fun deleteService(
        serviceId: String,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.deleteService(serviceId, authToken)
            if (response.responseCode == 200) {
                NetworkResult.Success(response.responseMsg ?: "Service deleted successfully!")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to delete service")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to delete service", throwable = e)
        }
    }
}
