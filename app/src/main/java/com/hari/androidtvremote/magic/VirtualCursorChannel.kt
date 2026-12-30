// New in the anonymousik/androidtvremote-magicmod fork.
package com.hari.androidtvremote.magic

import com.connectsdk.service.capability.MouseControl

class VirtualCursorChannel {
    private var connectedMouseControl: MouseControl? = null

    fun connect(mouseControl: MouseControl) {
        if (connectedMouseControl === mouseControl) return

        disconnect()
        connectedMouseControl = mouseControl
        mouseControl.connectMouse()
    }

    fun disconnect() {
        val mouseControl = connectedMouseControl ?: return
        connectedMouseControl = null
        mouseControl.disconnectMouse()
    }
}
