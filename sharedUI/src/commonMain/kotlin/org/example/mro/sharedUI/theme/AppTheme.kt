package org.example.mro.sharedUI.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AppColors.ThemeBlueColor,
    onPrimary = AppColors.White,
    secondary = AppColors.ThemeColor,
    background = AppColors.White,
    surface = AppColors.LightGrey,
    onSurface = AppColors.TextColor
)

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.ThemeBlueColor,
    onPrimary = AppColors.White,
    secondary = AppColors.ThemeColor,
    background = AppColors.Black,
    surface = AppColors.Grey600,
    onSurface = AppColors.White
)

@Composable
fun MROTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
