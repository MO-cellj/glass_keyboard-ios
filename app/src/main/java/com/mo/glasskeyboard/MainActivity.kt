package com.mo.glasskeyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var selectedTheme: String = "gboard"
    private var isDarkMode: Boolean = true
    private var glassAlpha: Int = 180
    private var blurRadius: Float = 12f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("glass_keyboard_prefs", Context.MODE_PRIVATE)
        selectedTheme = prefs.getString("theme", "gboard") ?: "gboard"
        isDarkMode = prefs.getBoolean("dark_mode", true)
        glassAlpha = prefs.getInt("glass_alpha", 180)
        blurRadius = prefs.getFloat("blur_radius", 12f)

        val tvStatus = findViewById<TextView>(R.id.tv_current_status)
        val btnEnable = findViewById<Button>(R.id.btn_enable_keyboard)
        val btnPick = findViewById<Button>(R.id.btn_pick_keyboard)
        val btnMode = findViewById<Button>(R.id.btn_toggle_mode)

        val btnIos = findViewById<Button>(R.id.btn_theme_ios)
        val btnXiaomi = findViewById<Button>(R.id.btn_theme_xiaomi)
        val btnSamsung = findViewById<Button>(R.id.btn_theme_samsung)
        val btnGboard = findViewById<Button>(R.id.btn_theme_gboard)

        val seekAlpha = findViewById<SeekBar>(R.id.seek_alpha)
        val seekBlur = findViewById<SeekBar>(R.id.seek_blur)

        fun savePrefs() {
            prefs.edit()
                .putString("theme", selectedTheme)
                .putBoolean("dark_mode", isDarkMode)
                .putInt("glass_alpha", glassAlpha)
                .putFloat("blur_radius", blurRadius)
                .apply()
        }

        fun updateStatus() {
            val modeText = if (isDarkMode) "Dark" else "Light"
            val alphaPercent = ((glassAlpha / 255f) * 100).toInt()
            tvStatus.text = "الثيم: ${selectedTheme.uppercase()} ($modeText) | الشفافية: $alphaPercent% | البلور: ${blurRadius.toInt()}"
            savePrefs()
        }

        updateStatus()

        btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        btnPick.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        btnMode.setOnClickListener {
            isDarkMode = !isDarkMode
            updateStatus()
            Toast.makeText(this, "تم التبديل إلى وضع ${if (isDarkMode) "Dark" else "Light"}", Toast.LENGTH_SHORT).show()
        }

        btnIos.setOnClickListener { selectedTheme = "ios"; updateStatus() }
        btnXiaomi.setOnClickListener { selectedTheme = "xiaomi"; updateStatus() }
        btnSamsung.setOnClickListener { selectedTheme = "samsung"; updateStatus() }
        btnGboard.setOnClickListener { selectedTheme = "gboard"; updateStatus() }

        seekAlpha.max = 225
        seekAlpha.progress = (glassAlpha - 30).coerceIn(0, 225)
        seekAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                glassAlpha = progress + 30
                updateStatus()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        seekBlur.max = 30
        seekBlur.progress = blurRadius.toInt()
        seekBlur.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                blurRadius = progress.toFloat()
                updateStatus()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
}
