package org.example.mro.sharedLogic.feature.home.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.home.data.remote.HomeRemoteDataSource
import org.example.mro.sharedLogic.feature.home.domain.model.Banner
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData
import org.example.mro.sharedLogic.feature.home.domain.model.ProductSummary
import org.example.mro.sharedLogic.feature.home.domain.repository.HomeRepository

class HomeRepositoryImpl(
    private val remoteDataSource: HomeRemoteDataSource
) : HomeRepository {

    override suspend fun getHomePageData(partyId: String?): NetworkResult<HomePageData> {
        return try {
            val response = remoteDataSource.getHomePageData(partyId)
            val data = HomePageData(
                banners = response.banners?.map {
                    Banner(
                        id = it.bannerId ?: "",
                        imageUrl = it.bannerImage ?: "",
                        targetUrl = it.bannerLink
                    )
                } ?: emptyList(),
                categories = response.categories?.map {
                    Category(
                        id = it.categoryId ?: "",
                        name = it.categoryName ?: "",
                        imageUrl = it.categoryImage ?: ""
                    )
                } ?: emptyList(),
                featuredProducts = response.featuredProducts?.map {
                    ProductSummary(
                        id = it.productId ?: "",
                        name = it.productName ?: "",
                        price = it.price ?: "0",
                        currency = it.currency ?: "INR",
                        imageUrl = it.image ?: "",
                        sellerName = it.sellerName ?: "",
                        location = it.location ?: ""
                    )
                } ?: emptyList(),
                newProducts = response.newProducts?.map {
                    ProductSummary(
                        id = it.productId ?: "",
                        name = it.productName ?: "",
                        price = it.price ?: "0",
                        currency = it.currency ?: "INR",
                        imageUrl = it.image ?: "",
                        sellerName = it.sellerName ?: "",
                        location = it.location ?: ""
                    )
                } ?: emptyList()
            )
            NetworkResult.Success(data)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to load home page data", throwable = e)
        }
    }

    override suspend fun getCategoryMaster(): NetworkResult<List<Category>> {
        return try {
            val dtos = remoteDataSource.getCategoryMaster()
            val categories = dtos.map {
                Category(
                    id = it.categoryId ?: "",
                    name = it.categoryName ?: "",
                    imageUrl = it.categoryImage ?: ""
                )
            }
            NetworkResult.Success(categories)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to load categories", throwable = e)
        }
    }
}
