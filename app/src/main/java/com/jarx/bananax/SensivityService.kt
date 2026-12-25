package com.jarx.bananax

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class SensitivityService : Service() {

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "bananax",
                "BananaX",
                NotificationManager.IMPORTANCE_LOW
            )
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, "bananax")
            .setContentTitle("BananaX aktif")
            .setContentText("MAKE BY: JARx — Sensitivity Tune")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()

        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val x = intent?.getIntExtra("x", 100) ?: 100
        val y = intent?.getIntExtra("y", 100) ?: 100

        ShizukuManager.execShell("settings put system pointer_speed ${x - 100}")

        getSharedPreferences("bananax", MODE_PRIVATE)
            .edit()
            .putInt("sensiX", x)
            .putInt("sensiY", y)
            .apply()

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}