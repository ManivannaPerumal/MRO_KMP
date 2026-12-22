package org.example.mro.ui.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.example.mro.ui.screens.SplashScreen

/**
 * Nested Navigation Graph for Splash Feature
 */
fun EntryProviderScope<NavKey>.splashNavGraph(
    navigator: Navigator
) {
    entry<SplashKey> {
        SplashScreen(
            onNavigateToHome = {
                navigator.clearAndNavigate(HomeKey.Home)
            },
            onNavigateToAuth = {
                navigator.clearAndNavigate(AuthKey.PhoneNumber)
            }
        )
    }
}
