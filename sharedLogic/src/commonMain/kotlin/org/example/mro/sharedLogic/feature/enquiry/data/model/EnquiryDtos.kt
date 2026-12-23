package org.example.mro.sharedLogic.feature.enquiry.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EnquiryRequestDto(
    @SerialName("partyId") val partyId: String = "",
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("phoneNumber") val phoneNumber: String,
    @SerialName("userType") val userType: String,
    @SerialName("comments") val comments: String
)

@Serializable
data class EnquiryResponseDto(
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)
