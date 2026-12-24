package org.example.mro.sharedLogic.feature.product.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.SellerServiceItem

interface SellerServiceRepository {
    suspend fun getMyServices(partyId: String, search: String, authToken: String?): NetworkResult<List<SellerServiceItem>>
    suspend fun deleteService(serviceId: String, authToken: String?): NetworkResult<String>
}
