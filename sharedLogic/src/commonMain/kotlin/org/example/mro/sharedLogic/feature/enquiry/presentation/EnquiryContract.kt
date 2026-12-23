package org.example.mro.sharedLogic.feature.enquiry.presentation

data class EnquiryUiState(
    val isSubmitting: Boolean = false,
    val name: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val selectedUserType: String? = null,
    val comments: String = "",
    val userTypes: List<String> = listOf("Buyer", "Seller", "Both"),
    val error: String? = null
)

sealed interface EnquiryUiIntent {
    data class OnNameChanged(val name: String) : EnquiryUiIntent
    data class OnPhoneChanged(val phone: String) : EnquiryUiIntent
    data class OnEmailChanged(val email: String) : EnquiryUiIntent
    data class OnUserTypeSelected(val userType: String) : EnquiryUiIntent
    data class OnCommentsChanged(val comments: String) : EnquiryUiIntent
    data object SubmitEnquiry : EnquiryUiIntent
    data object ClearError : EnquiryUiIntent
}

sealed interface EnquiryUiEffect {
    data class ShowToast(val message: String) : EnquiryUiEffect
    data object EnquirySubmittedSuccess : EnquiryUiEffect
}
