package org.example.mro.sharedLogic.feature.profile.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.profile.data.model.UpdateProfileRequestDto
import org.example.mro.sharedLogic.feature.profile.data.remote.ProfileRemoteDataSource
import org.example.mro.sharedLogic.feature.profile.domain.model.UserProfile
import org.example.mro.sharedLogic.feature.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(
    private val remoteDataSource: ProfileRemoteDataSource
) : ProfileRepository {

    override suspend fun getProfile(partyId: String, authToken: String): NetworkResult<UserProfile> {
        return try {
            val response = remoteDataSource.getProfile(partyId, authToken)
            val profileDto = response.content?.profile
            if (response.responseCode == 200 && profileDto != null) {
                val domainProfile = UserProfile(
                    partyId = profileDto.partyId?.toString() ?: partyId,
                    name = profileDto.name.orEmpty(),
                    userName = profileDto.userName.orEmpty(),
                    mobileNumber = profileDto.mobileNumber.orEmpty(),
                    countryCode = profileDto.countryCode.orEmpty(),
                    emailId = profileDto.emailId.orEmpty(),
                    companyName = profileDto.companyName.orEmpty(),
                    address = profileDto.address.orEmpty(),
                    city = profileDto.city.orEmpty(),
                    pincode = profileDto.pincode.orEmpty(),
                    country = profileDto.country.orEmpty(),
                    referredBy = profileDto.referredBy.orEmpty(),
                    subscriptionStatus = profileDto.subscriptionStatus.orEmpty(),
                    followersCount = response.content.followers ?: 0,
                    followingCount = response.content.following ?: 0
                )
                NetworkResult.Success(domainProfile)
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to fetch user profile")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "An unexpected error occurred while fetching profile", throwable = e)
        }
    }

    override suspend fun updateProfile(
        userProfile: UserProfile,
        authToken: String
    ): NetworkResult<String> {
        return try {
            val partyIdLong = userProfile.partyId.toLongOrNull() ?: 0L
            val requestDto = UpdateProfileRequestDto(
                partyId = partyIdLong,
                name = userProfile.name,
                mobileNumber = userProfile.mobileNumber,
                countryCode = userProfile.countryCode.replace("+", ""),
                emailId = userProfile.emailId,
                address = userProfile.address,
                city = userProfile.city,
                pincode = userProfile.pincode,
                country = userProfile.country,
                referredBy = userProfile.referredBy
            )
            val response = remoteDataSource.updateProfile(requestDto, authToken)
            if (response.responseCode == 200 || response.responseCode == 404) {
                NetworkResult.Success(response.responseMsg ?: "Profile updated successfully")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to update profile")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "An unexpected error occurred while updating profile", throwable = e)
        }
    }
}
