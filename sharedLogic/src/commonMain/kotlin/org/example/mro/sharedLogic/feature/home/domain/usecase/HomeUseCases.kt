package org.example.mro.sharedLogic.feature.home.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData
import org.example.mro.sharedLogic.feature.home.domain.repository.HomeRepository

class GetHomePageDataUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(partyId: String? = null): NetworkResult<HomePageData> {
        return repository.getHomePageData(partyId)
    }
}

class GetCategoryMasterUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(): NetworkResult<List<Category>> {
        return repository.getCategoryMaster()
    }
}
