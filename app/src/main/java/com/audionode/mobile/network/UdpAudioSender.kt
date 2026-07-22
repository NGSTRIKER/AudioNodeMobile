package com.audionode.mobile.network

import com.audionode.mobile.core.util.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import javax.inject.Inject

class UdpAudioSender @Inject constructor() : AudioSender {
    private var socket: DatagramSocket? = null

    override suspend fun send(data: ByteArray, ip: String, port: Int): Unit = withContext(Dispatchers.IO) {
        try {
            if (socket == null) {
                socket = DatagramSocket()
            }
            val address = InetAddress.getByName(ip)
            val packet = DatagramPacket(data, data.size, address, port)
            socket?.send(packet)
        } catch (e: Exception) {
            AppLogger.e("Failed to send UDP packet", e)
        }
    }

    override fun close() {
        socket?.close()
        socket = null
    }
}
