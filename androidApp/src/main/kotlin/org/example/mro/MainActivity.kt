package org.example.mro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.example.mro.ui.navigation.SplashKey
import org.example.mro.ui.navigation.authNavGraph
import org.example.mro.ui.navigation.homeNavGraph
import org.example.mro.ui.navigation.productNavGraph
import org.example.mro.ui.navigation.rememberNavigator
import org.example.mro.ui.navigation.splashNavGraph
import org.example.mro.ui.theme.MROTheme
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)
        setContent {
            MROTheme {
                MROAppNavigation()
            }
        }
    }
}

@Composable
fun MROAppNavigation() {
    val navigator = rememberNavigator(startDestination = SplashKey)

    val entryProvider = remember(navigator) {
        entryProvider<NavKey> {
            splashNavGraph(navigator)
            authNavGraph(navigator)
            homeNavGraph(navigator)
            productNavGraph(navigator)
        }
    }

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        entryProvider = entryProvider
    )
}
