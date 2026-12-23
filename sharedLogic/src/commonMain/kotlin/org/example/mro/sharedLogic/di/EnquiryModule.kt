package org.example.mro.sharedLogic.di

import org.example.mro.sharedLogic.feature.enquiry.data.remote.EnquiryRemoteDataSource
import org.example.mro.sharedLogic.feature.enquiry.data.repository.EnquiryRepositoryImpl
import org.example.mro.sharedLogic.feature.enquiry.domain.repository.EnquiryRepository
import org.example.mro.sharedLogic.feature.enquiry.domain.usecase.CreateEnquiryUseCase
import org.example.mro.sharedLogic.feature.enquiry.presentation.EnquiryViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val enquiryModule = module {
    singleOf(::EnquiryRemoteDataSource)
    singleOf(::EnquiryRepositoryImpl) bind EnquiryRepository::class

    factoryOf(::CreateEnquiryUseCase)

    factoryOf(::EnquiryViewModel)
}
