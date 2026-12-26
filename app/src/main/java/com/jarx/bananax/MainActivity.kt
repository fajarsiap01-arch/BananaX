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
