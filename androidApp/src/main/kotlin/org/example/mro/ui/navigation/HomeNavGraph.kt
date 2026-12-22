package org.example.mro.ui.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.example.mro.ui.screens.MROMainScreen

/**
 * Nested Navigation Graph for Home Feature
 */
fun EntryProviderScope<NavKey>.homeNavGraph(
    navigator: Navigator
) {
    entry<HomeKey.Home> {
        MROMainScreen(
            onNavigateToProductDetail = { productId ->
                navigator.navigate(ProductKey.ProductDetail(productId))
            },
            onNavigateToSearch = { _ -> },
            onLogout = {
                navigator.clearAndNavigate(AuthKey.PhoneNumber)
            }
        )
    }
}
