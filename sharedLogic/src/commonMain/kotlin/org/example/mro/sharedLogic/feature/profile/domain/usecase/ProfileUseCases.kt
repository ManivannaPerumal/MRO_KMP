package org.example.mro.sharedLogic.feature.profile.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.profile.domain.model.UserProfile
import org.example.mro.sharedLogic.feature.profile.domain.repository.ProfileRepository

class GetProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(partyId: String, authToken: String): NetworkResult<UserProfile> {
        return repository.getProfile(partyId, authToken)
    }
}

class UpdateProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(userProfile: UserProfile, authToken: String): NetworkResult<String> {
        return repository.updateProfile(userProfile, authToken)
    }
}

class GetBiometricStatusUseCase(
    private val authLocalDataSource: AuthLocalDataSource
) {
    operator fun invoke(): Boolean {
        return authLocalDataSource.isBiometricEnabled
    }
}

class ToggleBiometricUseCase(
    private val authLocalDataSource: AuthLocalDataSource
) {
    operator fun invoke(enabled: Boolean) {
        authLocalDataSource.isBiometricEnabled = enabled
    }
}
