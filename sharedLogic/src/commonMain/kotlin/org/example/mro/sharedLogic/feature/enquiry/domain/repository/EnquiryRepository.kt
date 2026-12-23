package org.example.mro.sharedLogic.feature.enquiry.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.enquiry.data.model.EnquiryRequestDto

interface EnquiryRepository {
    suspend fun createEnquiry(
        request: EnquiryRequestDto,
        authToken: String?
    ): NetworkResult<String>
}
