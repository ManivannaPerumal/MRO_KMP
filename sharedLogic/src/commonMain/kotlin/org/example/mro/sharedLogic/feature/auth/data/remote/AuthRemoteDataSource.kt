package org.example.mro.sharedLogic.feature.auth.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.auth.data.model.*

class AuthRemoteDataSource(private val client: HttpClient) {

    suspend fun sendOtp(request: SendOtpRequestDto): SentOtpResponseDto {
        return try {
            client.post(ApiConstants.SEND_OTP) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: ResponseException) {
            val status = e.response.status.value
            SentOtpResponseDto(
                status = false,
                responseCode = status,
                responseMsg = if (status == 404) "User registered already, please login" else "Failed to send OTP"
            )
        } catch (e: Exception) {
            SentOtpResponseDto(status = false, responseMsg = e.message ?: "Network error")
        }
    }

    suspend fun verifyOtp(request: VerifyOtpRequestDto): VerifyOtpResponseDto {
        return try {
            client.post(ApiConstants.VERIFY_OTP) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: ResponseException) {
            VerifyOtpResponseDto(
                status = false,
                responseCode = e.response.status.value,
                responseMsg = "Verification failed"
            )
        } catch (e: Exception) {
            VerifyOtpResponseDto(status = false, responseMsg = e.message ?: "Network error")
        }
    }

    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return try {
            client.post(ApiConstants.LOGIN) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: ResponseException) {
            LoginResponseDto(
                status = false,
                responseCode = e.response.status.value,
                responseMsg = "Login failed"
            )
        } catch (e: Exception) {
            LoginResponseDto(status = false, responseMsg = e.message ?: "Network error")
        }
    }

    suspend fun register(request: RegisterUserDetailRequestDto): RegisterUserDetailResponseDto {
        return try {
            client.post(ApiConstants.REGISTER) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: ResponseException) {
            RegisterUserDetailResponseDto(
                status = false,
                responseCode = e.response.status.value,
                responseMsg = "Registration failed"
            )
        } catch (e: Exception) {
            RegisterUserDetailResponseDto(status = false, responseMsg = e.message ?: "Network error")
        }
    }

    suspend fun checkUserExist(mobileNumber: String, countryCode: String): CheckUserExistResponseDto {
        return try {
            client.get("${ApiConstants.CHECK_USER_EXIST}?countryCode=${countryCode.replace("+", "")}&mobileNumber=$mobileNumber").body()
        } catch (e: ResponseException) {
            val status = e.response.status.value
            CheckUserExistResponseDto(exists = status == 200, responseCode = status)
        } catch (e: Exception) {
            CheckUserExistResponseDto(exists = false)
        }
    }

    suspend fun getCountryCodes(): CountryListResponseDto {
        return client.get(ApiConstants.GET_COUNTRY_CODE).body()
    }

    suspend fun changePassword(request: ChangePasswordRequestDto): VerifyOtpResponseDto {
        return try {
            client.post(ApiConstants.CHANGE_PASSWORD) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: ResponseException) {
            VerifyOtpResponseDto(
                status = false,
                responseCode = e.response.status.value,
                responseMsg = "Change password failed"
            )
        } catch (e: Exception) {
            VerifyOtpResponseDto(status = false, responseMsg = e.message ?: "Network error")
        }
    }
}
