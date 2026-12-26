package com.chb.mavtool

import java.net.DatagramPacket
import java.net.DatagramSocket

fun main() {
    val crcExtra = loadCrcExtra()
    val counts = mutableMapOf<Verdict, Int>()
    val socket = DatagramSocket(14551)      // all interfaces, not only localhost
    val buf = ByteArray(2048)               // a larger datagram would be cut silently
    println("Listening on UDP ${socket.localSocketAddress}")
    while (true) {
        val packet = DatagramPacket(buf, buf.size)
        socket.receive(packet)              // blocks this thread
        for (frame in findFrames(buf, packet.length, crcExtra, counts)) {
            if (frame.msgId != 0) continue
            val hb = decodeHeartbeat(frame.payload)
            if (hb.autopilot != AUTOPILOT_ARDUPILOT) continue   // a GCS or gimbal
            val mode = modeName(hb.autopilot, hb.type, hb.baseMode, hb.customMode)
            val armed = if (isArmed(hb.baseMode)) "ARMED" else "DISARMED"
            println("sys=${frame.sysId} ${typeName(hb.type)} $mode $armed $counts")
        }
    }
}
