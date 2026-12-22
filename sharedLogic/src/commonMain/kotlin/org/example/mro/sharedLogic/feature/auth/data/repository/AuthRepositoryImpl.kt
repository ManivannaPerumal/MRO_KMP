package org.example.mro.sharedLogic.feature.auth.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.auth.data.model.*
import org.example.mro.sharedLogic.feature.auth.data.remote.AuthRemoteDataSource
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession
import org.example.mro.sharedLogic.feature.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {

    private fun sanitizeCountryCode(code: String): String {
        val clean = code.replace("+", "").trim()
        return if (clean.isBlank()) "91" else clean
    }

    override suspend fun sendOtp(
        mobileNumber: String,
        countryCode: String,
        emailId: String,
        otpType: String,
        userType: String
    ): NetworkResult<String> {
        return try {
            val response = remoteDataSource.sendOtp(
                SendOtpRequestDto(
                    mobileNumber = mobileNumber,
                    countryCode = sanitizeCountryCode(countryCode),
                    otpType = if (otpType.isBlank()) "login" else otpType,
                    userType = if (userType.isBlank()) "buyer" else userType,
                    emailId = emailId
                )
            )
            val isSuccess = response.status == true || response.responseCode == 200
            if (isSuccess) {
                NetworkResult.Success(response.otp ?: response.responseMsg ?: response.message ?: "OTP sent successfully")
            } else {
                NetworkResult.Error(message = response.responseMsg ?: response.message ?: "Failed to send OTP")
            }
        } catch (e: Exception) {
            val friendlyMsg = if (e.message?.contains("UnknownHostException") == true || e.message?.contains("Unable to resolve host") == true) {
                "Unable to connect to server. Please check your internet connection."
            } else {
                e.message ?: "Network error occurred"
            }
            NetworkResult.Error(message = friendlyMsg, throwable = e)
        }
    }

    override suspend fun verifyOtp(
        mobileNumber: String,
        countryCode: String,
        otp: String,
        emailId: String,
        otpType: String,
        userType: String
    ): NetworkResult<UserSession> {
        return try {
            val response = remoteDataSource.verifyOtp(
                VerifyOtpRequestDto(
                    mobileNumber = mobileNumber,
                    countryCode = sanitizeCountryCode(countryCode),
                    otp = otp,
                    otpType = if (otpType.isBlank()) "login" else otpType,
                    userType = if (userType.isBlank()) "buyer" else userType,
                    emailId = emailId
                )
            )
            val isSuccess = response.status == true || response.responseCode == 200
            if (isSuccess) {
                val token = response.content?.accessToken ?: ""
                val partyId = response.content?.partyId?.toString() ?: ""
                val isRegistered = token.isNotBlank() || partyId.isNotBlank()
                val session = UserSession(
                    token = token,
                    partyId = partyId,
                    mobileNumber = mobileNumber,
                    countryCode = sanitizeCountryCode(countryCode),
                    isRegistered = isRegistered
                )
                if (isRegistered) {
                    localDataSource.saveUserSession(
                        token = session.token,
                        partyId = session.partyId,
                        mobile = session.mobileNumber,
                        country = session.countryCode
                    )
                }
                NetworkResult.Success(session)
            } else {
                NetworkResult.Error(message = response.responseMsg ?: response.message ?: "Invalid OTP")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Verification failed", throwable = e)
        }
    }

    override suspend fun login(
        mobileNumber: String,
        countryCode: String,
        password: String?,
        otp: String?
    ): NetworkResult<UserSession> {
        return try {
            val sanitized = sanitizeCountryCode(countryCode)
            val response = remoteDataSource.login(
                LoginRequestDto(
                    mobileNumber = mobileNumber,
                    countryCode = sanitized,
                    shortCode = sanitized,
                    password = password,
                    otp = otp
                )
            )
            val isSuccess = response.status == true || response.responseCode == 200
            val user = response.content?.user
            val token = response.content?.accessToken ?: ""
            if (isSuccess && (token.isNotBlank() || user != null)) {
                val session = UserSession(
                    token = token,
                    partyId = user?.partyId?.toString() ?: "",
                    mobileNumber = user?.mobileNumber ?: mobileNumber,
                    name = user?.name ?: "",
                    email = user?.emailId ?: "",
                    userRole = user?.userType ?: "buyer",
                    isRegistered = true
                )
                localDataSource.saveUserSession(
                    token = session.token,
                    partyId = session.partyId,
                    mobile = session.mobileNumber,
                    name = session.name,
                    email = session.email,
                    role = session.userRole
                )
                NetworkResult.Success(session)
            } else {
                NetworkResult.Error(message = response.responseMsg ?: response.message ?: "Login failed")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Login request failed", throwable = e)
        }
    }

    override suspend fun register(
        name: String,
        mobileNumber: String,
        countryCode: String,
        currencyCode: String,
        email: String?,
        address: String?,
        city: String?,
        pincode: String?,
        userType: String?,
        password: String?
    ): NetworkResult<UserSession> {
        return try {
            val sanitized = sanitizeCountryCode(countryCode)
            val response = remoteDataSource.register(
                RegisterUserDetailRequestDto(
                    name = name,
                    mobileNumber = mobileNumber,
                    countryCode = sanitized,
                    currencyCode = currencyCode,
                    countryShortCode = sanitized,
                    address = address,
                    city = city,
                    pincode = pincode,
                    emailId = email,
                    userType = if (userType.isNullOrBlank()) "buyer" else userType,
                    password = password
                )
            )
            val isSuccess = response.status == true || response.responseCode == 200
            val token = response.content?.accessToken ?: ""
            val partyId = response.content?.partyId?.toString() ?: ""
            if (isSuccess) {
                val session = UserSession(
                    token = token,
                    partyId = partyId,
                    mobileNumber = mobileNumber,
                    name = name,
                    email = email ?: "",
                    countryCode = sanitized,
                    currencyCode = currencyCode,
                    isRegistered = true
                )
                localDataSource.saveUserSession(
                    token = session.token,
                    partyId = session.partyId,
                    mobile = session.mobileNumber,
                    name = session.name,
                    email = session.email,
                    country = session.countryCode,
                    currency = session.currencyCode
                )
                NetworkResult.Success(session)
            } else {
                NetworkResult.Error(message = response.responseMsg ?: response.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Registration request failed", throwable = e)
        }
    }

    override suspend fun checkUserExists(mobileNumber: String, countryCode: String): NetworkResult<Boolean> {
        return try {
            val response = remoteDataSource.checkUserExist(mobileNumber, sanitizeCountryCode(countryCode))
            val exists = response.exists == true || response.responseCode == 200
            NetworkResult.Success(exists)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to check user status", throwable = e)
        }
    }

    override suspend fun getCountryCodes(): NetworkResult<List<CountryCode>> {
        return try {
            val response = remoteDataSource.getCountryCodes()
            val list = response.content?.data?.map { dto ->
                CountryCode(
                    countryName = dto.countryName ?: "India",
                    countryCode = dto.countryCode ?: "91",
                    currencyCode = dto.code ?: "INR",
                    shortCode = dto.shortCode ?: "IN",
                    flag = dto.flag ?: ""
                )
            }?.distinctBy { "${it.countryCode}_${it.countryName}_${it.shortCode}" } ?: emptyList()
            if (list.isNotEmpty()) {
                NetworkResult.Success(list)
            } else {
                NetworkResult.Success(getDefaultCountryList())
            }
        } catch (e: Exception) {
            NetworkResult.Success(getDefaultCountryList())
        }
    }

    private fun getDefaultCountryList(): List<CountryCode> {
        return listOf(
            CountryCode(countryName = "India", countryCode = "91", currencyCode = "INR", shortCode = "IN"),
            CountryCode(countryName = "Singapore", countryCode = "65", currencyCode = "SGD", shortCode = "SG"),
            CountryCode(countryName = "Malaysia", countryCode = "60", currencyCode = "MYR", shortCode = "MY"),
            CountryCode(countryName = "United States", countryCode = "1", currencyCode = "USD", shortCode = "US"),
            CountryCode(countryName = "United Arab Emirates", countryCode = "971", currencyCode = "AED", shortCode = "AE")
        )
    }

    override fun getSavedSession(): UserSession? {
        if (!localDataSource.isLoggedIn) return null
        return UserSession(
            token = localDataSource.authToken,
            partyId = localDataSource.partyId,
            mobileNumber = localDataSource.mobileNumber,
            name = localDataSource.userName,
            email = localDataSource.emailId,
            countryCode = localDataSource.countryCode,
            currencyCode = localDataSource.currencyCode,
            userRole = localDataSource.userRole
        )
    }

    override fun logout() {
        localDataSource.clearSession()
    }

    override suspend fun changePassword(
        mobileNumber: String,
        countryCode: String,
        partyId: String,
        password: String
    ): NetworkResult<Boolean> {
        return try {
            val response = remoteDataSource.changePassword(
                ChangePasswordRequestDto(
                    mobileNumber = mobileNumber,
                    countryCode = sanitizeCountryCode(countryCode),
                    partyId = partyId,
                    password = password
                )
            )
            if (response.responseCode == 200 || response.status == true) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error(message = response.responseMsg ?: response.message ?: "Failed to change password")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to change password", throwable = e)
        }
    }
}
