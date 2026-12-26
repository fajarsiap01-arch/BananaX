package com.jarx.bananax

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*

class OverlayService : Service() {
    private var overlay: View? = null
    private val wm get() = getSystemService(WINDOW_SERVICE) as WindowManager
    private val prefs get() = getSharedPreferences("bananax", MODE_PRIVATE)
    private var expanded = false
    private var onLeft = true
    private val yellow = Color.parseColor("#FFD600")
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun bg(color: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(12).toFloat()
        setStroke(dp(1), yellow)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (overlay == null) showPanel()
        return START_NOT_STICKY
    }
    private fun label(s: String) = TextView(this).apply {
        text = s; setTextColor(yellow); textSize = 15f
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }
    private fun showPanel() {
        overlay?.let { runCatching { wm.removeView(it) } }
        overlay = null
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg(Color.parseColor("#F0121212"))
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val header = label(if (expanded) "BANANAX  /  TUTUP" else "BX  •  MENU")
        header.setOnClickListener { expanded = !expanded; showPanel() }
        box.addView(header)
        if (expanded) {
            val side = label(if (onLeft) "Pindah ke kanan" else "Pindah ke kiri")
            side.setOnClickListener { onLeft = !onLeft; showPanel() }
            box.addView(side)
            box.addView(label("Preset sensi lokal"))
            for (axis in listOf("X", "Y")) {
                val key = "preset$axis"
                val value = prefs.getInt(key, 50)
                val caption = label("$axis: $value")
                box.addView(caption)
                val slider = SeekBar(this).apply {
                    max = 100; progress = value
                    progressTintList = android.content.res.ColorStateList.valueOf(yellow)
                    thumbTintList = android.content.res.ColorStateList.valueOf(yellow)
                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                            caption.text = "$axis: $p"
                            if (user) prefs.edit().putInt(key, p).apply()
                        }
                        override fun onStartTrackingTouch(s: SeekBar?) {}
                        override fun onStopTrackingTouch(s: SeekBar?) {}
                    })
                }
                box.addView(slider, LinearLayout.LayoutParams(dp(220), dp(44)))
            }
            val reset = label("Reset X/Y")
            reset.setOnClickListener {
                prefs.edit().putInt("presetX", 50).putInt("presetY", 50).apply()
                showPanel()
            }
            box.addView(reset)
            box.addView(label("Preset saja; atur sensi di game."))
            val close = label("Hentikan overlay")
            close.setOnClickListener { stopSelf() }
            box.addView(close)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or (if (onLeft) Gravity.START else Gravity.END); y = dp(100) }
        try { wm.addView(box, params); overlay = box } catch (_: Exception) { stopSelf() }
    }
    override fun onDestroy() {
        overlay?.let { runCatching { wm.removeView(it) } }
        overlay = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
