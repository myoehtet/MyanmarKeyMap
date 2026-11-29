package com.example.myanmarkeymap

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.input.InputManager
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.InputDevice
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard", MODE_PRIVATE) }
    private val inputManager by lazy { getSystemService(InputManager::class.java) }

    private lateinit var detectedValue: TextView
    private lateinit var connectedNames: TextView
    private lateinit var activeInputValue: TextView
    private lateinit var heroSubtitle: TextView

    private val listener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshStatus()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshStatus()
        override fun onInputDeviceChanged(deviceId: Int) = refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildContent())
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        inputManager.registerInputDeviceListener(listener, null)
        refreshStatus()
    }

    override fun onPause() {
        inputManager.unregisterInputDeviceListener(listener)
        super.onPause()
    }

    private fun refreshStatus() {
        val devices = inputManager.inputDeviceIds.toList().mapNotNull { id ->
            inputManager.getInputDevice(id)
        }.filter {
            !it.isVirtual && it.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
        }.distinctBy { it.descriptor ?: it.name }

        detectedValue.text = devices.size.toString()
        connectedNames.text = if (devices.isEmpty()) {
            "No physical keyboard detected yet"
        } else {
            devices.joinToString("\n") { "• ${it.name}" }
        }

        heroSubtitle.text = if (devices.isEmpty()) {
            "Connect your USB or Bluetooth keyboard, then choose Myanmar KeyMap from Android keyboard settings."
        } else {
            "Physical keyboard detected. Select Myanmar KeyMap for hardware typing. Switch to Gboard for touch input."
        }

        val currentMode = if (prefs.getBoolean("return_gboard", true)) {
            "Return to Gboard on disconnect: ON"
        } else {
            "Return to Gboard on disconnect: OFF"
        }
        activeInputValue.text = currentMode
    }

    private fun buildContent(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F5F4F7"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(24))
        }
        scroll.addView(root, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        root.addView(header())
        root.addView(space(18))
        root.addView(heroCard())
        root.addView(space(16))
        root.addView(statsRow())
        root.addView(space(16))
        root.addView(modesCard())
        root.addView(space(16))
        root.addView(setupCard())
        root.addView(space(16))
        root.addView(shortcutsCard())
        root.addView(space(16))
        root.addView(deviceCard())
        root.addView(space(16))
        root.addView(android.widget.EditText(this).apply { hint = "Try typing: မေမေ / ကျောင်း"; minLines = 3; setTextColor(Color.parseColor("#252430")) })

        return scroll
    }

    private fun header(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(TextView(this).apply {
            text = "Myanmar KeyMap"
            setTextColor(Color.parseColor("#252430"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        row.addView(ImageButton(this).apply {
            setImageResource(R.drawable.ic_settings_24)
            background = circleDrawable("#ECE9F4")
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
            contentDescription = "Settings"
        }, LinearLayout.LayoutParams(dp(44), dp(44)))

        return row
    }

    private fun heroCard(): View {
        val card = card("#DDE1F3", 28)
        card.setPadding(dp(22), dp(22), dp(22), dp(22))

        val badge = ImageView(this).apply {
            setImageResource(R.drawable.custom_keymap_logo)
            background = circleDrawable("#FFFFFF")
            clipToOutline = false
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        card.addView(badge, LinearLayout.LayoutParams(dp(88), dp(88)))

        card.addView(space(16))

        card.addView(TextView(this).apply {
            text = "Your physical keyboard, your Myanmar layout"
            setTextColor(Color.parseColor("#323245"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
        })

        card.addView(space(12))

        heroSubtitle = TextView(this).apply {
            setTextColor(Color.parseColor("#66677C"))
            setLineSpacing(0f, 1.2f)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }
        card.addView(heroSubtitle)

        card.addView(space(20))

        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val manageButton = Button(this).apply {
            text = "Keyboard setup"
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            textSize = 14f
            background = roundedDrawable("#5A5D72", 999)
            setPadding(dp(18), dp(14), dp(18), dp(14))
            setOnClickListener { openInputSettings() }
        }
        row.addView(manageButton, LinearLayout.LayoutParams(0, dp(54), 1f))

        row.addView(spaceH(12))
        row.addView(TextView(this).apply {
            text = "Myanmar3"
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = roundedDrawable("#5A5D72", 999)
        }, LinearLayout.LayoutParams(dp(100), dp(54)))

        card.addView(row)
        return card
    }

    private fun modesCard(): View {
        val panel = card("#ECEAEC", 24)
        panel.setPadding(dp(20), dp(20), dp(20), dp(20))
        panel.addView(title("Typing modes"))
        panel.addView(space(12))
        panel.addView(title("Gboard Compatible (experimental)"))
        panel.addView(subtitle("Select Gboard and its Burmese language, then choose Myanmar3 (KeyMap) for the connected keyboard in Android settings. Dictionary and visual-order typing depend on Gboard."))
        panel.addView(actionChip("Select Gboard / input method") { showInputMethodPicker() })
        panel.addView(actionChip("Choose physical layout") { openPhysicalKeyboardSettings() })
        panel.addView(space(16))
        panel.addView(title("Smart Unicode Mode"))
        panel.addView(subtitle("Select Myanmar KeyMap as input method. Set physical layout to English (US) for this mode. Gboard dictionary is not available here."))
        panel.addView(actionChip("Enable Smart Unicode IME") { openInputSettings() })
        panel.addView(actionChip("Select Myanmar KeyMap") { showInputMethodPicker() })
        return panel
    }

    private fun statsRow(): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(statCard("Included layout", "1", R.drawable.ic_manage_24), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(spaceH(14))
        row.addView(statCard("Detected physical keyboards", "0", R.drawable.ic_keyboard_tiny).also {
            detectedValue = it.findViewWithTag("value")
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun statCard(label: String, value: String, iconRes: Int): View {
        val card = card("#EEECEF", 24)
        card.setPadding(dp(18), dp(18), dp(18), dp(18))

        card.addView(ImageView(this).apply {
            setImageResource(iconRes)
            background = circleDrawable("#E3E0F0")
            setPadding(dp(10), dp(10), dp(10), dp(10))
        }, LinearLayout.LayoutParams(dp(52), dp(52)))

        card.addView(space(14))
        card.addView(TextView(this).apply {
            tag = "value"
            text = value
            setTextColor(Color.parseColor("#30303D"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
        })
        card.addView(space(6))
        card.addView(TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#606273"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        })
        return card
    }

    private fun setupCard(): View {
        val card = card("#ECEAEC", 24)
        card.setPadding(dp(20), dp(20), dp(20), dp(20))
        card.addView(title("Setup"))
        card.addView(space(4))
        card.addView(subtitle("Get started in three simple steps"))
        card.addView(space(14))

        card.addView(stepItem(1, "Connect your USB or Bluetooth keyboard"))
        card.addView(space(10))
        card.addView(stepItem(2, "Enable Myanmar KeyMap in Android keyboard settings"))
        card.addView(space(10))
        card.addView(stepItem(3, "Select Myanmar KeyMap for hardware typing; switch to Gboard for touch input"))
        card.addView(space(16))

        val chips = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(chipRow)
        chipRow.addView(actionChip("Enable keyboard") { openInputSettings() })
        chipRow.addView(spaceH(10))
        chipRow.addView(actionChip("Select input method") { showInputMethodPicker() })
        chipRow.addView(spaceH(10))
        chipRow.addView(actionChip("Physical keyboard settings") { openPhysicalKeyboardSettings() })
        card.addView(chips)

        return card
    }

    private fun shortcutsCard(): View {
        val card = card("#ECEAEC", 24)
        card.setPadding(dp(20), dp(20), dp(20), dp(20))
        card.addView(title("Shortcuts & status"))
        card.addView(space(12))

        activeInputValue = TextView(this).apply {
            setTextColor(Color.parseColor("#4E5165"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = roundedDrawable("#FFFFFF", 18, strokeColor = "#DDD8E6")
        }
        card.addView(activeInputValue)
        card.addView(space(12))
        card.addView(shortcutRow("Myanmar / English", "Ctrl + Space"))
        card.addView(space(10))
        card.addView(shortcutRow("Switch to Gboard", "Ctrl + Shift + Space"))
        return card
    }

    private fun deviceCard(): View {
        val card = card("#ECEAEC", 24)
        card.setPadding(dp(20), dp(20), dp(20), dp(20))
        card.addView(title("Detected devices"))
        card.addView(space(10))
        connectedNames = TextView(this).apply {
            setTextColor(Color.parseColor("#5D5E72"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setLineSpacing(0f, 1.15f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = roundedDrawable("#FFFFFF", 18, strokeColor = "#DDD8E6")
        }
        card.addView(connectedNames)
        return card
    }

    private fun stepItem(number: Int, text: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(this).apply {
            this.text = number.toString()
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#5C5D71"))
            setTypeface(typeface, Typeface.BOLD)
            background = circleDrawable("#E2E0ED")
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        row.addView(spaceH(16))
        row.addView(TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor("#343444"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun shortcutRow(label: String, shortcut: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#343444"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(TextView(this).apply {
            text = shortcut
            setTextColor(Color.parseColor("#5C5D71"))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = roundedDrawable("#FFFFFF", 999, strokeColor = "#DDD8E6")
        })
        return row
    }

    private fun actionChip(text: String, action: () -> Unit): View = Button(this).apply {
        this.text = text
        setAllCaps(false)
        setTextColor(Color.parseColor("#4B4E63"))
        background = roundedDrawable("#FFFFFF", 999, strokeColor = "#D8D3E2")
        setPadding(dp(16), dp(12), dp(16), dp(12))
        setOnClickListener { action() }
    }

    private fun title(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.parseColor("#2D2E3A"))
        setTypeface(typeface, Typeface.BOLD)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
    }

    private fun subtitle(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.parseColor("#66677C"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
    }

    private fun openInputSettings() {
        startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
    }

    private fun showInputMethodPicker() {
        getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
    }

    private fun openPhysicalKeyboardSettings() {
        val actions = listOf(
            "android.settings.HARD_KEYBOARD_SETTINGS",
            Settings.ACTION_INPUT_METHOD_SETTINGS
        )
        for (action in actions) {
            try {
                startActivity(Intent(action))
                return
            } catch (_: Exception) {
            }
        }
    }

    private fun card(color: String, radiusDp: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedDrawable(color, radiusDp)
    }

    private fun roundedDrawable(color: String, radiusDp: Int, strokeColor: String? = null): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(Color.parseColor(color))
            if (strokeColor != null) setStroke(dp(1), Color.parseColor(strokeColor))
        }
    }

    private fun circleDrawable(color: String) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.parseColor(color))
    }

    private fun space(heightDp: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(heightDp)) }
    private fun spaceH(widthDp: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(widthDp), 1) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
