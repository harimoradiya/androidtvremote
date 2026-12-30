// New in the anonymousik/androidtvremote-magicmod fork.
package com.hari.androidtvremote.magic

fun interface OrientationListener {
    fun onOrientation(yawDegrees: Float, pitchDegrees: Float, timestampMs: Long)
}

enum class MagicControlMode {
    D_PAD,
    VIRTUAL_CURSOR
}

interface OrientationSensorSource {
    val isAvailable: Boolean
    fun start(listener: OrientationListener): Boolean
    fun stop()
}

class MagicMotionController(
    private val sensorSource: OrientationSensorSource,
    sensitivity: Float = MagicMotionMapper.DEFAULT_SENSITIVITY,
    deadZoneDegrees: Float = MagicMotionMapper.DEFAULT_DEAD_ZONE_DEGREES,
    controlMode: MagicControlMode = MagicControlMode.D_PAD,
    private val onCursorMotion: (CursorMotion) -> Unit = {},
    private val onDirection: (MagicDirection) -> Unit
) {
    private val mapper = MagicMotionMapper(sensitivity, deadZoneDegrees)
    private var listening = false
    private var currentControlMode = controlMode

    val isAvailable: Boolean
        get() = sensorSource.isAvailable

    val isListening: Boolean
        get() = listening

    fun setSensitivity(value: Float) {
        mapper.sensitivity = value
    }

    fun setDeadZone(value: Float) {
        mapper.deadZoneDegrees = value
    }

    fun setControlMode(mode: MagicControlMode) {
        if (currentControlMode == mode) return
        currentControlMode = mode
        mapper.calibrate()
    }

    fun calibrate() {
        mapper.calibrate()
    }

    fun start(): Boolean {
        if (!isAvailable) return false
        if (listening) return true

        mapper.reset()
        listening = sensorSource.start { yaw, pitch, timestamp ->
            when (currentControlMode) {
                MagicControlMode.D_PAD ->
                    mapper.update(yaw, pitch, timestamp)?.let(onDirection)
                MagicControlMode.VIRTUAL_CURSOR ->
                    mapper.updateCursor(yaw, pitch, timestamp)?.let(onCursorMotion)
            }
        }
        if (!listening) mapper.reset()
        return listening
    }

    fun stop() {
        if (listening) {
            sensorSource.stop()
            listening = false
        }
        mapper.reset()
    }
}
