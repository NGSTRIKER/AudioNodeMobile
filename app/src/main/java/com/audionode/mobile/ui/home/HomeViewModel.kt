package com.audionode.mobile.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.audionode.mobile.core.model.ConnectionState
import com.audionode.mobile.settings.SettingsRepository
import com.audionode.mobile.stream.StreamingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val serverIp: String = "",
    val port: Int = 0,
    val latency: String = "N/A" // Placeholder
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val streamingManager: StreamingManager,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        streamingManager.connectionState,
        settingsRepository.settings
    ) { connectionState, settings ->
        HomeUiState(
            connectionState = connectionState,
            serverIp = settings.serverIp,
            port = settings.port
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun startStreaming() {
        streamingManager.startStreaming()
    }

    fun stopStreaming() {
        streamingManager.stopStreaming()
    }
}
