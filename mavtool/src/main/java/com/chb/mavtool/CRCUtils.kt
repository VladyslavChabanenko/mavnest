package com.chb.mavtool

import java.io.File

enum class Verdict { OK, BAD_CRC, UNKNOWN_ID, UNKNOWN_FLAGS, TRUNCATED }

/** buf[at] is a 0xFD byte. */
fun check(buf: ByteArray, at: Int, length: Int, crcExtra: Map<Int, Int>): Verdict {
    fun u(i: Int) = buf[at + i].toInt() and 0xFF
    val left = length - at
    if (left < 12 || left < 12 + u(1)) return Verdict.TRUNCATED
    if ((u(2) and 0x01.inv()) != 0) return Verdict.UNKNOWN_FLAGS   // 0x01 = signed
    val len = u(1)
    val msgId = u(7) or (u(8) shl 8) or (u(9) shl 16)
    val extra = crcExtra[msgId] ?: return Verdict.UNKNOWN_ID
    val computed = crcAccumulate(extra, crc16(buf, at + 1, at + 10 + len))
    val received = u(10 + len) or (u(11 + len) shl 8)              // low byte first
    return if (computed == received) Verdict.OK else Verdict.BAD_CRC
}

/** CRC-16/MCRF4XX, one byte. Port of crc_accumulate(). */
fun crcAccumulate(byte: Int, crc: Int): Int {
    var tmp = (byte xor crc) and 0xFF
    tmp = (tmp xor (tmp shl 4)) and 0xFF          // C keeps tmp in a uint8_t
    return ((crc ushr 8) xor (tmp shl 8) xor (tmp shl 3) xor (tmp ushr 4)) and 0xFFFF
}

/** CRC over buf[from, until). */
fun crc16(buf: ByteArray, from: Int = 0, until: Int = buf.size): Int {
    var crc = 0xFFFF
    for (i in from until until) crc = crcAccumulate(buf[i].toInt(), crc)
    return crc
}

fun loadCrcExtra(): Map<Int, Int> =
    checkNotNull(Verdict::class.java.getResourceAsStream("/crc_extra.csv")) { "crc_extra.csv is not in resources" }
        .bufferedReader()
        .useLines { lines ->
            lines.associate { line ->
                val (id, extra) = line.split(",")
                id.toInt() to extra.toInt()
            }
        }