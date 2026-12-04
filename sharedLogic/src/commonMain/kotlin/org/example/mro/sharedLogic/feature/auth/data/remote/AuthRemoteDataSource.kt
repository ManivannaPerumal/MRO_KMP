package org.example.mro.sharedLogic.feature.auth.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.auth.data.model.*

class AuthRemoteDataSource(private val client: HttpClient) {

    suspend fun sendOtp(request: SendOtpRequestDto): SentOtpResponseDto {
        return client.post(ApiConstants.SEND_OTP) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun verifyOtp(request: VerifyOtpRequestDto): VerifyOtpResponseDto {
        return client.post(ApiConstants.VERIFY_OTP) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return client.post(ApiConstants.LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterUserDetailRequestDto): RegisterUserDetailResponseDto {
        return client.post(ApiConstants.REGISTER) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun checkUserExist(request: CheckUserExistRequestDto): CheckUserExistResponseDto {
        return client.post(ApiConstants.CHECK_USER_EXIST) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getCountryCodes(): List<CountryCodeDto> {
        return client.get(ApiConstants.GET_COUNTRY_CODE).body()
    }
}
