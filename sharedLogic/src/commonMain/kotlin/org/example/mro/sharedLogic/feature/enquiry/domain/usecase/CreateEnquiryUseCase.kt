package org.example.mro.sharedLogic.feature.enquiry.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.enquiry.data.model.EnquiryRequestDto
import org.example.mro.sharedLogic.feature.enquiry.domain.repository.EnquiryRepository

class CreateEnquiryUseCase(
    private val repository: EnquiryRepository
) {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

    suspend operator fun invoke(
        partyId: String,
        name: String,
        phoneNumber: String,
        email: String,
        userType: String,
        comments: String,
        authToken: String?
    ): NetworkResult<String> {
        val trimmedName = name.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim()
        val trimmedComments = comments.trim()

        if (trimmedName.length < 2) {
            return NetworkResult.Error(message = "Please enter name (at least 2 characters)")
        }
        if (trimmedPhone.length < 2) {
            return NetworkResult.Error(message = "Please enter a valid phone number")
        }
        if (trimmedEmail.isEmpty()) {
            return NetworkResult.Error(message = "Please enter email address")
        }
        if (!emailRegex.matches(trimmedEmail)) {
            return NetworkResult.Error(message = "Please enter a valid email address")
        }
        if (userType.isBlank()) {
            return NetworkResult.Error(message = "Please select user type")
        }
        if (trimmedComments.length < 2) {
            return NetworkResult.Error(message = "Please enter comments")
        }

        val request = EnquiryRequestDto(
            partyId = partyId,
            name = trimmedName,
            email = trimmedEmail,
            phoneNumber = trimmedPhone,
            userType = userType,
            comments = trimmedComments
        )

        return repository.createEnquiry(request, authToken)
    }
}
