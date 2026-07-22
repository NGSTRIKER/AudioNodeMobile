package com.audionode.mobile.protocol

object PacketBuilder {
    fun buildPacket(type: PacketType, payload: ByteArray): ByteArray {
        val packet = ByteArray(1 + payload.size)
        packet[0] = type.value
        System.arraycopy(payload, 0, packet, 1, payload.size)
        return packet
    }
}
