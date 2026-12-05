package com.signage.player

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** On-stick settings, opened with the remote's Menu (≡) button. Built in code: no layouts to keep in sync. */
class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        val firstRun = !prefs.isConfigured
        val pad = (32 * resources.displayMetrics.density).toInt()

        val urlField = EditText(this).apply {
            setText(prefs.url)
            hint = "https://example.com/sign"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_NEXT
            setSingleLine()
        }
        val reloadField = EditText(this).apply {
            setText(prefs.reloadMinutes.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine()
        }
        val desktopBox = CheckBox(this).apply {
            text = getString(R.string.settings_desktop)
            isChecked = prefs.desktopMode
        }
        val save = Button(this).apply {
            text = getString(R.string.settings_save)
            setOnClickListener {
                val url = Prefs.normalizeUrl(urlField.text.toString())
                if (!Prefs.isValidUrl(url)) {
                    Toast.makeText(context, R.string.settings_bad_url, Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.url = url
                prefs.reloadMinutes = reloadField.text.toString().toIntOrNull() ?: 0
                prefs.desktopMode = desktopBox.isChecked
                finish()
            }
        }
        val cancel = Button(this).apply {
            text = getString(if (firstRun) R.string.settings_later else R.string.settings_cancel)
            setOnClickListener { finish() }
        }
        val demo = Button(this).apply {
            text = getString(R.string.settings_use_demo)
            setOnClickListener {
                urlField.setText(BuildConfig.DEMO_URL)
                urlField.setSelection(urlField.text.length)
                save.requestFocus()
            }
        }

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad * 2, pad, pad * 2, pad)
            addView(label(if (firstRun) R.string.settings_title_first else R.string.settings_title, 28f))
            if (firstRun) addView(label(R.string.settings_first_lede, 18f))
            addView(label(R.string.settings_url, 18f))
            addView(urlField)
            addView(demo)
            addView(label(R.string.settings_reload, 18f))
            addView(reloadField)
            addView(desktopBox)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(save)
                addView(cancel)
            })
            addView(label(R.string.settings_hint, 14f))
        }
        // Make the selected control unmistakable from across the room (Amazon's TV test
        // criteria require a clearly visible focus).
        listOf(demo, save, cancel).forEach { styleButton(it) }
        listOf(urlField, reloadField).forEach { styleField(it) }
        styleField(desktopBox)
        (save.layoutParams as? LinearLayout.LayoutParams)?.marginEnd = dp(20)
        listOf(urlField, demo, reloadField, desktopBox).forEach {
            (it.layoutParams as? LinearLayout.LayoutParams)?.bottomMargin = dp(14)
        }

        // Fixed up/down order for the remote. Text boxes otherwise keep the up/down keys
        // for themselves on Fire TV, and the remote gets stuck in them.
        val order = listOf(urlField, demo, reloadField, desktopBox, save)
        order.forEach { it.id = View.generateViewId() }
        cancel.id = View.generateViewId()
        order.zipWithNext { a, b -> a.nextFocusDownId = b.id; b.nextFocusUpId = a.id }
        cancel.nextFocusUpId = desktopBox.id
        save.nextFocusRightId = cancel.id
        cancel.nextFocusLeftId = save.id
        listOf(urlField, reloadField).forEach { field ->
            field.setOnKeyListener { v, code, ev ->
                val target = when (code) {
                    KeyEvent.KEYCODE_DPAD_UP -> v.nextFocusUpId
                    KeyEvent.KEYCODE_DPAD_DOWN -> v.nextFocusDownId
                    else -> View.NO_ID
                }
                if (target == View.NO_ID) return@setOnKeyListener false
                if (ev.action == KeyEvent.ACTION_DOWN) findViewById<View>(target)?.requestFocus()
                true
            }
        }

        setContentView(ScrollView(this).apply { addView(column) })
        // Start on a button, not the link box: on Fire TV a focused text box opens the
        // full-screen keyboard straight away and hides the rest of this screen.
        (if (firstRun) demo else save).requestFocus()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun box(fill: Int, stroke: Int, strokeDp: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(6).toFloat()
        if (strokeDp > 0) setStroke(dp(strokeDp), stroke)
    }

    private fun focusStates(focused: android.graphics.drawable.Drawable, normal: android.graphics.drawable.Drawable) =
        StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), focused)
            addState(intArrayOf(android.R.attr.state_pressed), focused)
            addState(intArrayOf(), normal)
        }

    /** Buttons: grey normally; when selected, solid orange with a white outline. */
    private fun styleButton(b: Button) {
        b.background = focusStates(box(ORANGE, Color.WHITE, 3), box(GREY, GREY, 0))
        b.setTextColor(Color.WHITE)
        b.textSize = 18f
        b.stateListAnimator = null
        b.setPadding(dp(28), dp(14), dp(28), dp(14))
    }

    /** Text boxes and the checkbox: an orange outline appears around whichever is selected. */
    private fun styleField(v: View) {
        v.background = focusStates(box(FIELD, ORANGE, 3), box(FIELD, FIELD_LINE, 1))
        v.setPadding(dp(16), dp(12), dp(16), dp(12))
        if (v is CheckBox) v.buttonTintList = ColorStateList.valueOf(ORANGE)
        (v as? TextView)?.setTextColor(Color.WHITE)
    }

    private fun label(res: Int, size: Float) = TextView(this).apply {
        text = getString(res)
        textSize = size
        setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, 8)
    }

    private companion object {
        val ORANGE = Color.rgb(0xC2, 0x41, 0x0C)
        val GREY = Color.rgb(0x4A, 0x4A, 0x4A)
        val FIELD = Color.rgb(0x26, 0x26, 0x26)
        val FIELD_LINE = Color.rgb(0x5A, 0x5A, 0x5A)
    }
}
