package com.audionode.mobile.stream

import com.audionode.mobile.core.model.ConnectionState
import kotlinx.coroutines.flow.StateFlow

interface StreamingManager {
    val connectionState: StateFlow<ConnectionState>
    fun startStreaming()
    fun stopStreaming()
}
