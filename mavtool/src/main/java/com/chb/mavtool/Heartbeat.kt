package com.chb.mavtool

import java.nio.ByteBuffer
import java.nio.ByteOrder

data class Heartbeat(
    val type: Int,
    val autopilot: Int,
    val baseMode: Int,
    val customMode: Long,
    val systemStatus: Int,
    val mavlinkVersion: Int
)

fun decodeHeartbeat(payload: ByteArray): Heartbeat {
    val b = ByteBuffer.wrap(payload.copyOf(9)).order(ByteOrder.LITTLE_ENDIAN)
    fun u8(i: Int) = b.get(i).toInt() and 0xFF
    return Heartbeat(
        type = u8(4),
        autopilot = u8(5),
        baseMode = u8(6),
        customMode = b.getInt(0).toLong() and 0xFFFFFFFFL,   // uint32
        systemStatus = u8(7),
        mavlinkVersion = u8(8),
    )
}
