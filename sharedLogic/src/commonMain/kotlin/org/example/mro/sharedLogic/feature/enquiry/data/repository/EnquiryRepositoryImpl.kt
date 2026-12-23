package org.example.mro.sharedLogic.feature.enquiry.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.enquiry.data.model.EnquiryRequestDto
import org.example.mro.sharedLogic.feature.enquiry.data.remote.EnquiryRemoteDataSource
import org.example.mro.sharedLogic.feature.enquiry.domain.repository.EnquiryRepository

class EnquiryRepositoryImpl(
    private val remoteDataSource: EnquiryRemoteDataSource
) : EnquiryRepository {

    override suspend fun createEnquiry(
        request: EnquiryRequestDto,
        authToken: String?
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.createEnquiry(request, authToken)
            if (response.responseCode == 200) {
                NetworkResult.Success(response.responseMsg ?: "Enquiry submitted successfully")
            } else {
                NetworkResult.Error(code = response.responseCode, message = response.responseMsg ?: "Failed to submit enquiry")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "An unexpected error occurred while submitting enquiry", throwable = e)
        }
    }
}
