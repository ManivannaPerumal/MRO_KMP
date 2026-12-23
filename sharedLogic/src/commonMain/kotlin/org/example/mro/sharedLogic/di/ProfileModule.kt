package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.profile.data.remote.ProfileRemoteDataSource
import org.example.mro.sharedLogic.feature.profile.data.repository.ProfileRepositoryImpl
import org.example.mro.sharedLogic.feature.profile.domain.repository.ProfileRepository
import org.example.mro.sharedLogic.feature.profile.domain.usecase.GetBiometricStatusUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.GetProfileUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.ToggleBiometricUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.UpdateProfileUseCase
import org.example.mro.sharedLogic.feature.profile.presentation.ProfileViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val profileModule = module {
    singleOf(::ProfileRemoteDataSource)
    singleOf(::ProfileRepositoryImpl) bind ProfileRepository::class

    factoryOf(::GetProfileUseCase)
    factoryOf(::UpdateProfileUseCase)
    factoryOf(::GetBiometricStatusUseCase)
    factoryOf(::ToggleBiometricUseCase)

    factoryOf(::ProfileViewModel)
}
