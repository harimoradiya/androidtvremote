package com.hari.androidtvremote.magic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MagicMotionMapperTest {
    @Test
    fun mapsRelativeYawAndPitchToScreenDirections() {
        val mapper = MagicMotionMapper(smoothing = 1f)
        mapper.update(170f, 0f, 0L)

        assertEquals(MagicDirection.RIGHT, mapper.update(-178f, 0f, 200L))
        mapper.calibrate()
        mapper.update(0f, 0f, 400L)
        assertEquals(MagicDirection.UP, mapper.update(0f, 20f, 600L))
        mapper.calibrate()
        mapper.update(0f, 0f, 800L)
        assertEquals(MagicDirection.LEFT, mapper.update(-20f, 0f, 1000L))
        mapper.calibrate()
        mapper.update(0f, 0f, 1200L)
        assertEquals(MagicDirection.DOWN, mapper.update(0f, -20f, 1400L))
    }

    @Test
    fun neutralAndDeadZoneDoNotEmitCommands() {
        val mapper = MagicMotionMapper(smoothing = 1f)
        assertNull(mapper.update(0f, 0f, 0L))
        assertNull(mapper.update(4f, 2f, 200L))
    }

    @Test
    fun smoothsMotionBeforeCrossingActivationThreshold() {
        val mapper = MagicMotionMapper(smoothing = 0.25f)
        mapper.update(0f, 0f, 0L)

        assertNull(mapper.update(0f, 20f, 200L))
        assertNull(mapper.update(0f, 20f, 400L))
        assertNull(mapper.update(0f, 20f, 600L))
        assertEquals(MagicDirection.UP, mapper.update(0f, 20f, 800L))
    }

    @Test
    fun sensitivityScalesRelativeMotion() {
        val mapper = MagicMotionMapper(sensitivity = 2f, smoothing = 1f)
        mapper.update(0f, 0f, 0L)
        assertEquals(MagicDirection.RIGHT, mapper.update(7f, 0f, 200L))
    }

    @Test
    fun configurableDeadZoneChangesMotionThreshold() {
        val lowDeadZone = MagicMotionMapper(deadZoneDegrees = 2f, smoothing = 1f)
        lowDeadZone.update(0f, 0f, 0L)
        assertEquals(MagicDirection.UP, lowDeadZone.update(0f, 10f, 200L))

        val highDeadZone = MagicMotionMapper(deadZoneDegrees = 10f, smoothing = 1f)
        highDeadZone.update(0f, 0f, 0L)
        assertNull(highDeadZone.update(0f, 10f, 200L))
        assertEquals(MagicDirection.UP, highDeadZone.update(0f, 18f, 400L))
    }

    @Test
    fun cursorModeEmitsRelativeMotionAndRateLimitsUpdates() {
        val mapper = MagicMotionMapper(smoothing = 1f)
        assertNull(mapper.updateCursor(0f, 0f, 0L))
        assertNull(mapper.updateCursor(0f, 0f, 1L))

        assertEquals(CursorMotion(80f, -40f), mapper.updateCursor(10f, 5f, 41L))
        assertNull(mapper.updateCursor(12f, 5f, 60L))
        assertEquals(CursorMotion(32f, 0f), mapper.updateCursor(14f, 5f, 81L))
    }

    @Test
    fun cursorModeCapsIndividualMovementCommands() {
        val mapper = MagicMotionMapper(smoothing = 1f)
        mapper.updateCursor(0f, 0f, 0L)
        mapper.updateCursor(0f, 0f, 1L)

        assertEquals(CursorMotion(120f, 120f), mapper.updateCursor(30f, -40f, 41L))
        assertEquals(CursorMotion(120f, 120f), mapper.updateCursor(30f, -40f, 81L))
    }

    @Test
    fun controllerRoutesVirtualCursorModeToCursorCallback() {
        val source = FakeOrientationSource(isAvailable = true)
        var cursorMotion: CursorMotion? = null
        var dpadCommand: MagicDirection? = null
        val controller = MagicMotionController(
            sensorSource = source,
            controlMode = MagicControlMode.VIRTUAL_CURSOR,
            onCursorMotion = { cursorMotion = it },
            onDirection = { dpadCommand = it }
        )
        assertTrue(controller.start())
        source.emit(0f, 0f, 0L)
        source.emit(10f, 0f, 41L)
        source.emit(20f, 0f, 81L)

        assertEquals(CursorMotion(80f, 0f), cursorMotion)
        assertNull(dpadCommand)
    }

    @Test
    fun limitsRepeatedCommandsToConfiguredInterval() {
        val mapper = MagicMotionMapper(smoothing = 1f)
        mapper.update(0f, 0f, 0L)

        assertEquals(MagicDirection.RIGHT, mapper.update(20f, 0f, 10L))
        assertNull(mapper.update(20f, 0f, 100L))
        assertEquals(MagicDirection.RIGHT, mapper.update(20f, 0f, 190L))
        assertEquals(MagicDirection.RIGHT, mapper.update(20f, 0f, 370L))
    }

    @Test
    fun noSensorAndStopReleaseSensorListener() {
        val missingSensor = FakeOrientationSource(isAvailable = false)
        val unavailableController = MagicMotionController(missingSensor) {}
        assertFalse(unavailableController.start())
        assertFalse(unavailableController.isListening)
        assertEquals(0, missingSensor.startCount)

        val source = FakeOrientationSource(isAvailable = true)
        val controller = MagicMotionController(source) {}
        assertTrue(controller.start())
        assertTrue(controller.isListening)
        controller.stop()
        assertFalse(controller.isListening)
        assertEquals(1, source.stopCount)
        controller.stop()
        assertEquals(1, source.stopCount)
    }

    private class FakeOrientationSource(
        override val isAvailable: Boolean
    ) : OrientationSensorSource {
        var startCount = 0
        var stopCount = 0
        private var listener: OrientationListener? = null

        override fun start(listener: OrientationListener): Boolean {
            startCount++
            this.listener = listener
            return isAvailable
        }

        override fun stop() {
            stopCount++
            listener = null
        }

        fun emit(yaw: Float, pitch: Float, timestamp: Long) {
            listener?.onOrientation(yaw, pitch, timestamp)
        }
    }
}
