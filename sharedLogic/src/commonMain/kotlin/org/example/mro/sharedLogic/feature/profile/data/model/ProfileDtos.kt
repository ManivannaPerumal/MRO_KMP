package org.example.mro.sharedLogic.feature.profile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponseDto(
    @SerialName("content") val content: ProfileContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ProfileContentDto(
    @SerialName("followers") val followers: Int? = 0,
    @SerialName("following") val following: Int? = 0,
    @SerialName("profile") val profile: ProfileDto? = null
)

@Serializable
data class ProfileDto(
    @SerialName("partyId") val partyId: Long? = null,
    @SerialName("partyTypeId") val partyTypeId: String? = null,
    @SerialName("statusId") val statusId: String? = null,
    @SerialName("mobileNumber") val mobileNumber: String? = null,
    @SerialName("countryCode") val countryCode: String? = null,
    @SerialName("companyName") val companyName: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("emailId") val emailId: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("userName") val userName: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("referredBy") val referredBy: String? = null,
    @SerialName("subscriptionStatus") val subscriptionStatus: String? = null
)

@Serializable
data class UpdateProfileRequestDto(
    @SerialName("partyId") val partyId: Long,
    @SerialName("name") val name: String,
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String,
    @SerialName("emailId") val emailId: String,
    @SerialName("address") val address: String,
    @SerialName("city") val city: String,
    @SerialName("pincode") val pincode: String,
    @SerialName("country") val country: String,
    @SerialName("referredBy") val referredBy: String
)

@Serializable
data class UpdateProfileResponseDto(
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)
