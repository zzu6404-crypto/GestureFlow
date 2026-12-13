package com.gestureflow

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.graphics.PointF
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.WindowManager
import kotlin.random.Random

/**
 * The gesture engine.
 *
 * It listens for [GestureContract.ACTION_COMMAND] broadcasts and runs swipe, tap and double-tap
 * gestures anywhere on the screen. It also runs the auto-scroll loop.
 */
class GestureControllerService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: Prefs

    private var autoScrollOn = false
    private var scrollCountSinceLike = 0

    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            if (!autoScrollOn) return
            scroll(down = true) {
                val every = prefs.likeEveryNScrolls
                if (every > 0) {
                    scrollCountSinceLike++
                    if (scrollCountSinceLike >= every) {
                        scrollCountSinceLike = 0
                        doubleTapLike()
                    }
                }
            }
            handler.postDelayed(this, nextAutoDelay())
        }
    }

    private fun nextAutoDelay(): Long {
        val base = prefs.autoIntervalMs
        val jitter = prefs.autoJitterPercent / 100f
        val factor = 1f + (Random.nextFloat() * 2f - 1f) * jitter
        return (base * factor).toLong().coerceAtLeast(300L)
    }

    private val commandReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val command = intent?.getStringExtra(GestureContract.EXTRA_COMMAND)
            if (!command.isNullOrBlank()) runCommand(command)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = Prefs(this)
        registerReceiver(commandReceiver, IntentFilter(GestureContract.ACTION_COMMAND), RECEIVER_EXPORTED)
        connected = true
        broadcastState()
        Log.i(TAG, "Service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        shutdown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        shutdown()
        super.onDestroy()
    }

    private fun shutdown() {
        stopAutoScroll()
        try {
            unregisterReceiver(commandReceiver)
        } catch (ignored: IllegalArgumentException) {
            // Receiver was not registered.
        }
        connected = false
        broadcastState()
    }

    // ---------------------------------------------------------------- commands

    fun runCommand(command: String) {
        when (command.uppercase()) {
            GestureContract.CMD_SCROLL_DOWN -> scroll(down = true)
            GestureContract.CMD_SCROLL_UP -> scroll(down = false)
            GestureContract.CMD_DOUBLE_TAP_LIKE -> doubleTapLike()
            GestureContract.CMD_CLICK -> clickCenter()
            GestureContract.CMD_AUTO_SCROLL_ON -> startAutoScroll()
            GestureContract.CMD_AUTO_SCROLL_OFF -> stopAutoScroll()
            GestureContract.CMD_AUTO_SCROLL_TOGGLE -> if (autoScrollOn) stopAutoScroll() else startAutoScroll()
            GestureContract.CMD_STOP -> stopAutoScroll()
            else -> Log.w(TAG, "Unknown command: $command")
        }
    }

    // ---------------------------------------------------------------- gestures

    /**
     * Swipes a little more than half of the screen, with random start/end points and duration,
     * so the movement does not look mechanical.
     */
    fun scroll(down: Boolean, onDone: (() -> Unit)? = null) {
        if (!connected) {
            onDone?.invoke()
            return
        }
        val screen = screenSize()
        if (screen == null) {
            onDone?.invoke()
            return
        }
        val w = screen.x
        val h = screen.y
        val jitter = prefs.jitterPercent / 100f

        // Vertical length of the swipe: 55–70 % of the screen height.
        val span = h * (0.55f + Random.nextFloat() * 0.15f)
        val centerY = h * (0.5f + random(-0.04f, 0.04f))
        val half = span / 2f

        val startY = if (down) centerY - half else centerY + half
        val endY = if (down) centerY + half else centerY - half

        val startX = w * (0.5f + random(-0.12f, 0.12f))
        val endX = startX + random(-0.03f, 0.03f)

        val start = jitterPoint(PointF(startX, startY), w, h, jitter)
        val end = jitterPoint(PointF(endX, endY), w, h, jitter)

        val baseDuration = prefs.scrollDurationMs.toLong()
        val durationFactor = 1.0 + random(-jitter, jitter).toDouble()
        val duration = (baseDuration * durationFactor)
            .toLong()
            .coerceIn(GestureContract.MIN_DURATION_MS.toLong(), GestureContract.MAX_DURATION_MS.toLong())

        val path = Path().apply {
            moveTo(start.x, start.y)
            lineTo(end.x, end.y)
        }
        dispatch(path, duration, onDone)
    }

    /** Two quick taps in the middle of the screen, like the Instagram double-tap like. */
    fun doubleTapLike(onDone: (() -> Unit)? = null) {
        val point = likePoint()
        if (point == null || !connected) {
            onDone?.invoke()
            return
        }
        tap(point) {
            handler.postDelayed({ tap(point) { onDone?.invoke() } }, DOUBLE_TAP_GAP_MS)
        }
    }

    fun clickCenter(onDone: (() -> Unit)? = null) {
        val screen = screenSize()
        if (screen == null || !connected) {
            onDone?.invoke()
            return
        }
        tap(PointF(screen.x * 0.5f, screen.y * 0.5f), onDone)
    }

    private fun tap(point: PointF, onDone: (() -> Unit)? = null) {
        val path = Path().apply { moveTo(point.x, point.y) }
        dispatch(path, TAP_DURATION_MS, onDone)
    }

    private fun dispatch(path: Path, durationMs: Long, onDone: (() -> Unit)?) {
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val ok = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                onDone?.invoke()
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                onDone?.invoke()
            }
        }, null)
        if (!ok) {
            Log.w(TAG, "Gesture was not dispatched")
            onDone?.invoke()
        }
    }

    // ---------------------------------------------------------------- auto scroll

    fun startAutoScroll() {
        if (autoScrollOn) return
        autoScrollOn = true
        scrollCountSinceLike = 0
        handler.removeCallbacks(autoScrollRunnable)
        handler.post(autoScrollRunnable)
        Log.i(TAG, "Auto-scroll on")
        broadcastState()
    }

    fun stopAutoScroll() {
        val wasOn = autoScrollOn
        autoScrollOn = false
        handler.removeCallbacks(autoScrollRunnable)
        if (wasOn) {
            Log.i(TAG, "Auto-scroll off")
            broadcastState()
        }
    }

    private fun broadcastState() {
        val intent = Intent(GestureContract.ACTION_STATE)
            .setPackage(packageName)
            .putExtra(GestureContract.EXTRA_AUTO_SCROLL_ON, autoScrollOn)
            .putExtra(GestureContract.EXTRA_SERVICE_ON, connected)
        sendBroadcast(intent)
    }

    // ---------------------------------------------------------------- helpers

    private fun screenSize(): PointF? {
        val wm = getSystemService(WindowManager::class.java) ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds: Rect = wm.currentWindowMetrics.bounds
            PointF(bounds.width().toFloat(), bounds.height().toFloat())
        } else {
            val dm = android.util.DisplayMetrics()
            @Suppress("DEPRECATION") wm.defaultDisplay.getRealMetrics(dm)
            PointF(dm.widthPixels.toFloat(), dm.heightPixels.toFloat())
        }
    }

    private fun likePoint(): PointF? {
        val screen = screenSize() ?: return null
        return PointF(
            screen.x * GestureContract.LIKE_X_FRACTION,
            screen.y * GestureContract.LIKE_Y_FRACTION
        )
    }

    /** Moves a point by a small random amount and keeps it inside the screen. */
    private fun jitterPoint(p: PointF, w: Float, h: Float, jitter: Float): PointF {
        val maxDx = w * 0.03f * jitter
        val maxDy = h * 0.02f * jitter
        val x = (p.x + random(-maxDx, maxDx)).coerceIn(w * 0.08f, w * 0.92f)
        val y = (p.y + random(-maxDy, maxDy)).coerceIn(h * 0.08f, h * 0.92f)
        return PointF(x, y)
    }

    private fun random(from: Float, to: Float): Float = from + Random.nextFloat() * (to - from)

    companion object {
        private const val TAG = "GestureFlow"
        private const val TAP_DURATION_MS = 60L
        private const val DOUBLE_TAP_GAP_MS = 110L

        @Volatile
        private var connected = false

        fun isConnected(): Boolean = connected
    }
}
