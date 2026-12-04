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
import org.example.mro.sharedLogic.feature.auth.domain.usecase.CheckUserExistUseCase
import org.example.mro.sharedLogic.feature.auth.domain.usecase.RegisterUserUseCase
import org.example.mro.sharedLogic.feature.auth.domain.usecase.SendOtpUseCase
import org.example.mro.sharedLogic.feature.auth.domain.usecase.VerifyOtpUseCase

class AuthViewModel(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val registerUserUseCase: RegisterUserUseCase,
    private val checkUserExistUseCase: CheckUserExistUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<AuthUiEffect>()
    val uiEffect: SharedFlow<AuthUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: AuthUiIntent) {
        when (intent) {
            is AuthUiIntent.OnMobileChanged -> _uiState.update { it.copy(mobileNumber = intent.number) }
            is AuthUiIntent.OnCountryCodeChanged -> _uiState.update { it.copy(countryCode = intent.code, currencyCode = intent.currency) }
            is AuthUiIntent.OnOtpCodeChanged -> _uiState.update { it.copy(otpCode = intent.otp) }
            is AuthUiIntent.OnNameChanged -> _uiState.update { it.copy(name = intent.name) }
            is AuthUiIntent.OnEmailChanged -> _uiState.update { it.copy(email = intent.email) }
            is AuthUiIntent.OnPasswordChanged -> _uiState.update { it.copy(password = intent.password) }
            is AuthUiIntent.OnUserTypeChanged -> _uiState.update { it.copy(userType = intent.type) }
            AuthUiIntent.RequestOtp -> requestOtp()
            AuthUiIntent.SubmitOtp -> submitOtp()
            AuthUiIntent.RegisterUser -> registerUser()
            AuthUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun requestOtp() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = sendOtpUseCase(state.mobileNumber, state.countryCode)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isOtpSent = true) }
                    _uiEffect.emit(AuthUiEffect.NavigateToOtpScreen)
                    _uiEffect.emit(AuthUiEffect.ShowToast(result.data))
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
            when (val result = verifyOtpUseCase(state.mobileNumber, state.countryCode, state.otpCode)) {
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
                userType = state.userType,
                password = state.password.takeIf { it.isNotBlank() }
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
}
