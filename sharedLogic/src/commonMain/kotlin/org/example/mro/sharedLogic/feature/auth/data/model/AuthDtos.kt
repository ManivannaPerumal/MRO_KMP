package org.example.mro.sharedLogic.feature.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendOtpRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN"
)

@Serializable
data class SentOtpResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("otp") val otp: String? = null
)

@Serializable
data class VerifyOtpRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("otp") val otp: String
)

@Serializable
data class VerifyOtpResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("token") val token: String? = null,
    @SerialName("partyId") val partyId: String? = null,
    @SerialName("isRegistered") val isRegistered: Boolean? = null
)

@Serializable
data class LoginRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("password") val password: String? = null,
    @SerialName("otp") val otp: String? = null
)

@Serializable
data class LoginResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("token") val token: String? = null,
    @SerialName("partyId") val partyId: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("mobileNumber") val mobileNumber: String? = null,
    @SerialName("userRole") val userRole: String? = null
)

@Serializable
data class RegisterUserDetailRequestDto(
    @SerialName("name") val name: String,
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("currencyCode") val currencyCode: String = "INR",
    @SerialName("email") val email: String? = null,
    @SerialName("userType") val userType: String? = null,
    @SerialName("password") val password: String? = null
)

@Serializable
data class RegisterUserDetailResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("token") val token: String? = null,
    @SerialName("partyId") val partyId: String? = null
)

@Serializable
data class CheckUserExistRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN"
)

@Serializable
data class CheckUserExistResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("exists") val exists: Boolean? = null
)

@Serializable
data class CountryCodeDto(
    @SerialName("countryCode") val countryCode: String,
    @SerialName("countryName") val countryName: String,
    @SerialName("dialCode") val dialCode: String,
    @SerialName("currencyCode") val currencyCode: String
)
