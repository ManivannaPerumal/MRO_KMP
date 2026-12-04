package org.example.mro.sharedLogic.feature.auth.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession
import org.example.mro.sharedLogic.feature.auth.domain.repository.AuthRepository

class SendOtpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String): NetworkResult<String> {
        if (mobileNumber.isBlank() || mobileNumber.length < 7) {
            return NetworkResult.Error(message = "Please enter a valid mobile number")
        }
        return repository.sendOtp(mobileNumber, countryCode)
    }
}

class VerifyOtpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String, otp: String): NetworkResult<UserSession> {
        if (otp.isBlank() || otp.length < 4) {
            return NetworkResult.Error(message = "Please enter a valid OTP")
        }
        return repository.verifyOtp(mobileNumber, countryCode, otp)
    }
}

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String, password: String? = null, otp: String? = null): NetworkResult<UserSession> {
        return repository.login(mobileNumber, countryCode, password, otp)
    }
}

class RegisterUserUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        mobileNumber: String,
        countryCode: String = "IN",
        currencyCode: String = "INR",
        email: String? = null,
        userType: String? = null,
        password: String? = null
    ): NetworkResult<UserSession> {
        if (name.isBlank()) {
            return NetworkResult.Error(message = "Name cannot be empty")
        }
        return repository.register(name, mobileNumber, countryCode, currencyCode, email, userType, password)
    }
}

class CheckUserExistUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String): NetworkResult<Boolean> {
        return repository.checkUserExists(mobileNumber, countryCode)
    }
}
