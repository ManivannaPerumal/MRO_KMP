package org.example.mro.sharedLogic.feature.auth.presentation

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
import org.example.mro.sharedLogic.feature.auth.domain.usecase.*

class AuthViewModel(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val loginUseCase: LoginUseCase,
    private val registerUserUseCase: RegisterUserUseCase,
    private val checkUserExistUseCase: CheckUserExistUseCase,
    private val getCountryCodesUseCase: GetCountryCodesUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<AuthUiEffect>()
    val uiEffect: SharedFlow<AuthUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: AuthUiIntent) {
        when (intent) {
            AuthUiIntent.LoadCountryCodes -> loadCountryCodes()
            is AuthUiIntent.InitForgotPassword -> initForgotPassword(intent.mobile, intent.countryCode)
            is AuthUiIntent.OnCountrySearchQueryChanged -> _uiState.update { it.copy(countrySearchQuery = intent.query) }
            is AuthUiIntent.SelectCountry -> selectCountry(intent.country)
            is AuthUiIntent.OnMobileChanged -> onMobileNumberChanged(intent.number)
            is AuthUiIntent.OnEmailChanged -> _uiState.update { it.copy(email = intent.email) }
            is AuthUiIntent.OnAddressChanged -> _uiState.update { it.copy(address = intent.address) }
            is AuthUiIntent.OnCityChanged -> _uiState.update { it.copy(city = intent.city) }
            is AuthUiIntent.OnPincodeChanged -> _uiState.update { it.copy(pincode = intent.pincode) }
            is AuthUiIntent.OnPasswordChanged -> _uiState.update { it.copy(password = intent.password) }
            is AuthUiIntent.OnConfirmPasswordChanged -> _uiState.update { it.copy(confirmPassword = intent.confirmPassword) }
            is AuthUiIntent.OnOtpCodeChanged -> _uiState.update { it.copy(otpCode = intent.otp) }
            is AuthUiIntent.OnNameChanged -> _uiState.update { it.copy(name = intent.name) }
            is AuthUiIntent.ToggleTermsAccepted -> _uiState.update { it.copy(isTermsAccepted = intent.isAccepted) }
            is AuthUiIntent.OnUserTypeChanged -> _uiState.update { it.copy(userType = intent.type) }
            AuthUiIntent.SubmitPhoneOrCheckUser -> submitPhoneOrCheckUser()
            AuthUiIntent.LoginWithPassword -> loginWithPassword()
            AuthUiIntent.OnForgotPasswordClicked -> onForgotPasswordClicked()
            AuthUiIntent.SubmitOtp -> submitOtp()
            AuthUiIntent.RegisterUser -> registerUser()
            AuthUiIntent.SendForgotPasswordOtp -> sendForgotPasswordOtp()
            AuthUiIntent.VerifyForgotPasswordOtp -> verifyForgotPasswordOtp()
            AuthUiIntent.SubmitChangePassword -> submitChangePassword()
            AuthUiIntent.Logout -> logout()
            AuthUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun initForgotPassword(mobile: String, countryCode: String) {
        val cleanCountry = countryCode.replace("+", "").trim()
        _uiState.update { state ->
            val foundCountry = state.countryCodes.find {
                it.countryCode == cleanCountry || it.shortCode.equals(cleanCountry, ignoreCase = true)
            } ?: state.selectedCountry
            state.copy(
                mobileNumber = if (mobile.isNotBlank()) mobile else state.mobileNumber,
                countryCode = if (cleanCountry.isNotBlank()) cleanCountry else state.countryCode,
                selectedCountry = foundCountry
            )
        }
    }

    private fun loadCountryCodes() {
        viewModelScope.launch {
            when (val result = getCountryCodesUseCase()) {
                is NetworkResult.Success -> {
                    val list = result.data
                    _uiState.update { state ->
                        val code = state.countryCode.ifBlank { state.selectedCountry?.countryCode ?: "91" }
                        val foundCountry = list.find {
                            it.countryCode == code || it.shortCode.equals(code, ignoreCase = true)
                        } ?: state.selectedCountry ?: list.firstOrNull()
                        state.copy(
                            countryCodes = list,
                            selectedCountry = foundCountry,
                            countryCode = foundCountry?.countryCode ?: code
                        )
                    }
                }
                is NetworkResult.Error -> {
                    val fallback = CountryCode("India", "91", "INR", "IN")
                    _uiState.update { state ->
                        state.copy(countryCodes = listOf(fallback), selectedCountry = fallback)
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun selectCountry(country: CountryCode) {
        _uiState.update {
            it.copy(
                selectedCountry = country,
                countryCode = country.countryCode,
                currencyCode = country.currencyCode,
                countrySearchQuery = "",
                error = null
            )
        }
        authLocalDataSource.countryCode = country.countryCode
        if (_uiState.value.mobileNumber.length == 10) {
            checkUserExists(_uiState.value.mobileNumber)
        }
    }

    private fun onMobileNumberChanged(number: String) {
        _uiState.update { it.copy(mobileNumber = number, error = null) }
        if (number.length == 10) {
            checkUserExists(number)
        } else if (number.length < 10) {
            _uiState.update { it.copy(userExists = false) }
        }
    }

    private fun checkUserExists(mobile: String) {
        val country = _uiState.value.countryCode.ifBlank { _uiState.value.selectedCountry?.countryCode ?: "91" }
        viewModelScope.launch {
            when (val result = checkUserExistUseCase(mobile, country)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(userExists = result.data) }
                }
                else -> {
                    _uiState.update { it.copy(userExists = false) }
                }
            }
        }
    }

    private fun submitPhoneOrCheckUser() {
        val state = _uiState.value
        if (state.selectedCountry == null) {
            _uiState.update { it.copy(error = "Please select a country") }
            return
        }

        if (state.mobileNumber.isBlank() || state.mobileNumber.length < 7) {
            _uiState.update { it.copy(error = "Please enter a valid mobile number") }
            return
        }

        if (state.userExists) {
            loginWithPassword()
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                when (val checkResult = checkUserExistUseCase(state.mobileNumber, state.countryCode)) {
                    is NetworkResult.Success -> {
                        val exists = checkResult.data
                        if (exists) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    userExists = true,
                                    error = "User registered already, please enter password to login"
                                )
                            }
                        } else {
                            requestOtp()
                        }
                    }
                    is NetworkResult.Error -> {
                        requestOtp()
                    }
                    NetworkResult.Loading -> {}
                }
            }
        }
    }

    private fun onForgotPasswordClicked() {
        viewModelScope.launch {
            _uiEffect.emit(AuthUiEffect.NavigateToForgotPasswordScreen)
        }
    }

    private fun requestOtp() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = sendOtpUseCase(state.mobileNumber, state.countryCode, state.email)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isOtpSent = true) }
                    _uiEffect.emit(AuthUiEffect.NavigateToOtpScreen)
                    _uiEffect.emit(AuthUiEffect.ShowToast(result.data))
                }
                is NetworkResult.Error -> {
                    val msg = result.message
                    if (msg.contains("registered", ignoreCase = true) || result.code == 404) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                userExists = true,
                                error = "User registered already, please enter password to login"
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = msg) }
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loginWithPassword() {
        val state = _uiState.value
        if (state.password.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your password", isLoading = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = loginUseCase(state.mobileNumber, state.countryCode, state.password)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.emit(AuthUiEffect.NavigateToHomeScreen)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun submitOtp() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = verifyOtpUseCase(state.mobileNumber, state.countryCode, state.otpCode, state.email)) {
                is NetworkResult.Success -> {
                    val session = result.data
                    _uiState.update { it.copy(isLoading = false, isRegistered = session.isRegistered) }
                    if (session.isRegistered) {
                        _uiEffect.emit(AuthUiEffect.NavigateToHomeScreen)
                    } else {
                        _uiEffect.emit(AuthUiEffect.NavigateToUserDetailScreen)
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun registerUser() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = registerUserUseCase(
                name = state.name,
                mobileNumber = state.mobileNumber,
                countryCode = state.countryCode,
                currencyCode = state.currencyCode,
                email = state.email,
                address = state.address,
                city = state.city,
                pincode = state.pincode,
                password = state.password,
                isTermsAccepted = state.isTermsAccepted,
                userType = state.userType
            )
            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                    _uiEffect.emit(AuthUiEffect.NavigateToHomeScreen)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun sendForgotPasswordOtp() {
        val state = _uiState.value
        if (state.selectedCountry == null) {
            _uiState.update { it.copy(error = "Please select a country") }
            return
        }
        if (state.mobileNumber.isBlank() || state.mobileNumber.length < 7) {
            _uiState.update { it.copy(error = "Please enter mobile number") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = sendOtpUseCase(state.mobileNumber, state.countryCode, state.email, otpType = "changePassword", userType = state.userType)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, forgotPasswordStep = 2) }
                    _uiEffect.emit(AuthUiEffect.ShowToast(result.data))
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun verifyForgotPasswordOtp() {
        val state = _uiState.value
        if (state.otpCode.isBlank() || state.otpCode.length < 4) {
            _uiState.update { it.copy(error = "Please enter valid OTP") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = verifyOtpUseCase(state.mobileNumber, state.countryCode, state.otpCode, state.email, otpType = "changePassword", userType = state.userType)) {
                is NetworkResult.Success -> {
                    val session = result.data
                    _uiState.update { it.copy(isLoading = false, forgotPasswordStep = 3, partyId = session.partyId) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun submitChangePassword() {
        val state = _uiState.value
        if (state.password.isBlank()) {
            _uiState.update { it.copy(error = "Please enter password") }
            return
        }
        if (state.password.length < 5) {
            _uiState.update { it.copy(error = "Password must be at least 5 characters") }
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(error = "Passwords do not match") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = changePasswordUseCase(state.mobileNumber, state.countryCode, state.partyId, state.password)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, forgotPasswordStep = 1, password = "", confirmPassword = "") }
                    _uiEffect.emit(AuthUiEffect.ShowToast("Password changed successfully"))
                    _uiEffect.emit(AuthUiEffect.PasswordChangedSuccess)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun logout() {
        logoutUseCase()
        _uiState.update { AuthUiState() }
        viewModelScope.launch {
            _uiEffect.emit(AuthUiEffect.NavigateToAuthScreen)
        }
    }

    fun observeUiState(onState: (AuthUiState) -> Unit): () -> Unit {
        val job = viewModelScope.launch {
            _uiState.collect { onState(it) }
        }
        return { job.cancel() }
    }

    fun observeUiEffect(onEffect: (AuthUiEffect) -> Unit): () -> Unit {
        val job = viewModelScope.launch {
            _uiEffect.collect { onEffect(it) }
        }
        return { job.cancel() }
    }
}
