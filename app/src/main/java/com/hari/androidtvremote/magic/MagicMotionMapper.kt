// New in the anonymousik/androidtvremote-magicmod fork.
package com.hari.androidtvremote.magic

import kotlin.math.abs

enum class MagicDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

data class CursorMotion(val dx: Float, val dy: Float)

class MagicMotionMapper(
    sensitivity: Float = DEFAULT_SENSITIVITY,
    deadZoneDegrees: Float = DEFAULT_DEAD_ZONE_DEGREES,
    private val smoothing: Float = SMOOTHING,
    private val minimumCommandIntervalMs: Long = MINIMUM_COMMAND_INTERVAL_MS
) {
    var sensitivity: Float = sensitivity.coerceIn(MIN_SENSITIVITY, MAX_SENSITIVITY)
        set(value) {
            field = value.coerceIn(MIN_SENSITIVITY, MAX_SENSITIVITY)
        }

    var deadZoneDegrees: Float = deadZoneDegrees.coerceIn(MIN_DEAD_ZONE_DEGREES, MAX_DEAD_ZONE_DEGREES)
        set(value) {
            field = value.coerceIn(MIN_DEAD_ZONE_DEGREES, MAX_DEAD_ZONE_DEGREES)
        }

    private var neutralYaw: Float? = null
    private var neutralPitch: Float? = null
    private var filteredYaw = 0f
    private var filteredPitch = 0f
    private var activeDirection: MagicDirection? = null
    private var lastCommandAtMs: Long? = null
    private var cursorReferenceYaw: Float? = null
    private var cursorReferencePitch: Float? = null
    private var pendingCursorX = 0f
    private var pendingCursorY = 0f
    private var lastCursorCommandAtMs: Long? = null

    fun calibrate() {
        neutralYaw = null
        neutralPitch = null
        filteredYaw = 0f
        filteredPitch = 0f
        activeDirection = null
        cursorReferenceYaw = null
        cursorReferencePitch = null
        pendingCursorX = 0f
        pendingCursorY = 0f
    }

    fun reset() {
        calibrate()
        lastCommandAtMs = null
        lastCursorCommandAtMs = null
    }

    fun update(yawDegrees: Float, pitchDegrees: Float, timestampMs: Long): MagicDirection? {
        if (!updateOrientation(yawDegrees, pitchDegrees)) return null

        val targetDirection = directionFor(filteredYaw, filteredPitch)
        if (targetDirection == null) {
            activeDirection = null
            return null
        }

        val previous = activeDirection
        val currentMagnitude = previous?.let { magnitudeFor(it, filteredYaw, filteredPitch) } ?: 0f
        val targetMagnitude = magnitudeFor(targetDirection, filteredYaw, filteredPitch)
        val selectedDirection = when {
            previous == null -> targetDirection.takeIf { targetMagnitude >= activationThreshold }
            targetDirection == previous && currentMagnitude >= releaseThreshold -> previous
            targetMagnitude >= activationThreshold &&
                    (currentMagnitude < releaseThreshold || targetMagnitude > currentMagnitude + DIRECTION_SWITCH_MARGIN_DEGREES) ->
                targetDirection
            else -> null
        }

        if (selectedDirection == null) {
            activeDirection = null
            return null
        }
        activeDirection = selectedDirection

        val lastCommandAt = lastCommandAtMs
        if (lastCommandAt != null && timestampMs - lastCommandAt < minimumCommandIntervalMs) {
            return null
        }
        lastCommandAtMs = timestampMs
        return selectedDirection
    }

    fun updateCursor(
        yawDegrees: Float,
        pitchDegrees: Float,
        timestampMs: Long
    ): CursorMotion? {
        if (!updateOrientation(yawDegrees, pitchDegrees)) return null

        val previousYaw = cursorReferenceYaw
        val previousPitch = cursorReferencePitch
        if (previousYaw == null || previousPitch == null) {
            cursorReferenceYaw = filteredYaw
            cursorReferencePitch = filteredPitch
            return null
        }

        if (maxOf(abs(filteredYaw), abs(filteredPitch)) < deadZoneDegrees) {
            cursorReferenceYaw = filteredYaw
            cursorReferencePitch = filteredPitch
            pendingCursorX = 0f
            pendingCursorY = 0f
            return null
        }

        pendingCursorX += (filteredYaw - previousYaw) * CURSOR_PIXELS_PER_DEGREE
        pendingCursorY -= (filteredPitch - previousPitch) * CURSOR_PIXELS_PER_DEGREE
        cursorReferenceYaw = filteredYaw
        cursorReferencePitch = filteredPitch

        val lastCursorCommandAt = lastCursorCommandAtMs
        if (lastCursorCommandAt != null &&
            timestampMs - lastCursorCommandAt < MINIMUM_CURSOR_COMMAND_INTERVAL_MS
        ) {
            return null
        }

        val dx = pendingCursorX.coerceIn(-MAX_CURSOR_STEP_PIXELS, MAX_CURSOR_STEP_PIXELS)
        val dy = pendingCursorY.coerceIn(-MAX_CURSOR_STEP_PIXELS, MAX_CURSOR_STEP_PIXELS)
        if (dx == 0f && dy == 0f) return null

        pendingCursorX -= dx
        pendingCursorY -= dy
        lastCursorCommandAtMs = timestampMs
        return CursorMotion(dx, dy)
    }

    private fun updateOrientation(yawDegrees: Float, pitchDegrees: Float): Boolean {
        val baselineYaw = neutralYaw
        val baselinePitch = neutralPitch
        if (baselineYaw == null || baselinePitch == null) {
            neutralYaw = yawDegrees
            neutralPitch = pitchDegrees
            return false
        }

        val relativeYaw = normalizeAngle(yawDegrees - baselineYaw) * sensitivity
        val relativePitch = normalizeAngle(pitchDegrees - baselinePitch) * sensitivity
        filteredYaw += (relativeYaw - filteredYaw) * smoothing
        filteredPitch += (relativePitch - filteredPitch) * smoothing
        return true
    }

    private fun directionFor(yaw: Float, pitch: Float): MagicDirection? {
        if (maxOf(abs(yaw), abs(pitch)) < deadZoneDegrees) return null
        return if (abs(yaw) > abs(pitch)) {
            if (yaw > 0f) MagicDirection.RIGHT else MagicDirection.LEFT
        } else {
            if (pitch > 0f) MagicDirection.UP else MagicDirection.DOWN
        }
    }

    private fun magnitudeFor(direction: MagicDirection, yaw: Float, pitch: Float): Float =
        when (direction) {
            MagicDirection.UP -> pitch
            MagicDirection.DOWN -> -pitch
            MagicDirection.LEFT -> -yaw
            MagicDirection.RIGHT -> yaw
        }

    private val activationThreshold: Float
        get() = deadZoneDegrees + ACTIVATION_MARGIN_DEGREES

    private val releaseThreshold: Float
        get() = deadZoneDegrees + RELEASE_MARGIN_DEGREES

    private fun normalizeAngle(angle: Float): Float {
        var normalized = angle % 360f
        if (normalized > 180f) normalized -= 360f
        if (normalized < -180f) normalized += 360f
        return normalized
    }

    companion object {
        const val DEFAULT_SENSITIVITY = 1f
        const val MIN_SENSITIVITY = 0.5f
        const val MAX_SENSITIVITY = 2f
        const val DEFAULT_DEAD_ZONE_DEGREES = 5f
        const val MIN_DEAD_ZONE_DEGREES = 2f
        const val MAX_DEAD_ZONE_DEGREES = 10f
        private const val ACTIVATION_MARGIN_DEGREES = 7f
        private const val RELEASE_MARGIN_DEGREES = 2f
        private const val SMOOTHING = 0.35f
        private const val DIRECTION_SWITCH_MARGIN_DEGREES = 6f
        private const val MINIMUM_COMMAND_INTERVAL_MS = 180L
        private const val MINIMUM_CURSOR_COMMAND_INTERVAL_MS = 40L
        private const val CURSOR_PIXELS_PER_DEGREE = 8f
        private const val MAX_CURSOR_STEP_PIXELS = 120f
    }
}
