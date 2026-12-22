package org.example.mro.sharedUI.theme

import androidx.compose.material3.MaterialTheme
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

@Composable
fun MROTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
