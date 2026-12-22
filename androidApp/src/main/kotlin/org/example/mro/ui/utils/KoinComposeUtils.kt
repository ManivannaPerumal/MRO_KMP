package org.example.mro.ui.utils

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.core.context.GlobalContext

@Composable
inline fun <reified T : ViewModel> koinViewModel(): T {
    return viewModel { GlobalContext.get().get(T::class) }
}

@Composable
inline fun <reified T : Any> koinInject(): T {
    return GlobalContext.get().get(T::class)
}
