package com.phairplay.service

/**
 * CastScreenGate — decides whether a starting video session should bring Hearth to the front.
 *
 * WHY: the picture needs MainActivity's Surface. When a sender starts mirroring while the TV shows
 * its home screen there is no Surface, so only sound plays, and opening Hearth later stays black
 * until the sender's next keyframe.
 *
 * It answers at most once per session: somebody who presses Home during a cast must not be pulled
 * back by a rebuffer, a playlist item or the switch from mirroring to direct video.
 *
 * Example:
 *   when (gate.onVideoStarting(uiVisible = false, mayOpen = true)) {
 *       CastScreenGate.Action.OPEN -> startActivity(...)
 *       else -> Unit
 *   }
 *   gate.onSessionEnded()
 */
internal class CastScreenGate {

    enum class Action { NONE, OPEN, NEEDS_PERMISSION }

    private var handled = false

    /**
     * @param uiVisible MainActivity is started, so its Surface exists or is about to.
     * @param mayOpen Android allows this app to start an Activity from the background.
     */
    @Synchronized
    fun onVideoStarting(uiVisible: Boolean, mayOpen: Boolean): Action {
        if (handled) return Action.NONE
        handled = true
        return when {
            uiVisible -> Action.NONE
            mayOpen -> Action.OPEN
            else -> Action.NEEDS_PERMISSION
        }
    }

    /** The next video session may open the screen again. */
    @Synchronized
    fun onSessionEnded() {
        handled = false
    }
}
