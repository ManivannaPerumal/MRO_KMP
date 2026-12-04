package org.example.mro.sharedLogic.feature.auth.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.auth.data.model.CountryCodeDto
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession

interface AuthRepository {
    suspend fun sendOtp(mobileNumber: String, countryCode: String): NetworkResult<String>
    suspend fun verifyOtp(mobileNumber: String, countryCode: String, otp: String): NetworkResult<UserSession>
    suspend fun login(mobileNumber: String, countryCode: String, password: String? = null, otp: String? = null): NetworkResult<UserSession>
    suspend fun register(name: String, mobileNumber: String, countryCode: String, currencyCode: String, email: String?, userType: String?, password: String?): NetworkResult<UserSession>
    suspend fun checkUserExists(mobileNumber: String, countryCode: String): NetworkResult<Boolean>
    suspend fun getCountryCodes(): NetworkResult<List<CountryCodeDto>>
    fun getSavedSession(): UserSession?
    fun logout()
}
