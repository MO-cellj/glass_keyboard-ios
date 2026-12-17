package com.mo.glasskeyboard

import android.content.Context
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.Toast

class GlassKeyboardService : InputMethodService() {

    private var rootView: View? = null
    private var currentTheme: String = "gboard"
    private var isDarkMode: Boolean = true
    private var glassAlpha: Int = 180
    private var blurRadius: Float = 12f

    private fun loadSavedPrefs() {
        val prefs = getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
        currentTheme = prefs.getString("theme", "gboard") ?: "gboard"
        isDarkMode = prefs.getBoolean("dark_mode", true)
        glassAlpha = prefs.getInt("glass_alpha", 180)
        blurRadius = prefs.getFloat("blur_radius", 12f)
    }

    override fun onCreateInputView(): View {
        loadSavedPrefs()
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)
        rootView = view
        setupKeys(view)
        applyGlassTheme(view)
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        loadSavedPrefs()
        applyGlassTheme(rootView)
    }

    private fun setupKeys(container: View) {
        if (container is ViewGroup) {
            for (i in 0 until container.childCount) {
                val child = container.getChildAt(i)
                if (child is Button) {
                    when (child.id) {
                        R.id.key_backspace -> child.setOnClickListener {
                            currentInputConnection?.sendKeyEvent(
                                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)
                            )
                        }
                        R.id.key_enter -> child.setOnClickListener {
                            currentInputConnection?.sendKeyEvent(
                                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                            )
                        }
                        R.id.key_space -> {
                            child.setOnClickListener {
                                currentInputConnection?.commitText(" ", 1)
                            }
                            child.setOnLongClickListener {
                                cycleTheme()
                                true
                            }
                        }
                        R.id.key_lang -> child.setOnClickListener {
                            isDarkMode = !isDarkMode
                            getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
                                .edit().putBoolean("dark_mode", isDarkMode).apply()
                            applyGlassTheme(rootView)
                            Toast.makeText(
                                this,
                                "الوضع: ${if (isDarkMode) "Dark" else "Light"} \vert{} الثيم: ${currentTheme.uppercase()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        R.id.key_emoji -> child.setOnClickListener {
                            Toast.makeText(this, "قائمة الإيموجي قيد الربط", Toast.LENGTH_SHORT).show()
                        }
                        R.id.key_symbols -> child.setOnClickListener {
                            Toast.makeText(this, "لوحة الرموز قيد الربط", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            val label = child.text?.toString()
                            if (!label.isNullOrEmpty()) {
                                child.setOnClickListener {
                                    currentInputConnection?.commitText(label, 1)
                                }
                            }
                        }
                    }
                } else {
                    setupKeys(child)
                }
            }
        }
    }

    private fun cycleTheme() {
        val themes = listOf("ios", "xiaomi", "samsung", "gboard")
        val nextIndex = (themes.indexOf(currentTheme) + 1) % themes.size
        currentTheme = themes[nextIndex]
        getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
            .edit().putString("theme", currentTheme).apply()
        applyGlassTheme(rootView)
        Toast.makeText(
            this,
            "تم التبديل إلى ثيم: ${currentTheme.uppercase()} (${if (isDarkMode) "Dark" else "Light"})",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun applyGlassTheme(targetView: View?) {
        val view = targetView ?: return

        val boardBaseColor = when ("${currentTheme}_${if (isDarkMode) "dark" else "light"}") {
            "ios_dark" -> Color.parseColor("#16181D")
            "ios_light" -> Color.parseColor("#E5E7EB")
            "xiaomi_dark" -> Color.parseColor("#141923")
            "xiaomi_light" -> Color.parseColor("#EFF6FF
