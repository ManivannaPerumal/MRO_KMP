package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.auth.data.remote.AuthRemoteDataSource
import org.example.mro.sharedLogic.feature.auth.data.repository.AuthRepositoryImpl
import org.example.mro.sharedLogic.feature.auth.domain.repository.AuthRepository
import org.example.mro.sharedLogic.feature.auth.domain.usecase.*
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    singleOf(::AuthRemoteDataSource)
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class

    factoryOf(::SendOtpUseCase)
    factoryOf(::VerifyOtpUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUserUseCase)
    factoryOf(::CheckUserExistUseCase)
    factoryOf(::GetCountryCodesUseCase)
    factoryOf(::ChangePasswordUseCase)
    factoryOf(::LogoutUseCase)

    factoryOf(::AuthViewModel)
}
