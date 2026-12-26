package com.jarx.bananax

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val status = findViewById<TextView>(R.id.statusText)
        val parent = status.parent as LinearLayout
        val overlayButton = Button(this).apply {
            text = "Buka panel preset mengambang"
            setTextColor(android.graphics.Color.BLACK)
            backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFD600"))
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    runCatching { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:$packageName"))) }
                        .onFailure { status.text = "Izin overlay tidak tersedia" }
                } else {
                    runCatching { startService(Intent(this@MainActivity, OverlayService::class.java)) }
                        .onFailure { status.text = "Gagal membuka overlay" }
                }
            }
        }
        parent.addView(overlayButton, parent.indexOfChild(status))
        val prefs = getSharedPreferences("bananax", MODE_PRIVATE)
        val presetTitle = TextView(this).apply {
            text = "PRESET SENSITIVITAS  /  LOKAL"
            setTextColor(android.graphics.Color.parseColor("#FFD600"))
            textSize = 16f
            setPadding(12, 24, 12, 8)
        }
        parent.addView(presetTitle, parent.indexOfChild(status))
        for (axis in listOf("X", "Y")) {
            val key = "preset$axis"
            val caption = TextView(this).apply {
                setTextColor(android.graphics.Color.WHITE)
                text = "$axis: ${prefs.getInt(key, 50)}"
            }
            parent.addView(caption, parent.indexOfChild(status))
            val control = SeekBar(this).apply {
                max = 100
                progress = prefs.getInt(key, 50)
                progressTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFD600"))
                thumbTintList = progressTintList
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                        caption.text = "$axis: $p"
                        if (user) prefs.edit().putInt(key, p).apply()
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            parent.addView(control, parent.indexOfChild(status))
        }
        val reset = Button(this).apply {
            text = "Reset preset X/Y"
            setTextColor(android.graphics.Color.BLACK)
            backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFD600"))
            setOnClickListener {
                prefs.edit().putInt("presetX", 50).putInt("presetY", 50).apply()
                recreate()
            }
        }
        parent.addView(reset, parent.indexOfChild(status))
        val slider = findViewById<SeekBar>(R.id.sliderX)
        val value = findViewById<TextView>(R.id.xVal)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) { value.text = (p - 7).toString() }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        findViewById<Button>(R.id.btnGameSpace).setOnClickListener {
            startActivity(Intent(this, GameSpaceActivity::class.java))
        }
        findViewById<Button>(R.id.btnShizuku).setOnClickListener {
            ShizukuManager.requestAndRun(this) { ok ->
                runOnUiThread { status.text = if (ok) "Shizuku terhubung" else "Shizuku belum berjalan atau izin ditolak" }
            }
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            if (!ShizukuManager.hasPermission()) { status.text = "Hubungkan Shizuku terlebih dahulu"; return@setOnClickListener }
            val v = slider.progress - 7
            val result = ShizukuManager.execShell("settings put system pointer_speed $v")
            val actual = ShizukuManager.execShell("settings get system pointer_speed").trim()
            status.text = if (actual == v.toString()) "Pointer sistem: $actual" else "Gagal menerapkan pointer: $result"
        }
        findViewById<Button>(R.id.btnGraphics).setOnClickListener {
            runCatching { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
                .onFailure { status.text = "Pengaturan tampilan tidak tersedia" }
        }
    }
}
