package com.gestureflow

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs

    private lateinit var statusDot: View
    private lateinit var statusTitle: TextView
    private lateinit var statusSub: TextView
    private lateinit var serviceButton: MaterialButton

    private lateinit var autoButton: MaterialButton
    private lateinit var autoState: TextView

    private var autoOn = false

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            autoOn = intent?.getBooleanExtra(GestureContract.EXTRA_AUTO_SCROLL_ON, false) == true
            refresh()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        applySavedTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusDot = findViewById(R.id.statusDot)
        statusTitle = findViewById(R.id.statusTitle)
        statusSub = findViewById(R.id.statusSub)
        serviceButton = findViewById(R.id.serviceButton)
        autoButton = findViewById(R.id.autoButton)
        autoState = findViewById(R.id.autoState)

        serviceButton.setOnClickListener { openAccessibilitySettings() }

        findViewById<MaterialButton>(R.id.scrollDownButton).setOnClickListener {
            trigger(GestureContract.CMD_SCROLL_DOWN)
        }
        findViewById<MaterialButton>(R.id.scrollUpButton).setOnClickListener {
            trigger(GestureContract.CMD_SCROLL_UP)
        }
        findViewById<MaterialButton>(R.id.likeButton).setOnClickListener {
            trigger(GestureContract.CMD_DOUBLE_TAP_LIKE)
        }
        autoButton.setOnClickListener {
            if (isServiceReady()) {
                trigger(GestureContract.CMD_AUTO_SCROLL_TOGGLE)
            } else {
                openAccessibilitySettings()
            }
        }

        setupThemeSwitch()
        setupTuning()
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(stateReceiver, IntentFilter(GestureContract.ACTION_STATE), RECEIVER_NOT_EXPORTED)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(stateReceiver)
        } catch (ignored: IllegalArgumentException) {
            // Not registered.
        }
    }

    // ---------------------------------------------------------------- actions

    private fun isServiceReady(): Boolean =
        ServiceUtils.isAccessibilityServiceEnabled(this) && GestureControllerService.instance != null

    /**
     * Runs the command right away when the service lives in this process.
     * Falls back to a broadcast, which external triggers use too.
     */
    private fun trigger(command: String) {
        if (!ServiceUtils.isAccessibilityServiceEnabled(this)) {
            Toast.makeText(this, R.string.service_needed, Toast.LENGTH_SHORT).show()
            openAccessibilitySettings()
            return
        }
        val service = GestureControllerService.instance
        if (service != null) {
            service.runCommand(command)
        } else {
            GestureCommands.send(this, command)
            Toast.makeText(this, R.string.service_waking, Toast.LENGTH_SHORT).show()
            return
        }
        val label = when (command) {
            GestureContract.CMD_SCROLL_DOWN -> getString(R.string.action_scroll_down)
            GestureContract.CMD_SCROLL_UP -> getString(R.string.action_scroll_up)
            GestureContract.CMD_DOUBLE_TAP_LIKE -> getString(R.string.action_double_tap)
            else -> command
        }
        Toast.makeText(this, getString(R.string.action_sent, label), Toast.LENGTH_SHORT).show()
        statusSub.postDelayed({ refresh() }, 400)
    }

    private fun openAccessibilitySettings() {
        Toast.makeText(this, R.string.find_app_in_list, Toast.LENGTH_LONG).show()
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun refresh() {
        val enabled = ServiceUtils.isAccessibilityServiceEnabled(this)
        val service = GestureControllerService.instance
        autoOn = service?.isAutoScrollOn() ?: false
        val autoRunning = enabled && service != null && autoOn

        statusDot.background?.setTint(getColor(if (enabled) R.color.accent_on else R.color.danger))
        statusTitle.setText(if (enabled) R.string.status_on else R.string.status_off)
        statusSub.setText(if (enabled) R.string.status_on_sub else R.string.status_off_sub)
        serviceButton.setText(if (enabled) R.string.settings_button_on else R.string.settings_button_off)

        autoState.setText(
            when {
                !enabled -> R.string.auto_state_service_off
                autoRunning -> R.string.auto_state_on
                else -> R.string.auto_state_off
            }
        )
        autoButton.setText(if (autoRunning) R.string.action_auto_off else R.string.action_auto_on)
    }

    // ---------------------------------------------------------------- settings

    private fun applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(
            when (prefs.nightMode) {
                1 -> AppCompatDelegate.MODE_NIGHT_NO
                2 -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    private fun setupThemeSwitch() {
        val themeSwitch = findViewById<SwitchCompat>(R.id.themeSwitch)
        themeSwitch.isChecked = isDark()
        themeSwitch.setOnCheckedChangeListener { _, checked ->
            prefs.nightMode = if (checked) 2 else 1
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
        findViewById<MaterialButton>(R.id.themeSystemButton).setOnClickListener {
            prefs.nightMode = 0
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun isDark(): Boolean {
        val mode = AppCompatDelegate.getDefaultNightMode()
        return when (mode) {
            AppCompatDelegate.MODE_NIGHT_YES -> true
            AppCompatDelegate.MODE_NIGHT_NO -> false
            else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        }
    }

    private fun setupTuning() {
        val durationSlider = findViewById<Slider>(R.id.durationSlider)
        val durationValue = findViewById<TextView>(R.id.durationValue)
        durationSlider.value = prefs.scrollDurationMs.toFloat().coerceIn(
            GestureContract.MIN_DURATION_MS.toFloat(),
            GestureContract.MAX_DURATION_MS.toFloat()
        )
        durationValue.text = getString(R.string.ms_value, prefs.scrollDurationMs)
        durationSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                prefs.scrollDurationMs = value.toInt()
                durationValue.text = getString(R.string.ms_value, value.toInt())
            }
        }

        val jitterSlider = findViewById<Slider>(R.id.jitterSlider)
        val jitterValue = findViewById<TextView>(R.id.jitterValue)
        jitterSlider.value = prefs.jitterPercent.toFloat().coerceIn(
            0f,
            GestureContract.MAX_JITTER_PERCENT.toFloat()
        )
        jitterValue.text = getString(R.string.percent_value, prefs.jitterPercent)
        jitterSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                prefs.jitterPercent = value.toInt()
                jitterValue.text = getString(R.string.percent_value, value.toInt())
            }
        }

        val intervalInput = findViewById<TextInputEditText>(R.id.intervalInput)
        val intervalLayout = findViewById<TextInputLayout>(R.id.intervalLayout)
        intervalInput.setText((prefs.autoIntervalMs / 1000.0).toString())
        intervalLayout.setEndIconOnClickListener {
            val seconds = intervalInput.text?.toString()?.replace(',', '.')?.toDoubleOrNull()
            val ms = seconds?.times(1000)?.toLong()
            if (ms == null ||
                ms < GestureContract.MIN_AUTO_INTERVAL_MS ||
                ms > GestureContract.MAX_AUTO_INTERVAL_MS
            ) {
                intervalLayout.error = getString(
                    R.string.interval_error,
                    GestureContract.MIN_AUTO_INTERVAL_MS / 1000,
                    GestureContract.MAX_AUTO_INTERVAL_MS / 1000
                )
            } else {
                intervalLayout.error = null
                prefs.autoIntervalMs = ms
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            }
        }

        val likeInput = findViewById<TextInputEditText>(R.id.likeEveryInput)
        val likeLayout = findViewById<TextInputLayout>(R.id.likeEveryLayout)
        likeInput.setText(if (prefs.likeEveryNScrolls == 0) "" else prefs.likeEveryNScrolls.toString())
        likeLayout.setEndIconOnClickListener {
            val n = likeInput.text?.toString()?.toIntOrNull() ?: 0
            prefs.likeEveryNScrolls = n.coerceIn(0, 100)
            likeInput.setText(if (prefs.likeEveryNScrolls == 0) "" else prefs.likeEveryNScrolls.toString())
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        }
    }
}
