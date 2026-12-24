package org.example.mro.sharedLogic.feature.product.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.domain.model.SellerServiceItem
import org.example.mro.sharedLogic.feature.product.domain.repository.SellerServiceRepository

class GetMyServicesUseCase(
    private val repository: SellerServiceRepository
) {
    suspend operator fun invoke(
        partyId: String,
        search: String = "",
        authToken: String?
    ): NetworkResult<List<SellerServiceItem>> {
        return repository.getMyServices(partyId, search, authToken)
    }
}

class DeleteServiceUseCase(
    private val repository: SellerServiceRepository
) {
    suspend operator fun invoke(
        serviceId: String,
        authToken: String?
    ): NetworkResult<String> {
        return repository.deleteService(serviceId, authToken)
    }
}
