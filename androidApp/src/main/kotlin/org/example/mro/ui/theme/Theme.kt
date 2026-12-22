package org.example.mro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ThemeBlueColor,
    onPrimary = White,
    secondary = ThemeColor,
    background = White,
    surface = LightGrey,
    onSurface = TextColor
)

@Composable
fun MROTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
