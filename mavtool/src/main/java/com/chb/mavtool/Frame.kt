package com.chb.mavtool

data class Frame(
    val seq: Int,
    val sysId: Int,
    val compId: Int,
    val msgId: Int,
    val payload: ByteArray
) {
    override fun toString(): String {
        return "seq = $seq, sysId = $sysId, compId = $compId, msgId = $msgId, payload size = ${payload.size}"
    }
}

fun findFrames(
    buf: ByteArray,
    length: Int,
    crcExtra: Map<Int, Int>,
    counts: MutableMap<Verdict, Int>,
): List<Frame> {
    fun u8(i: Int) = buf[i].toInt() and 0xFF
    val frames = mutableListOf<Frame>()
    var i = 0
    while (i < length) {
        if (u8(i) != 0xFD) { i++; continue }
        val verdict = check(buf, i, length, crcExtra)
        counts.merge(verdict, 1, Int::plus)
        if (verdict != Verdict.OK) { i++; continue }   // len can't be trusted
        val len = u8(i + 1)
        val signature = if ((u8(i + 2) and 0x01) != 0) 13 else 0
        val msgId = u8(i + 7) or (u8(i + 8) shl 8) or (u8(i + 9) shl 16)
        frames += Frame(
            u8(i + 4), u8(i + 5), u8(i + 6), msgId,
            buf.copyOfRange(i + 10, i + 10 + len)
        )
        i += 12 + len + signature
    }
    return frames
}