package com.audionode.mobile.stream

import com.audionode.mobile.audio.AudioRecorder
import com.audionode.mobile.core.model.ConnectionState
import com.audionode.mobile.core.util.AppLogger
import com.audionode.mobile.network.AudioSender
import com.audionode.mobile.protocol.PacketBuilder
import com.audionode.mobile.protocol.PacketType
import com.audionode.mobile.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultStreamingManager @Inject constructor(
    private val audioRecorder: AudioRecorder,
    private val audioSender: AudioSender,
    private val settingsRepository: SettingsRepository
) : StreamingManager {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var streamingJob: Job? = null
    private val packetChannel = Channel<ByteArray>(Channel.BUFFERED)

    override fun startStreaming() {
        if (streamingJob?.isActive == true) return

        streamingJob = serviceScope.launch {
            try {
                _connectionState.value = ConnectionState.Connecting
                val settings = settingsRepository.settings.first()
                
                // Start sender loop
                val senderJob = launch {
                    for (packet in packetChannel) {
                        audioSender.send(packet, settings.serverIp, settings.port)
                    }
                }

                _connectionState.value = ConnectionState.Connected
                AppLogger.i("Starting stream to ${settings.serverIp}:${settings.port}")

                audioRecorder.startRecording { pcmData ->
                    val packet = PacketBuilder.buildPacket(PacketType.AUDIO, pcmData)
                    packetChannel.trySend(packet)
                }
                
                senderJob.cancel()
            } catch (e: Exception) {
                AppLogger.e("Streaming failed", e)
                _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
            } finally {
                _connectionState.value = ConnectionState.Disconnected
            }
        }
    }

    override fun stopStreaming() {
        streamingJob?.cancel()
        audioRecorder.stopRecording()
        audioSender.close()
        _connectionState.value = ConnectionState.Disconnected
    }
}
