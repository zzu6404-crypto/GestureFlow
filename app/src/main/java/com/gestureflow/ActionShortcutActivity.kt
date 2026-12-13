package com.gestureflow

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Target for external triggers (Samsung Routines, RegiStar, Tasker, shortcuts, deep links).
 *
 * It runs one action and finishes at once. It never blocks and never shows a window.
 *
 * Ways to call it:
 *  - Intent action [GestureContract.ACTION_TOGGLE_AUTO_SCROLL]
 *  - Deep link: gestureflow://action/SCROLL_DOWN (also SCROLL_UP, DOUBLE_TAP_LIKE, AUTO_SCROLL_TOGGLE)
 *  - Explicit intent with extra [GestureContract.EXTRA_COMMAND]
 */
class ActionShortcutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val command = resolveCommand(intent)
        if (command == null) {
            finish()
            return
        }
        if (!ServiceUtils.isAccessibilityServiceEnabled(this)) {
            Toast.makeText(this, R.string.service_needed, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        GestureCommands.send(this, command)
        // Some launchers wait for the result. Always answer and close.
        finish()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        resolveCommand(intent)?.let { GestureCommands.send(this, it) }
        finish()
    }

    private fun resolveCommand(intent: Intent?): String? {
        intent ?: return null
        if (intent.action == GestureContract.ACTION_TOGGLE_AUTO_SCROLL) {
            return GestureContract.CMD_AUTO_SCROLL_TOGGLE
        }
        intent.getStringExtra(GestureContract.EXTRA_COMMAND)?.let { return it.uppercase() }
        val data = intent.data ?: return GestureContract.CMD_AUTO_SCROLL_TOGGLE
        val path = data.pathSegments.firstOrNull() ?: data.host
        return path?.uppercase()
    }
}
