package com.phairplay.service

import com.phairplay.service.CastScreenGate.Action
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests when an incoming video session may bring Hearth to the front. */
class CastScreenGateTest {

    @Test
    fun `background video opens the screen once per session`() {
        val gate = CastScreenGate()
        assertEquals(Action.OPEN, gate.onVideoStarting(uiVisible = false, mayOpen = true))
        // A rebuffer or the switch from mirroring to direct video, after the user pressed Home.
        assertEquals(Action.NONE, gate.onVideoStarting(uiVisible = false, mayOpen = true))

        gate.onSessionEnded()
        assertEquals(Action.OPEN, gate.onVideoStarting(uiVisible = false, mayOpen = true))
    }

    @Test
    fun `leaving a session that started on screen does not pull the user back`() {
        val gate = CastScreenGate()
        assertEquals(Action.NONE, gate.onVideoStarting(uiVisible = true, mayOpen = true))
        assertEquals(Action.NONE, gate.onVideoStarting(uiVisible = false, mayOpen = true))
    }

    @Test
    fun `a missing permission is reported once per session`() {
        val gate = CastScreenGate()
        assertEquals(Action.NEEDS_PERMISSION, gate.onVideoStarting(uiVisible = false, mayOpen = false))
        assertEquals(Action.NONE, gate.onVideoStarting(uiVisible = false, mayOpen = false))
    }
}
