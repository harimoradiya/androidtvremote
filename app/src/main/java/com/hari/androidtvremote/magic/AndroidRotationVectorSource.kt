// New in the anonymousik/androidtvremote-magicmod fork.
package com.hari.androidtvremote.magic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import kotlin.math.PI

class AndroidRotationVectorSource(context: Context) : OrientationSensorSource {
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val windowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val rotationVectorSensor =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private var orientationListener: OrientationListener? = null

    override val isAvailable: Boolean
        get() = rotationVectorSensor != null

    private val sensorListener = object : SensorEventListener {
        private val rotationMatrix = FloatArray(9)
        private val screenRotationMatrix = FloatArray(9)
        private val orientation = FloatArray(3)

        override fun onSensorChanged(event: SensorEvent) {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val (axisX, axisY) = screenAxes(windowManager.defaultDisplay.rotation)
            SensorManager.remapCoordinateSystem(
                rotationMatrix,
                axisX,
                axisY,
                screenRotationMatrix
            )
            SensorManager.getOrientation(screenRotationMatrix, orientation)
            orientationListener?.onOrientation(
                (orientation[0] * RADIANS_TO_DEGREES).toFloat(),
                (orientation[1] * RADIANS_TO_DEGREES).toFloat(),
                event.timestamp / NANOS_PER_MILLI
            )
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    override fun start(listener: OrientationListener): Boolean {
        val sensor = rotationVectorSensor ?: return false
        orientationListener = listener
        val registered = sensorManager.registerListener(
            sensorListener,
            sensor,
            SensorManager.SENSOR_DELAY_GAME
        )
        if (!registered) orientationListener = null
        return registered
    }

    override fun stop() {
        sensorManager.unregisterListener(sensorListener)
        orientationListener = null
    }

    private fun screenAxes(rotation: Int): Pair<Int, Int> = when (rotation) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
    }

    companion object {
        private const val NANOS_PER_MILLI = 1_000_000L
        private const val RADIANS_TO_DEGREES = 180.0 / PI
    }
}
