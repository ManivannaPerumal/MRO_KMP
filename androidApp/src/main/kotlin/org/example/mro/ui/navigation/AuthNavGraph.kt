package org.example.mro.ui.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.ui.screens.ForgotPasswordScreen
import org.example.mro.ui.screens.OTPScreen
import org.example.mro.ui.screens.PhoneNumberScreen
import org.example.mro.ui.screens.UserDetailsScreen
import org.koin.androidx.compose.koinViewModel

/**
 * Nested Navigation Graph for Auth Feature.
 * Encapsulates Phone Number, Forgot Password, OTP, and User Details destinations.
 */
fun EntryProviderScope<NavKey>.authNavGraph(
    navigator: Navigator
) {
    entry<AuthKey.PhoneNumber> {
        val authViewModel: AuthViewModel = koinViewModel()
        PhoneNumberScreen(
            viewModel = authViewModel,
            onNavigateToOtp = { mobile, country ->
                navigator.navigate(AuthKey.OTP(mobile, country))
            },
            onNavigateToHome = {
                navigator.clearAndNavigate(HomeKey.Home)
            },
            onNavigateToForgotPassword = {
                navigator.navigate(AuthKey.ForgotPassword)
            }
        )
    }

    entry<AuthKey.ForgotPassword> {
        val authViewModel: AuthViewModel = koinViewModel()
        ForgotPasswordScreen(
            viewModel = authViewModel,
            onNavigateToOtp = { m, c ->
                navigator.navigate(AuthKey.OTP(m, c))
            },
            onBack = {
                navigator.goBack()
            }
        )
    }

    entry<AuthKey.OTP> { key ->
        OTPScreen(
            mobileNumber = key.mobile,
            countryCode = key.country,
            onNavigateToHome = {
                navigator.clearAndNavigate(HomeKey.Home)
            },
            onNavigateToUserDetail = {
                navigator.navigate(AuthKey.UserDetail(key.mobile, key.country))
            }
        )
    }

    entry<AuthKey.UserDetail> {
        UserDetailsScreen(
            onNavigateToHome = {
                navigator.clearAndNavigate(HomeKey.Home)
            }
        )
    }
}
