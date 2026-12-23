package org.example.mro.sharedLogic.feature.home.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData
import org.example.mro.sharedLogic.feature.home.domain.repository.HomeRepository

class GetHomePageDataUseCase(private val repository: HomeRepository) {
    operator fun invoke(
        partyId: String? = null,
        currencyCode: String? = null,
        authToken: String? = null
    ): Flow<NetworkResult<HomePageData>> {
        return repository.getHomePageData(partyId, currencyCode, authToken)
    }
}

class GetCategoryMasterUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(): NetworkResult<List<Category>> {
        return repository.getCategoryMaster()
    }
}

class GetUnreadNotificationsCountUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(partyId: String, authToken: String? = null): Int {
        return repository.getUnreadNotificationsCount(partyId, authToken)
    }
}

class GetUnreadChatsCountUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(authToken: String? = null): Int {
        return repository.getUnreadChatsCount(authToken)
    }
}

class GetActiveSubscriptionUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(partyId: String, authToken: String? = null): String? {
        return repository.getActiveSubscriptionDetail(partyId, authToken)
    }
}
