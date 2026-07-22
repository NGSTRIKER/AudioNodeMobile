package com.audionode.mobile.protocol

enum class PacketType(val value: Byte) {
    HELLO(1),
    AUDIO(2)
}