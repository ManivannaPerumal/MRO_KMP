package org.example.mro.sharedLogic.feature.auth.presentation

data class AuthUiState(
    val isLoading: Boolean = false,
    val mobileNumber: String = "",
    val countryCode: String = "IN",
    val currencyCode: String = "INR",
    val otpCode: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val userType: String = "buyer",
    val error: String? = null,
    val isOtpSent: Boolean = false,
    val isRegistered: Boolean = true
)

sealed interface AuthUiIntent {
    data class OnMobileChanged(val number: String) : AuthUiIntent
    data class OnCountryCodeChanged(val code: String, val currency: String = "INR") : AuthUiIntent
    data class OnOtpCodeChanged(val otp: String) : AuthUiIntent
    data class OnNameChanged(val name: String) : AuthUiIntent
    data class OnEmailChanged(val email: String) : AuthUiIntent
    data class OnPasswordChanged(val password: String) : AuthUiIntent
    data class OnUserTypeChanged(val type: String) : AuthUiIntent
    data object RequestOtp : AuthUiIntent
    data object SubmitOtp : AuthUiIntent
    data object RegisterUser : AuthUiIntent
    data object ClearError : AuthUiIntent
}

sealed interface AuthUiEffect {
    data object NavigateToOtpScreen : AuthUiEffect
    data object NavigateToUserDetailScreen : AuthUiEffect
    data object NavigateToHomeScreen : AuthUiEffect
    data class ShowToast(val message: String) : AuthUiEffect
}
