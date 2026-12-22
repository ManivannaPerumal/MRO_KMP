package org.example.mro.ui.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.example.mro.ui.screens.ProductDetailScreen

/**
 * Nested Navigation Graph for Product Feature
 */
fun EntryProviderScope<NavKey>.productNavGraph(
    navigator: Navigator
) {
    entry<ProductKey.ProductDetail> { key ->
        ProductDetailScreen(
            productId = key.productId,
            onBack = {
                navigator.goBack()
            }
        )
    }
}
