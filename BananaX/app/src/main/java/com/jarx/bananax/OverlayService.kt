package com.jarx.bananax

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class OverlayService : Service() {
    private var overlayView: TextView? = null

    override fun onCreate() {
        super.onCreate()
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 80
        }

        val tv = TextView(this).apply {
            text = "🍌 BananaX"
            setTextColor(Color.parseColor("#FFD700"))
            setBackgroundColor(Color.parseColor("#CC000000"))
            textSize = 12f
            setPadding(20, 10, 20, 10)
        }

        overlayView = tv
        wm.addView(tv, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it)
        }
        overlayView = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}