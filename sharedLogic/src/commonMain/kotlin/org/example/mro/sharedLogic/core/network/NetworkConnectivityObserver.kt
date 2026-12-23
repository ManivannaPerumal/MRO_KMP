package org.example.mro.sharedLogic.core.network

import kotlinx.coroutines.flow.StateFlow

sealed interface NetworkState {
    data object Available : NetworkState
    data object Unavailable : NetworkState
}

interface NetworkConnectivityObserver {
    val networkState: StateFlow<NetworkState>
}
