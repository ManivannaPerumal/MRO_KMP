package org.example.mro.sharedLogic.feature.auth.presentation

import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode

data class AuthUiState(
    val isLoading: Boolean = false,
    val countryCodes: List<CountryCode> = emptyList(),
    val countrySearchQuery: String = "",
    val selectedCountry: CountryCode? = null,
    val mobileNumber: String = "",
    val countryCode: String = "91",
    val currencyCode: String = "INR",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val otpCode: String = "",
    val name: String = "",
    val isTermsAccepted: Boolean = false,
    val userType: String = "buyer",
    val userExists: Boolean = false,
    val isOtpSent: Boolean = false,
    val isRegistered: Boolean = true,
    val forgotPasswordStep: Int = 1,
    val partyId: String = "",
    val error: String? = null
) {
    val filteredCountryCodes: List<CountryCode>
        get() = if (countrySearchQuery.isBlank()) {
            countryCodes
        } else {
            countryCodes.filter {
                it.countryName.contains(countrySearchQuery, ignoreCase = true) ||
                        it.countryCode.contains(countrySearchQuery, ignoreCase = true)
            }
        }
}

sealed interface AuthUiIntent {
    data object LoadCountryCodes : AuthUiIntent
    data class InitForgotPassword(val mobile: String, val countryCode: String) : AuthUiIntent
    data class OnCountrySearchQueryChanged(val query: String) : AuthUiIntent
    data class SelectCountry(val country: CountryCode) : AuthUiIntent
    data class OnMobileChanged(val number: String) : AuthUiIntent
    data class OnEmailChanged(val email: String) : AuthUiIntent
    data class OnAddressChanged(val address: String) : AuthUiIntent
    data class OnCityChanged(val city: String) : AuthUiIntent
    data class OnPincodeChanged(val pincode: String) : AuthUiIntent
    data class OnPasswordChanged(val password: String) : AuthUiIntent
    data class OnConfirmPasswordChanged(val confirmPassword: String) : AuthUiIntent
    data class OnOtpCodeChanged(val otp: String) : AuthUiIntent
    data class OnNameChanged(val name: String) : AuthUiIntent
    data class ToggleTermsAccepted(val isAccepted: Boolean) : AuthUiIntent
    data class OnUserTypeChanged(val type: String) : AuthUiIntent
    data object SubmitPhoneOrCheckUser : AuthUiIntent
    data object LoginWithPassword : AuthUiIntent
    data object OnForgotPasswordClicked : AuthUiIntent
    data object SubmitOtp : AuthUiIntent
    data object RegisterUser : AuthUiIntent
    data object SendForgotPasswordOtp : AuthUiIntent
    data object VerifyForgotPasswordOtp : AuthUiIntent
    data object SubmitChangePassword : AuthUiIntent
    data object Logout : AuthUiIntent
    data object ClearError : AuthUiIntent
}

sealed interface AuthUiEffect {
    data object NavigateToOtpScreen : AuthUiEffect
    data object NavigateToUserDetailScreen : AuthUiEffect
    data object NavigateToHomeScreen : AuthUiEffect
    data object NavigateToForgotPasswordScreen : AuthUiEffect
    data object NavigateToAuthScreen : AuthUiEffect
    data object PasswordChangedSuccess : AuthUiEffect
    data class ShowToast(val message: String) : AuthUiEffect
}
