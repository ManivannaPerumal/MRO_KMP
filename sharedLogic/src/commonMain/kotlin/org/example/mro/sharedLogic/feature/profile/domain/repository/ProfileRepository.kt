package org.example.mro.sharedLogic.feature.profile.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.profile.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(partyId: String, authToken: String): NetworkResult<UserProfile>
    suspend fun updateProfile(
        userProfile: UserProfile,
        authToken: String
    ): NetworkResult<String>
}
