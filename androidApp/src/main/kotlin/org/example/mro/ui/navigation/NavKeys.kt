package org.example.mro.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation 3 Keys for MRO Application.
 * Organized by Feature for Nested Navigation.
 */

// Splash Feature
@Serializable
data object SplashKey : NavKey

// Auth Feature Nested Graph Keys
sealed interface AuthKey : NavKey {
    @Serializable
    data object PhoneNumber : AuthKey

    @Serializable
    data object ForgotPassword : AuthKey

    @Serializable
    data class OTP(val mobile: String, val country: String) : AuthKey

    @Serializable
    data class UserDetail(val mobile: String, val country: String) : AuthKey
}

// Home Feature Nested Graph Keys
sealed interface HomeKey : NavKey {
    @Serializable
    data object Home : HomeKey

    @Serializable
    data object Profile : HomeKey
}

// Product Feature Nested Graph Keys
sealed interface ProductKey : NavKey {
    @Serializable
    data class ProductDetail(val productId: String) : ProductKey

    @Serializable
    data class CategorySearch(
        val categoryId: String = "",
        val categoryName: String = "",
        val initialQuery: String = ""
    ) : ProductKey
}
