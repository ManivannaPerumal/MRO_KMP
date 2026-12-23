package org.example.mro.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.mro.ui.theme.TextColor

/**
 * Standardized SnackbarHost component for MRO Application.
 * Renders modern floating rounded snackbars.
 */
@Composable
fun MRSnackbarHost(
    hostState: SnackbarHostState,
    containerColor: Color = TextColor,
    contentColor: Color = Color.White
) {
    SnackbarHost(hostState = hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = containerColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(10.dp)
        )
    }
}
