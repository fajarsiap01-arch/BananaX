package com.jarx.bananax

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var sensiX = 100
    private var sensiY = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val sliderX = findViewById<SeekBar>(R.id.sliderX)
        val sliderY = findViewById<SeekBar>(R.id.sliderY)
        val xVal = findViewById<TextView>(R.id.xVal)
        val yVal = findViewById<TextView>(R.id.yVal)
        val btnShizuku = findViewById<Button>(R.id.btnShizuku)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnGameSpace = findViewById<Button>(R.id.btnGameSpace)
        val btnGraphics = findViewById<Button>(R.id.btnGraphics)
        val statusText = findViewById<TextView>(R.id.statusText)

        sliderX.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                sensiX = p; xVal.text = p.toString()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        sliderY.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                sensiY = p; yVal.text = p.toString()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnShizuku.setOnClickListener {
            ShizukuManager.requestAndRun(this) { ok ->
                statusText.text = if (ok) "Shizuku aktif ✓" else "Shizuku gagal / belum running"
            }
        }

        btnStart.setOnClickListener {
            if (!ShizukuManager.hasPermission()) {
                statusText.text = "Aktifkan Shizuku dulu"
                return@setOnClickListener
            }
            val intent = Intent(this, SensitivityService::class.java).apply {
                putExtra("x", sensiX)
                putExtra("y", sensiY)
            }
            startForegroundService(intent)
            startService(Intent(this, OverlayService::class.java))
            statusText.text = "BananaX aktif: X=$sensiX Y=$sensiY"
        }

        btnGameSpace.setOnClickListener {
            startActivity(Intent(this, GameSpaceActivity::class.java))
        }

        btnGraphics.setOnClickListener {
            if (!ShizukuManager.hasPermission()) {
                statusText.text = "Aktifkan Shizuku dulu untuk grafik tune"
                return@setOnClickListener
            }
            statusText.text = GraphicsTune.applyLowEnd(this)
        }
    }
}