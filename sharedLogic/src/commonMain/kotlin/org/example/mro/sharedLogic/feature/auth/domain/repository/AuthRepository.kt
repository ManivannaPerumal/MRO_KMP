package org.example.mro.sharedLogic.feature.auth.domain.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession

interface AuthRepository {
    suspend fun sendOtp(mobileNumber: String, countryCode: String, emailId: String = "", otpType: String = "login", userType: String = "buyer"): NetworkResult<String>
    suspend fun verifyOtp(mobileNumber: String, countryCode: String, otp: String, emailId: String = "", otpType: String = "login", userType: String = "buyer"): NetworkResult<UserSession>
    suspend fun login(mobileNumber: String, countryCode: String, password: String? = null, otp: String? = null): NetworkResult<UserSession>
    suspend fun register(name: String, mobileNumber: String, countryCode: String, currencyCode: String, email: String?, address: String?, city: String?, pincode: String?, userType: String?, password: String?): NetworkResult<UserSession>
    suspend fun checkUserExists(mobileNumber: String, countryCode: String): NetworkResult<Boolean>
    suspend fun getCountryCodes(): NetworkResult<List<CountryCode>>
    suspend fun changePassword(mobileNumber: String, countryCode: String, partyId: String, password: String): NetworkResult<Boolean>
    fun getSavedSession(): UserSession?
    fun logout()
}
