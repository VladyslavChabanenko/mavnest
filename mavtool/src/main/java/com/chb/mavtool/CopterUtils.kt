package com.chb.mavtool

const val FLAG_CUSTOM_MODE_ENABLED = 0x01
const val FLAG_SAFETY_ARMED = 0x80

fun isArmed(baseMode: Int) = baseMode and FLAG_SAFETY_ARMED != 0

const val AUTOPILOT_ARDUPILOT = 3

// MAV_TYPEs that use the copter mode table
val COPTER_TYPES = setOf(2, 3, 4, 13, 14, 15, 29, 35)

fun typeName(type: Int) = when (type) {
    1 -> "Fixed wing"
    2 -> "Quadrotor"
    4 -> "Helicopter"
    10 -> "Ground rover"
    13 -> "Hexarotor"
    14 -> "Octorotor"
    15 -> "Tricopter"
    else -> "type $type"
}

val COPTER_MODES = mapOf(
    0L to "Stabilize", 1L to "Acro", 2L to "AltHold", 3L to "Auto", 4L to "Guided",
    5L to "Loiter", 6L to "RTL", 7L to "Circle", 9L to "Land", 11L to "Drift",
    13L to "Sport", 14L to "Flip", 15L to "AutoTune", 16L to "PosHold", 17L to "Brake",
    18L to "Throw", 19L to "Avoid_ADSB", 20L to "Guided_NoGPS", 21L to "Smart_RTL",
    22L to "FlowHold", 23L to "Follow", 24L to "ZigZag", 25L to "SystemID",
    26L to "Autorotate", 27L to "Auto RTL", 28L to "Turtle",
)

fun modeName(autopilot: Int, type: Int, baseMode: Int, customMode: Long): String = when {
    autopilot != AUTOPILOT_ARDUPILOT -> "n/a (autopilot $autopilot)"
    baseMode and FLAG_CUSTOM_MODE_ENABLED == 0 -> "n/a (no custom mode)"
    type !in COPTER_TYPES -> "n/a (type $type is not a copter)"
    else -> COPTER_MODES[customMode] ?: "Unknown($customMode)"
}
