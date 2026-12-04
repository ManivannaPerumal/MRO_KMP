package org.example.mro.sharedLogic.feature.auth.domain.model

data class UserSession(
    val token: String,
    val partyId: String,
    val mobileNumber: String,
    val name: String = "",
    val email: String = "",
    val countryCode: String = "IN",
    val currencyCode: String = "INR",
    val userRole: String = "",
    val isRegistered: Boolean = true
)
