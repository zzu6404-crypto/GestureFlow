package com.gestureflow

/**
 * One place for every broadcast action, extra key and default value.
 * The service, the control app and external triggers (Tasker, Samsung Routines, ...) all use these names.
 */
object GestureContract {
    const val ACTION_COMMAND = "com.gestureflow.action.COMMAND"
    const val ACTION_STATE = "com.gestureflow.action.STATE"

    const val ACTION_TOGGLE_AUTO_SCROLL = "com.gestureflow.action.TOGGLE_AUTO_SCROLL"

    const val EXTRA_COMMAND = "com.gestureflow.extra.COMMAND"
    const val EXTRA_AUTO_SCROLL_ON = "com.gestureflow.extra.AUTO_SCROLL_ON"
    const val EXTRA_SERVICE_ON = "com.gestureflow.extra.SERVICE_ON"

    // Commands.
    const val CMD_SCROLL_DOWN = "SCROLL_DOWN"
    const val CMD_SCROLL_UP = "SCROLL_UP"
    const val CMD_DOUBLE_TAP_LIKE = "DOUBLE_TAP_LIKE"
    const val CMD_CLICK = "CLICK"
    const val CMD_AUTO_SCROLL_ON = "AUTO_SCROLL_ON"
    const val CMD_AUTO_SCROLL_OFF = "AUTO_SCROLL_OFF"
    const val CMD_AUTO_SCROLL_TOGGLE = "AUTO_SCROLL_TOGGLE"
    const val CMD_STOP = "STOP"

    /** Deep link that Samsung Routines / RegiStar and Tasker can open to run one action. */
    const val DEEP_LINK_SCHEME = "gestureflow"
    const val DEEP_LINK_HOST = "action"

    // Tunables with their defaults.
    const val DEFAULT_SCROLL_DURATION_MS = 320
    const val DEFAULT_JITTER_PERCENT = 12
    const val DEFAULT_AUTO_INTERVAL_MS = 2500L
    const val DEFAULT_LIKE_EVERY_N_SCROLLS = 0

    const val MIN_DURATION_MS = 80
    const val MAX_DURATION_MS = 2000
    const val MAX_JITTER_PERCENT = 40

    const val MIN_AUTO_INTERVAL_MS = 800L
    const val MAX_AUTO_INTERVAL_MS = 30_000L

    // Screen position of the like tap, as a fraction of the screen size.
    const val LIKE_X_FRACTION = 0.5f
    const val LIKE_Y_FRACTION = 0.5f
}
