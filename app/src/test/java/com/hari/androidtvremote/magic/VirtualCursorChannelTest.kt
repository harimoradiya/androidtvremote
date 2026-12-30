package com.hari.androidtvremote.magic

import android.graphics.PointF
import com.connectsdk.service.capability.CapabilityMethods.CapabilityPriorityLevel
import com.connectsdk.service.capability.MouseControl
import org.junit.Assert.assertEquals
import org.junit.Test

class VirtualCursorChannelTest {
    @Test
    fun replacingMouseControlClosesPreviousChannelFirst() {
        val calls = mutableListOf<String>()
        val first = RecordingMouseControl("first", calls)
        val second = RecordingMouseControl("second", calls)
        val channel = VirtualCursorChannel()

        channel.connect(first)
        channel.connect(second)
        channel.disconnect()
        channel.disconnect()

        assertEquals(
            listOf("first-connect", "first-disconnect", "second-connect", "second-disconnect"),
            calls
        )
    }

    private class RecordingMouseControl(
        private val name: String,
        private val calls: MutableList<String>
    ) : MouseControl {
        override fun getMouseControl(): MouseControl = this

        override fun getMouseControlCapabilityLevel(): CapabilityPriorityLevel =
            CapabilityPriorityLevel.NORMAL

        override fun connectMouse() {
            calls += "$name-connect"
        }

        override fun disconnectMouse() {
            calls += "$name-disconnect"
        }

        override fun click() = Unit

        override fun move(dx: Double, dy: Double) = Unit

        override fun move(distance: PointF) = Unit

        override fun scroll(dx: Double, dy: Double) = Unit

        override fun scroll(distance: PointF) = Unit
    }
}
