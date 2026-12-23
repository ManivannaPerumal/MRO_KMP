package org.example.mro.sharedLogic.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.domain.usecase.GetCountryCodesUseCase
import org.example.mro.sharedLogic.feature.profile.domain.model.UserProfile
import org.example.mro.sharedLogic.feature.profile.domain.usecase.GetBiometricStatusUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.GetProfileUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.ToggleBiometricUseCase
import org.example.mro.sharedLogic.feature.profile.domain.usecase.UpdateProfileUseCase

class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getCountryCodesUseCase: GetCountryCodesUseCase,
    private val getBiometricStatusUseCase: GetBiometricStatusUseCase,
    private val toggleBiometricUseCase: ToggleBiometricUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<ProfileUiEffect>()
    val uiEffect: SharedFlow<ProfileUiEffect> = _uiEffect.asSharedFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

    init {
        loadProfile()
    }

    fun onIntent(intent: ProfileUiIntent) {
        when (intent) {
            ProfileUiIntent.LoadProfile -> loadProfile()
            is ProfileUiIntent.OnNameChanged -> _uiState.update { it.copy(name = intent.name) }
            is ProfileUiIntent.OnEmailChanged -> _uiState.update { it.copy(email = intent.email) }
            is ProfileUiIntent.OnAddressChanged -> _uiState.update { it.copy(address = intent.address) }
            is ProfileUiIntent.OnCityChanged -> _uiState.update { it.copy(city = intent.city) }
            is ProfileUiIntent.OnPincodeChanged -> _uiState.update { it.copy(pincode = intent.pincode) }
            is ProfileUiIntent.OnReferredByChanged -> _uiState.update { it.copy(referredBy = intent.referredBy) }
            is ProfileUiIntent.OnCountrySearchQueryChanged -> _uiState.update { it.copy(countrySearchQuery = intent.query) }
            is ProfileUiIntent.SelectCountry -> selectCountry(intent.country)
            is ProfileUiIntent.ToggleBiometric -> toggleBiometric(intent.enabled)
            ProfileUiIntent.SubmitProfileUpdate -> submitProfileUpdate()
            ProfileUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    fun loadProfile() {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken
        val isBiometric = getBiometricStatusUseCase()

        _uiState.update {
            it.copy(
                isLoading = true,
                partyId = partyId,
                isBiometricEnabled = isBiometric,
                mobileNumber = authLocalDataSource.mobileNumber,
                countryCode = authLocalDataSource.countryCode,
                error = null
            )
        }

        viewModelScope.launch {
            // Load Country Codes
            when (val countryResult = getCountryCodesUseCase()) {
                is NetworkResult.Success -> {
                    val countries = countryResult.data
                    _uiState.update { state ->
                        state.copy(
                            countryCodes = countries,
                            selectedCountry = countries.firstOrNull { it.countryCode == state.countryCode }
                        )
                    }
                }
                else -> {}
            }

            // Load User Profile
            if (partyId.isNotBlank()) {
                when (val result = getProfileUseCase(partyId, authToken)) {
                    is NetworkResult.Success -> {
                        val profile = result.data
                        val selected = _uiState.value.countryCodes.firstOrNull {
                            it.countryName.equals(profile.country, ignoreCase = true) ||
                                    it.countryCode == profile.countryCode.replace("+", "")
                        } ?: _uiState.value.selectedCountry

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                name = profile.name,
                                email = profile.emailId,
                                mobileNumber = profile.mobileNumber.ifBlank { it.mobileNumber },
                                countryCode = profile.countryCode.ifBlank { it.countryCode },
                                address = profile.address,
                                city = profile.city,
                                pincode = profile.pincode,
                                referredBy = profile.referredBy,
                                subscriptionStatus = profile.subscriptionStatus,
                                selectedCountry = selected
                            )
                        }
                    }
                    is NetworkResult.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = result.message) }
                    }
                    NetworkResult.Loading -> {}
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun selectCountry(country: CountryCode) {
        _uiState.update {
            it.copy(
                selectedCountry = country,
                countryCode = country.countryCode
            )
        }
    }

    private fun toggleBiometric(enabled: Boolean) {
        toggleBiometricUseCase(enabled)
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    private fun submitProfileUpdate() {
        val state = _uiState.value
        val name = state.name.trim()
        val email = state.email.trim()
        val address = state.address.trim()
        val city = state.city.trim()
        val pincode = state.pincode.trim()
        val selectedCountry = state.selectedCountry

        if (name.isEmpty()) {
            emitToast("Please enter name")
            return
        }
        if (name.length < 2) {
            emitToast("Name must be at least 2 characters long")
            return
        }
        if (email.isEmpty()) {
            emitToast("Please enter email address")
            return
        }
        if (!emailRegex.matches(email)) {
            emitToast("Please enter a valid email address")
            return
        }
        if (address.isEmpty()) {
            emitToast("Please enter address")
            return
        }
        if (address.length < 2) {
            emitToast("Address must be at least 2 characters long")
            return
        }
        if (city.isEmpty()) {
            emitToast("Please enter city")
            return
        }
        if (city.length < 2) {
            emitToast("City must be at least 2 characters long")
            return
        }
        if (pincode.isEmpty()) {
            emitToast("Please enter pincode")
            return
        }
        if (pincode.length < 2) {
            emitToast("PinCode must be at least 2 characters long")
            return
        }
        if (selectedCountry == null) {
            emitToast("Please select country")
            return
        }

        val authToken = authLocalDataSource.authToken
        val userProfile = UserProfile(
            partyId = state.partyId,
            name = name,
            mobileNumber = state.mobileNumber,
            countryCode = state.countryCode,
            emailId = email,
            address = address,
            city = city,
            pincode = pincode,
            country = selectedCountry.countryName,
            referredBy = state.referredBy.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, error = null) }
            when (val result = updateProfileUseCase(userProfile, authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isUpdating = false) }
                    // Update session cached values
                    authLocalDataSource.userName = name
                    authLocalDataSource.emailId = email
                    _uiEffect.emit(ProfileUiEffect.ShowToast(result.data))
                    _uiEffect.emit(ProfileUiEffect.ProfileUpdatedSuccess)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isUpdating = false, error = result.message) }
                    _uiEffect.emit(ProfileUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun emitToast(msg: String) {
        viewModelScope.launch {
            _uiEffect.emit(ProfileUiEffect.ShowToast(msg))
        }
    }
}
