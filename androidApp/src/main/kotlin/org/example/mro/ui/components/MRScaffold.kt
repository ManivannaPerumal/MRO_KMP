package org.example.mro.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.example.mro.ui.theme.ThemeBlueColor

/**
 * Standardized Common Screen Scaffold for MRO Application (patterned after RedTaxi RTScreenScaffold).
 * Encapsulates Scaffold setup, MRToolbar, bottomBar, background container colors, and WindowInsets.
 */
@Composable
fun MRScaffold(
    modifier: Modifier = Modifier,
    title: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit) = {},
    topBarContainerColor: Color = ThemeBlueColor,
    topBarContentColor: Color = Color.White,
    containerColor: Color = Color.White,
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = containerColor,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (title != null) {
                MRToolbar(
                    title = title,
                    onBackClick = onBackClick,
                    actions = actions,
                    containerColor = topBarContainerColor,
                    contentColor = topBarContentColor
                )
            }
        },
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        content = content
    )
}
