package org.example.mro.sharedLogic.feature.auth.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.domain.model.UserSession
import org.example.mro.sharedLogic.feature.auth.domain.repository.AuthRepository

class SendOtpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        mobileNumber: String,
        countryCode: String,
        emailId: String = "",
        otpType: String = "login",
        userType: String = "buyer"
    ): NetworkResult<String> {
        if (mobileNumber.isBlank() || mobileNumber.length < 7) {
            return NetworkResult.Error(message = "Please enter a valid mobile number")
        }
        val type = if (otpType.isBlank()) "login" else otpType
        val user = if (userType.isBlank()) "buyer" else userType
        return repository.sendOtp(mobileNumber, countryCode, emailId, type, user)
    }
}

class VerifyOtpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        mobileNumber: String,
        countryCode: String,
        otp: String,
        emailId: String = "",
        otpType: String = "login",
        userType: String = "buyer"
    ): NetworkResult<UserSession> {
        if (otp.isBlank() || otp.length < 4) {
            return NetworkResult.Error(message = "Please enter a valid OTP")
        }
        val type = if (otpType.isBlank()) "login" else otpType
        val user = if (userType.isBlank()) "buyer" else userType
        return repository.verifyOtp(mobileNumber, countryCode, otp, emailId, type, user)
    }
}

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String, password: String? = null, otp: String? = null): NetworkResult<UserSession> {
        return repository.login(mobileNumber, countryCode, password, otp)
    }
}

class RegisterUserUseCase(private val repository: AuthRepository) {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")

    suspend operator fun invoke(
        name: String,
        mobileNumber: String,
        countryCode: String = "IN",
        currencyCode: String = "INR",
        email: String? = null,
        address: String? = null,
        city: String? = null,
        pincode: String? = null,
        password: String? = null,
        isTermsAccepted: Boolean = false,
        userType: String? = "buyer"
    ): NetworkResult<UserSession> {
        if (name.isBlank()) {
            return NetworkResult.Error(message = "Please enter name")
        }
        if (name.trim().length < 2) {
            return NetworkResult.Error(message = "Name must be at least 2 characters long")
        }
        if (email.isNullOrBlank()) {
            return NetworkResult.Error(message = "Please enter email address")
        }
        if (!emailRegex.matches(email.trim())) {
            return NetworkResult.Error(message = "Please enter a valid email address")
        }
        if (address.isNullOrBlank()) {
            return NetworkResult.Error(message = "Please enter address")
        }
        if (address.trim().length < 2) {
            return NetworkResult.Error(message = "Address must be at least 2 characters long")
        }
        if (city.isNullOrBlank()) {
            return NetworkResult.Error(message = "Please enter city")
        }
        if (city.trim().length < 2) {
            return NetworkResult.Error(message = "City must be at least 2 characters long")
        }
        if (pincode.isNullOrBlank()) {
            return NetworkResult.Error(message = "Please enter pincode")
        }
        if (pincode.trim().length < 2) {
            return NetworkResult.Error(message = "PinCode must be at least 2 characters long")
        }
        if (password.isNullOrBlank()) {
            return NetworkResult.Error(message = "Please enter password")
        }
        if (password.trim().length < 5) {
            return NetworkResult.Error(message = "Password must be at least 5 characters long")
        }
        if (!isTermsAccepted) {
            return NetworkResult.Error(message = "Please accept Terms and Conditions")
        }

        return repository.register(
            name = name,
            mobileNumber = mobileNumber,
            countryCode = countryCode,
            currencyCode = currencyCode,
            email = email,
            address = address,
            city = city,
            pincode = pincode,
            userType = userType,
            password = password
        )
    }
}

class CheckUserExistUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(mobileNumber: String, countryCode: String): NetworkResult<Boolean> {
        return repository.checkUserExists(mobileNumber, countryCode)
    }
}

class GetCountryCodesUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): NetworkResult<List<CountryCode>> {
        return repository.getCountryCodes()
    }
}

class ChangePasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        mobileNumber: String,
        countryCode: String,
        partyId: String,
        password: String
    ): NetworkResult<Boolean> {
        if (password.isBlank() || password.length < 5) {
            return NetworkResult.Error(message = "Password must be at least 5 characters")
        }
        return repository.changePassword(mobileNumber, countryCode, partyId, password)
    }
}

class LogoutUseCase(private val repository: AuthRepository) {
    operator fun invoke() {
        repository.logout()
    }
}
