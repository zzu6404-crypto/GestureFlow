package com.gestureflow

import android.content.Context
import androidx.core.content.edit

/** User settings, stored in one SharedPreferences file. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("gestureflow", Context.MODE_PRIVATE)

    var scrollDurationMs: Int
        get() = sp.getInt("scroll_duration", GestureContract.DEFAULT_SCROLL_DURATION_MS)
        set(value) = sp.edit { putInt("scroll_duration", value) }

    /** Random variation in percent, applied to duration and to start/end coordinates. */
    var jitterPercent: Int
        get() = sp.getInt("jitter", GestureContract.DEFAULT_JITTER_PERCENT)
        set(value) = sp.edit { putInt("jitter", value) }

    var autoIntervalMs: Long
        get() = sp.getLong("auto_interval", GestureContract.DEFAULT_AUTO_INTERVAL_MS)
        set(value) = sp.edit { putLong("auto_interval", value) }

    var autoJitterPercent: Int
        get() = sp.getInt("auto_jitter", GestureContract.DEFAULT_JITTER_PERCENT)
        set(value) = sp.edit { putInt("auto_jitter", value) }

    /** 0 = follow system, 1 = light, 2 = dark. */
    var nightMode: Int
        get() = sp.getInt("night_mode", 0)
        set(value) = sp.edit { putInt("night_mode", value) }

    /** 0 = never tap; otherwise every n-th scroll gesture also taps like. */
    var likeEveryNScrolls: Int
        get() = sp.getInt("like_every", GestureContract.DEFAULT_LIKE_EVERY_N_SCROLLS)
        set(value) = sp.edit { putInt("like_every", value) }
}
