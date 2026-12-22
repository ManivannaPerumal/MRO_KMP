package org.example.mro.sharedLogic.feature.auth.domain.model

data class CountryCode(
    val countryName: String,
    val countryCode: String,
    val currencyCode: String,
    val shortCode: String,
    val flag: String = ""
)
