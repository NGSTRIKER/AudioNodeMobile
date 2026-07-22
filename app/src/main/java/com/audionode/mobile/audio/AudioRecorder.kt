package com.audionode.mobile.audio

import android.annotation.SuppressLint
import android.media.AudioRecord
import android.media.MediaRecorder
import com.audionode.mobile.core.config.AudioConfig
import com.audionode.mobile.core.util.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AudioRecorder @Inject constructor() {
    private var audioRecord: AudioRecord? = null
    private val bufferSize = AudioRecord.getMinBufferSize(
        AudioConfig.SAMPLE_RATE,
        AudioConfig.CHANNEL_CONFIG,
        AudioConfig.AUDIO_FORMAT
    ) * AudioConfig.BUFFER_SIZE_FACTOR

    @SuppressLint("MissingPermission")
    suspend fun startRecording(onDataAvailable: (ByteArray) -> Unit) = withContext(Dispatchers.IO) {
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                AudioConfig.SAMPLE_RATE,
                AudioConfig.CHANNEL_CONFIG,
                AudioConfig.AUDIO_FORMAT,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                AppLogger.e("AudioRecord failed to initialize")
                return@withContext
            }

            audioRecord?.startRecording()
            AppLogger.i("Recording started")

            val buffer = ByteArray(bufferSize)
            while (currentCoroutineContext().isActive && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: -1
                if (read > 0) {
                    onDataAvailable(buffer.copyOf(read))
                }
            }
        } catch (e: Exception) {
            AppLogger.e("Error during recording", e)
        } finally {
            stopRecording()
        }
    }

    fun stopRecording() {
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
            AppLogger.i("Recording stopped")
        } catch (e: Exception) {
            AppLogger.e("Error stopping recording", e)
        }
    }
}
