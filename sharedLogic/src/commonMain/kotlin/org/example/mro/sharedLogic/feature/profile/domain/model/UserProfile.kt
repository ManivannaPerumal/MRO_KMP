package org.example.mro.sharedLogic.feature.profile.domain.model

data class UserProfile(
    val partyId: String = "",
    val name: String = "",
    val userName: String = "",
    val mobileNumber: String = "",
    val countryCode: String = "",
    val emailId: String = "",
    val companyName: String = "",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val country: String = "",
    val referredBy: String = "",
    val subscriptionStatus: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0
)
