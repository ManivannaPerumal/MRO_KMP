package org.example.mro.sharedLogic.feature.auth.data.repository

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.auth.data.model.*
import org.example.mro.sharedLogic.feature.auth.data.remote.AuthRemoteDataSource
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession
import org.example.mro.sharedLogic.feature.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {

    override suspend fun sendOtp(mobileNumber: String, countryCode: String): NetworkResult<String> {
        return try {
            val response = remoteDataSource.sendOtp(SendOtpRequestDto(mobileNumber, countryCode))
            if (response.status == true) {
                NetworkResult.Success(response.otp ?: response.message ?: "OTP sent successfully")
            } else {
                NetworkResult.Error(message = response.message ?: "Failed to send OTP")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Network error occurred", throwable = e)
        }
    }

    override suspend fun verifyOtp(mobileNumber: String, countryCode: String, otp: String): NetworkResult<UserSession> {
        return try {
            val response = remoteDataSource.verifyOtp(VerifyOtpRequestDto(mobileNumber, countryCode, otp))
            if (response.status == true && response.token != null) {
                val session = UserSession(
                    token = response.token,
                    partyId = response.partyId ?: "",
                    mobileNumber = mobileNumber,
                    countryCode = countryCode,
                    isRegistered = response.isRegistered ?: true
                )
                localDataSource.saveUserSession(
                    token = session.token,
                    partyId = session.partyId,
                    mobile = session.mobileNumber,
                    country = session.countryCode
                )
                NetworkResult.Success(session)
            } else {
                NetworkResult.Error(message = response.message ?: "Invalid OTP")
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
            val response = remoteDataSource.login(LoginRequestDto(mobileNumber, countryCode, password, otp))
            if (response.status == true && response.token != null) {
                val session = UserSession(
                    token = response.token,
                    partyId = response.partyId ?: "",
                    mobileNumber = response.mobileNumber ?: mobileNumber,
                    name = response.name ?: "",
                    email = response.email ?: "",
                    userRole = response.userRole ?: ""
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
                NetworkResult.Error(message = response.message ?: "Login failed")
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
        userType: String?,
        password: String?
    ): NetworkResult<UserSession> {
        return try {
            val response = remoteDataSource.register(
                RegisterUserDetailRequestDto(
                    name = name,
                    mobileNumber = mobileNumber,
                    countryCode = countryCode,
                    currencyCode = currencyCode,
                    email = email,
                    userType = userType,
                    password = password
                )
            )
            if (response.status == true && response.token != null) {
                val session = UserSession(
                    token = response.token,
                    partyId = response.partyId ?: "",
                    mobileNumber = mobileNumber,
                    name = name,
                    email = email ?: "",
                    countryCode = countryCode,
                    currencyCode = currencyCode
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
                NetworkResult.Error(message = response.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Registration request failed", throwable = e)
        }
    }

    override suspend fun checkUserExists(mobileNumber: String, countryCode: String): NetworkResult<Boolean> {
        return try {
            val response = remoteDataSource.checkUserExist(CheckUserExistRequestDto(mobileNumber, countryCode))
            NetworkResult.Success(response.exists == true)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to check user status", throwable = e)
        }
    }

    override suspend fun getCountryCodes(): NetworkResult<List<CountryCodeDto>> {
        return try {
            val codes = remoteDataSource.getCountryCodes()
            NetworkResult.Success(codes)
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Failed to load country codes", throwable = e)
        }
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
}
