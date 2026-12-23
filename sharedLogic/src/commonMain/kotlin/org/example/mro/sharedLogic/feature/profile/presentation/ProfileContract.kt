package org.example.mro.sharedLogic.feature.profile.presentation

import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val countryCode: String = "91",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val referredBy: String = "",
    val subscriptionStatus: String = "",
    val countryCodes: List<CountryCode> = emptyList(),
    val selectedCountry: CountryCode? = null,
    val countrySearchQuery: String = "",
    val isBiometricEnabled: Boolean = false,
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

sealed interface ProfileUiIntent {
    data object LoadProfile : ProfileUiIntent
    data class OnNameChanged(val name: String) : ProfileUiIntent
    data class OnEmailChanged(val email: String) : ProfileUiIntent
    data class OnAddressChanged(val address: String) : ProfileUiIntent
    data class OnCityChanged(val city: String) : ProfileUiIntent
    data class OnPincodeChanged(val pincode: String) : ProfileUiIntent
    data class OnReferredByChanged(val referredBy: String) : ProfileUiIntent
    data class OnCountrySearchQueryChanged(val query: String) : ProfileUiIntent
    data class SelectCountry(val country: CountryCode) : ProfileUiIntent
    data class ToggleBiometric(val enabled: Boolean) : ProfileUiIntent
    data object SubmitProfileUpdate : ProfileUiIntent
    data object ClearError : ProfileUiIntent
}

sealed interface ProfileUiEffect {
    data class ShowToast(val message: String) : ProfileUiEffect
    data object ProfileUpdatedSuccess : ProfileUiEffect
}
