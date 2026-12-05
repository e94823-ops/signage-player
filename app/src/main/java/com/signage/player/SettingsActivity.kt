package com.signage.player

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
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
        setContentView(ScrollView(this).apply { addView(column) })
        // Start on a button, not the link box: on Fire TV a focused text box opens the
        // full-screen keyboard straight away and hides the rest of this screen.
        (if (firstRun) demo else save).requestFocus()
    }

    private fun label(res: Int, size: Float) = TextView(this).apply {
        text = getString(res)
        textSize = size
        setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, 8)
    }
}
