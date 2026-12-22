package org.example.mro.sharedLogic.feature.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendOtpRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("otpType") val otpType: String = "login",
    @SerialName("userType") val userType: String = "buyer",
    @SerialName("emailId") val emailId: String = ""
)

@Serializable
data class SentOtpResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("otp") val otp: String? = null
)

@Serializable
data class VerifyOtpRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("otp") val otp: String,
    @SerialName("otpType") val otpType: String = "login",
    @SerialName("userType") val userType: String = "buyer",
    @SerialName("emailId") val emailId: String = ""
)

@Serializable
data class VerifyOtpContentDto(
    @SerialName("mobileNumber") val mobileNumber: String? = null,
    @SerialName("countryCode") val countryCode: String? = null,
    @SerialName("partyId") val partyId: Long? = null,
    @SerialName("access_token") val accessToken: String? = null
)

@Serializable
data class VerifyOtpResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("content") val content: VerifyOtpContentDto? = null
)

@Serializable
data class LoginRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("shortCode") val shortCode: String = "IN",
    @SerialName("password") val password: String? = null,
    @SerialName("fcmId") val fcmId: String? = null,
    @SerialName("otp") val otp: String? = null
)

@Serializable
data class UserDto(
    @SerialName("partyId") val partyId: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("emailId") val emailId: String? = null,
    @SerialName("mobileNumber") val mobileNumber: String? = null,
    @SerialName("countryCode") val countryCode: String? = null,
    @SerialName("currencyCode") val currencyCode: String? = null,
    @SerialName("userType") val userType: String? = null
)

@Serializable
data class LoginContentDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("user") val user: UserDto? = null
)

@Serializable
data class LoginResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("content") val content: LoginContentDto? = null
)

@Serializable
data class RegisterUserDetailRequestDto(
    @SerialName("name") val name: String,
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN",
    @SerialName("currencyCode") val currencyCode: String = "INR",
    @SerialName("countryShortCode") val countryShortCode: String = "IN",
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("emailId") val emailId: String? = null,
    @SerialName("userType") val userType: String? = "buyer",
    @SerialName("password") val password: String? = null
)

@Serializable
data class RegisterContentDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("partyId") val partyId: Long? = null,
    @SerialName("name") val name: String? = null
)

@Serializable
data class RegisterUserDetailResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("content") val content: RegisterContentDto? = null
)

@Serializable
data class CheckUserExistRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String = "IN"
)

@Serializable
data class CheckUserExistResponseDto(
    @SerialName("status") val status: Boolean? = null,
    @SerialName("responseCode") val responseCode: Int? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("exists") val exists: Boolean? = null
)

@Serializable
data class CountryCodeDto(
    @SerialName("flag") val flag: String? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("shortCode") val shortCode: String? = null,
    @SerialName("countryCode") val countryCode: String? = null,
    @SerialName("countryName") val countryName: String? = null
)

@Serializable
data class CountryContentDto(
    @SerialName("data") val data: List<CountryCodeDto>? = null
)

@Serializable
data class CountryListResponseDto(
    @SerialName("content") val content: CountryContentDto? = null
)

@Serializable
data class ChangePasswordRequestDto(
    @SerialName("mobileNumber") val mobileNumber: String,
    @SerialName("countryCode") val countryCode: String,
    @SerialName("partyId") val partyId: String,
    @SerialName("password") val password: String
)

