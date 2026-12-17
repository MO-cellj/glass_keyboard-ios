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
    private var isArabic: Boolean = true

    private val arKeys = listOf(
        "ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د",
        "ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ئ",
        "ذ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ"
    )

    private val enKeys = listOf(
        "q", "w", "e", "r", "t", "y", "u", "i", "o", "p",
        "a", "s", "d", "f", "g", "h", "j", "k", "l",
        "z", "x", "c", "v", "b", "n", "m"
    )

    private fun loadSavedPrefs() {
        val prefs = getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
        currentTheme = prefs.getString("theme", "gboard") ?: "gboard"
        isDarkMode = prefs.getBoolean("dark_mode", true)
        glassAlpha = prefs.getInt("glass_alpha", 180)
        blurRadius = prefs.getFloat("blur_radius", 12f)
        isArabic = prefs.getBoolean("is_arabic", true)
    }

    override fun onCreateInputView(): View {
        loadSavedPrefs()
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)
        rootView = view
        setupKeys(view)
        applyLanguage(view)
        applyGlassTheme(view)
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        loadSavedPrefs()
        applyLanguage(rootView)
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
                            isArabic = !isArabic
                            getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
                                .edit().putBoolean("is_arabic", isArabic).apply()
                            applyLanguage(rootView)
                            Toast.makeText(
                                this,
                                if (isArabic) "اللغة: العربية" else "Language: English",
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

    private fun applyLanguage(view: View?) {
        val root = view ?: return
        val letters = if (isArabic) arKeys else enKeys
        val btns = mutableListOf<Button>()

        fun findBtns(v: View) {
            if (v is ViewGroup) {
                for (i in 0 until v.childCount) {
                    findBtns(v.getChildAt(i))
                }
            } else if (v is Button && v.id !in listOf(
                    R.id.key_backspace, R.id.key_enter, R.id.key_space,
                    R.id.key_lang, R.id.key_emoji, R.id.key_symbols, R.id.key_dot
                )
            ) {
                btns.add(v)
            }
        }

        findBtns(root)

        btns.forEachIndexed { i, b ->
            if (i < letters.size) {
                b.text = letters[i]
                b.visibility = View.VISIBLE
                b.setOnClickListener {
                    currentInputConnection?.commitText(letters[i], 1)
                }
            } else {
                b.text = ""
                b.visibility = View.GONE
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
            "xiaomi_light" -> Color.parseColor("#EFF6FF")
            "samsung_dark" -> Color.parseColor("#17171C")
            "samsung_light" -> Color.parseColor("#ECEEF2")
            "gboard_light" -> Color.parseColor("#F1F3F4")
            else -> Color.parseColor("#12161F")
        }

        val keyColor = if (isDarkMode) Color.parseColor("#33FFFFFF") else Color.parseColor("#99FFFFFF")
        val specialKeyColor = if (isDarkMode) Color.parseColor("#4D272B35") else Color.parseColor("#80D1D5DB")
        val textColor = if (isDarkMode) Color.WHITE else Color.parseColor("#111827")

        val boardBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(
                Color.argb(
                    glassAlpha.coerceIn(30, 255),
                    Color.red(boardBaseColor),
                    Color.green(boardBaseColor),
                    Color.blue(boardBaseColor)
                )
            )
            setStroke(2, if (isDarkMode) Color.parseColor("#55FFFFFF") else Color.parseColor("#66FFFFFF"))
            cornerRadii = floatArrayOf(
                dpToPx(18f), dpToPx(18f),
                dpToPx(18f), dpToPx(18f),
                0f, 0f,
                0f, 0f
            )
        }
        view.background = boardBg

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            view.setRenderEffect(
                if (blurRadius > 0f) RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
                else null
            )
        }

        styleButtons(view, keyColor, specialKeyColor, textColor)
    }

    private fun styleButtons(container: View, keyColor: Int, specialKeyColor: Int, textColor: Int) {
        if (container is ViewGroup) {
            for (i in 0 until container.childCount) {
                val child = container.getChildAt(i)
                if (child is Button) {
                    val isSpecial = child.id in listOf(
                        R.id.key_backspace, R.id.key_enter, R.id.key_symbols,
                        R.id.key_emoji, R.id.key_lang, R.id.key_dot
                    )
                    val bg = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        setColor(if (isSpecial) specialKeyColor else keyColor)
                        setStroke(2, if (isDarkMode) Color.parseColor("#44FFFFFF") else Color.parseColor("#66FFFFFF"))
                        cornerRadius = dpToPx(6f)
                    }
                    child.background = bg
                    child.setTextColor(textColor)
                } else {
                    styleButtons(child, keyColor, specialKeyColor, textColor)
                }
            }
        }
    }

    private fun dpToPx(dp: Float): Float = dp * resources.displayMetrics.density
}
