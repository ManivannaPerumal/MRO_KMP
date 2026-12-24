package org.example.mro.sharedLogic.feature.home.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.home.data.local.HomeLocalDataSource
import org.example.mro.sharedLogic.feature.home.data.remote.HomeRemoteDataSource
import org.example.mro.sharedLogic.feature.home.domain.model.*
import org.example.mro.sharedLogic.feature.home.domain.repository.HomeRepository

class HomeRepositoryImpl(
    private val remoteDataSource: HomeRemoteDataSource,
    private val localDataSource: HomeLocalDataSource
) : HomeRepository {

    private fun formatImageUrl(path: String?): String {
        if (path.isNullOrBlank()) return ""
        var cleanPath = path.trim()
        if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://")) return cleanPath
        if (cleanPath.startsWith("//")) {
            cleanPath = cleanPath.removePrefix("//")
            if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://")) return cleanPath
            return "${ApiConstants.BASE_URL}/$cleanPath"
        }
        return if (cleanPath.startsWith("/")) "${ApiConstants.BASE_URL}$cleanPath" else "${ApiConstants.BASE_URL}/$cleanPath"
    }

    override fun getHomePageData(
        partyId: String?,
        currencyCode: String?,
        authToken: String?
    ): Flow<NetworkResult<HomePageData>> = flow {
        val cachedData = localDataSource.getCachedHomePageData()
        if (cachedData != null) {
            emit(NetworkResult.Success(cachedData))
        } else {
            emit(NetworkResult.Loading)
        }

        try {
            val response = remoteDataSource.getHomePageData(
                buyerPartyId = partyId,
                currencyCode = currencyCode,
                authToken = authToken
            )
            val content = response.content

            val banners = content?.banners?.map {
                Banner(
                    id = it.id?.toString() ?: "",
                    imageUrl = formatImageUrl(it.image),
                    targetUrl = it.link
                )
            } ?: emptyList()

            val categories = content?.topCategoryList?.map {
                Category(
                    id = it.categoryId?.toString() ?: "",
                    name = it.categoryName ?: "",
                    imageUrl = formatImageUrl(it.image)
                )
            } ?: emptyList()

            val newProducts = content?.newProductsList?.content
                ?.filter { it.soldOut != "Y" }
                ?.map {
                    ProductSummary(
                        id = it.productId?.toString() ?: "",
                        name = it.productName ?: "",
                        price = it.price ?: "0",
                        currency = it.currency ?: "INR",
                        imageUrl = formatImageUrl(it.imageUrl),
                        sellerName = it.sellerName ?: "",
                        soldOut = it.soldOut ?: "N",
                        favourite = it.favourite ?: 0
                    )
                } ?: emptyList()

            val categorySections = content?.homeScreenCategoryProductList?.map { sectionDto ->
                CategorySection(
                    categoryName = sectionDto.categoryName ?: "",
                    products = sectionDto.list
                        ?.filter { it.soldOut != "Y" }
                        ?.map {
                            ProductSummary(
                                id = it.productId?.toString() ?: "",
                                name = it.productName ?: "",
                                price = it.price ?: "0",
                                currency = it.currency ?: "INR",
                                imageUrl = formatImageUrl(it.imageUrl),
                                sellerName = it.sellerName ?: "",
                                soldOut = it.soldOut ?: "N",
                                favourite = it.favourite ?: 0
                            )
                        } ?: emptyList()
                )
            }?.filter { it.products.isNotEmpty() } ?: emptyList()

            val services = content?.newServicesList?.content
                ?.filter { it.serviceAvailable != "N" }
                ?.map {
                    ServiceSummary(
                        id = it.serviceId?.toString() ?: "",
                        name = it.name ?: "",
                        price = it.price ?: "0",
                        currency = it.currency ?: "INR",
                        imageUrl = formatImageUrl(it.image),
                        sellerName = it.sellerName ?: "",
                        available = it.serviceAvailable ?: "Y"
                    )
                } ?: emptyList()

            val freshData = HomePageData(
                banners = banners,
                categories = categories,
                featuredProducts = newProducts,
                newProducts = newProducts,
                services = services,
                categorySections = categorySections,
                appLink = content?.appLink ?: ""
            )

            localDataSource.saveHomePageData(freshData)
            emit(NetworkResult.Success(freshData))
        } catch (e: Exception) {
            emit(NetworkResult.Error(message = e.message ?: "Network offline", throwable = e))
        }
    }

    override suspend fun getCategoryMaster(): NetworkResult<List<Category>> {
        return try {
            val response = remoteDataSource.getCategoryMaster()
            val dtos = response.content?.categoryMasterList ?: emptyList()
            val categories = dtos.map {
                Category(
                    id = it.categoryId?.toString() ?: "",
                    name = it.categoryName ?: "",
                    imageUrl = formatImageUrl(it.image)
                )
            }
            NetworkResult.Success(categories)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to load categories", throwable = e)
        }
    }

    override suspend fun getUnreadNotificationsCount(partyId: String, authToken: String?): Int {
        return try {
            val response = remoteDataSource.getUnreadNotifications(partyId, authToken)
            response.content?.notifications?.size ?: 0
        } catch (e: Exception) {
            0
        }
    }

    override suspend fun getUnreadChatsCount(authToken: String?): Int {
        return try {
            val list = remoteDataSource.getChatList(authToken)
            list.sumOf { it.unreadCount ?: 0 }
        } catch (e: Exception) {
            0
        }
    }

    override suspend fun getActiveSubscriptionDetail(partyId: String, authToken: String?): String? {
        return try {
            val response = remoteDataSource.getActiveSubscription(partyId, authToken)
            response.content?.activeSubscription?.subscriptionId?.toString()
        } catch (e: Exception) {
            null
        }
    }
}
