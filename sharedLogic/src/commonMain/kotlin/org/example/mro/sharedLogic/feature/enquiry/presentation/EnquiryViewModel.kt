package org.example.mro.sharedLogic.feature.enquiry.presentation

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
import org.example.mro.sharedLogic.feature.enquiry.domain.usecase.CreateEnquiryUseCase

class EnquiryViewModel(
    private val createEnquiryUseCase: CreateEnquiryUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnquiryUiState())
    val uiState: StateFlow<EnquiryUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<EnquiryUiEffect>()
    val uiEffect: SharedFlow<EnquiryUiEffect> = _uiEffect.asSharedFlow()

    init {
        loadPrefilledUserData()
    }

    private fun loadPrefilledUserData() {
        _uiState.update {
            it.copy(
                name = authLocalDataSource.userName,
                phoneNumber = authLocalDataSource.mobileNumber,
                email = authLocalDataSource.emailId
            )
        }
    }

    fun onIntent(intent: EnquiryUiIntent) {
        when (intent) {
            is EnquiryUiIntent.OnNameChanged -> _uiState.update { it.copy(name = intent.name) }
            is EnquiryUiIntent.OnPhoneChanged -> _uiState.update { it.copy(phoneNumber = intent.phone) }
            is EnquiryUiIntent.OnEmailChanged -> _uiState.update { it.copy(email = intent.email) }
            is EnquiryUiIntent.OnUserTypeSelected -> _uiState.update { it.copy(selectedUserType = intent.userType) }
            is EnquiryUiIntent.OnCommentsChanged -> _uiState.update { it.copy(comments = intent.comments) }
            EnquiryUiIntent.SubmitEnquiry -> submitEnquiry()
            EnquiryUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun submitEnquiry() {
        val state = _uiState.value
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = createEnquiryUseCase(
                partyId = partyId,
                name = state.name,
                phoneNumber = state.phoneNumber,
                email = state.email,
                userType = state.selectedUserType.orEmpty(),
                comments = state.comments,
                authToken = authToken
            )) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            comments = "",
                            selectedUserType = null
                        )
                    }
                    _uiEffect.emit(EnquiryUiEffect.ShowToast(result.data))
                    _uiEffect.emit(EnquiryUiEffect.EnquirySubmittedSuccess)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                    _uiEffect.emit(EnquiryUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }
}
