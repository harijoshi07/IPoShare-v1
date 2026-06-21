package com.example.iposhare_v1.domain.connectivity

import kotlinx.coroutines.flow.StateFlow

interface ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>

    fun hasValidatedInternet(): Boolean
}
