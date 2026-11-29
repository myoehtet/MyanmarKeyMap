package com.example.myanmarkeymap

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildContent())
    }

    private fun buildContent(): View {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#F5F4F7")) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(24))
        }
        scroll.addView(root)

        root.addView(header())
        root.addView(space(16))
        root.addView(sectionCard("Connection & behaviour").apply {
            addView(toggleRow(
                "Return to Gboard on disconnect",
                "When the physical keyboard disconnects, switch back to Gboard.",
                prefs.getBoolean("return_gboard", true)
            ) { prefs.edit().putBoolean("return_gboard", it).apply() })

        })

        root.addView(space(16))
        root.addView(sectionCard("Smart Unicode preview").apply {
            addView(toggleRow("Show pending e (experimental)", "Show a dotted-circle e while waiting for the consonant. Turn off if an app commits the preview unexpectedly.", prefs.getBoolean("preview_e", false)) { prefs.edit().putBoolean("preview_e", it).apply() })
        })
        root.addView(space(16))
        root.addView(sectionCard("Keyboard setup").apply {
            addView(actionButton("Enable keyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
            addView(space(10))
            addView(actionButton("Select input method") { getSystemService(InputMethodManager::class.java)?.showInputMethodPicker() })
            addView(space(10))
            addView(actionButton("Open physical keyboard settings") {
                try { startActivity(Intent("android.settings.HARD_KEYBOARD_SETTINGS")) }
                catch (_: Exception) { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
            })
        })

        root.addView(space(16))
        root.addView(sectionCard("About").apply {
            addView(textLine("Version", "0.4.0"))
            addView(space(8))
            addView(textLine("Mode", "Dual Mode"))
            addView(space(8))
            addView(textLine("Touch input", "Keep using Gboard"))
            addView(space(8))
            addView(textLine("Security", "No Accessibility Service, no Internet permission"))
        })

        return scroll
    }

    private fun header(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(ImageButton(this).apply {
            setImageResource(R.drawable.ic_back_24)
            background = circleDrawable("#ECE9F4")
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        row.addView(TextView(this).apply {
            text = "Settings"
            setTextColor(Color.parseColor("#252430"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            gravity = Gravity.CENTER_VERTICAL
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
        return row
    }

    private fun sectionCard(title: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedDrawable("#ECEAEC", 24)
        setPadding(dp(20), dp(20), dp(20), dp(20))
        addView(TextView(this@SettingsActivity).apply {
            text = title
            setTextColor(Color.parseColor("#2D2E3A"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
        })
        addView(space(14))
    }

    private fun toggleRow(title: String, subtitle: String, checked: Boolean, onToggle: (Boolean) -> Unit): View {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val textWrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textWrap.addView(TextView(this).apply {
            text = title
            setTextColor(Color.parseColor("#343444"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        })
        textWrap.addView(space(4))
        textWrap.addView(TextView(this).apply {
            text = subtitle
            setTextColor(Color.parseColor("#66677C"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        })
        row.addView(textWrap, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onToggle(isChecked) }
        })
        wrap.addView(row)
        return wrap
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setAllCaps(false)
        setTextColor(Color.WHITE)
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        background = roundedDrawable("#5A5D72", 999)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        setOnClickListener { action() }
    }

    private fun textLine(label: String, value: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#505261"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(TextView(this).apply {
            text = value
            setTextColor(Color.parseColor("#2E2F3C"))
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        })
        return row
    }

    private fun roundedDrawable(color: String, radiusDp: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radiusDp).toFloat()
        setColor(Color.parseColor(color))
    }

    private fun circleDrawable(color: String) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.parseColor(color))
    }

    private fun space(heightDp: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(heightDp)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
