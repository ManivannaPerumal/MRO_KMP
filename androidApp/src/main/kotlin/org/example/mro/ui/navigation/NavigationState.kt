package org.example.mro.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

/**
 * State holder and Navigator for Navigation 3 back stack operations.
 */
class Navigator(
    val backStack: NavBackStack<NavKey>
) {
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    fun popUpToAndNavigate(
        routeToPopTo: NavKey,
        inclusive: Boolean = true,
        newRoute: NavKey
    ) {
        val index = backStack.indexOfLast { it == routeToPopTo }
        if (index != -1) {
            val targetIndex = if (inclusive) index else index + 1
            while (backStack.size > targetIndex) {
                backStack.removeLastOrNull()
            }
        }
        backStack.add(newRoute)
    }

    fun clearAndNavigate(newRoute: NavKey) {
        backStack.clear()
        backStack.add(newRoute)
    }

    fun goBack(): Boolean {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
            return true
        }
        return false
    }
}

@Composable
fun rememberNavigator(
    startDestination: NavKey = SplashKey
): Navigator {
    val backStack = rememberNavBackStack(startDestination)
    return remember(backStack) {
        Navigator(backStack = backStack)
    }
}
