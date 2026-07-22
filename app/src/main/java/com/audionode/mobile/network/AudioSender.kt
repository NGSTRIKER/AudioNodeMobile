package com.audionode.mobile.network

interface AudioSender {
    suspend fun send(data: ByteArray, ip: String, port: Int)
    fun close()
}
