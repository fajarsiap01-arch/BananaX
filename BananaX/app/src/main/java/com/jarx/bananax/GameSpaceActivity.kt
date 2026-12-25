package com.jarx.bananax

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class GameSpaceActivity : AppCompatActivity() {

    private val games = mutableListOf<GameItem>()
    private lateinit var adapter: GameAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_space)

        val rv = findViewById<RecyclerView>(R.id.rvGames)
        val btnAdd = findViewById<Button>(R.id.btnAddGame)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = GameAdapter(games, ::launchGame, ::removeGame)
        rv.adapter = adapter

        loadGames()

        btnAdd.setOnClickListener {
            val intent = Intent(Settings.ACTION_APPLICATION_SETTINGS)
            // fallback ke picker biasa via package manager
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
            Toast.makeText(this, "Pilih game dari daftar aplikasi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // deteksi game baru dari daftar terpasang untuk ditambahkan cepat
        autoScanInstalledGames()
    }

    private fun loadGames() {
        val prefs = getSharedPreferences("bananax_games", MODE_PRIVATE)
        val arr = prefs.getString("list", "[]") ?: "[]"
        games.clear()
        try {
            val json = JSONArray(arr)
            for (i in 0 until json.length()) {
                val o = json.getJSONObject(i)
                games.add(GameItem(o.getString("name"), o.getString("pkg")))
            }
        } catch (_: Exception) {}
        adapter.notifyDataSetChanged()
    }

    private fun saveGames() {
        val arr = JSONArray()
        for (g in games) {
            arr.put(JSONObject().put("name", g.name).put("pkg", g.pkg))
        }
        getSharedPreferences("bananax_games", MODE_PRIVATE)
            .edit().putString("list", arr.toString()).apply()
    }

    private fun autoScanInstalledGames() {
        val known = listOf(
            "com.dts.freefireth", "com.dts.freefiremax",
            "com.mobile.legends", "com.tencent.ig",
            "com.pubg.imobile", "com.garena.game.codm"
        )
        val pm = packageManager
        for (pkg in known) {
            if (games.any { it.pkg == pkg }) continue
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                val label = pm.getApplicationLabel(info).toString()
                val bmp = (pm.getApplicationIcon(info) as? BitmapDrawable)?.bitmap?.let {
                    val baos = java.io.ByteArrayOutputStream()
                    it.compress(android.graphics.Bitmap.CompressFormat.PNG, 80, baos)
                    baos.toByteArray()
                }
                games.add(GameItem(label, pkg, bmp))
            } catch (_: PackageManager.NameNotFoundException) {}
        }
        adapter.notifyDataSetChanged()
        saveGames()
    }

    private fun launchGame(g: GameItem) {
        val pm = packageManager
        val intent = pm.getLaunchIntentForPackage(g.pkg)
        if (intent == null) {
            Toast.makeText(this, "Game tidak bisa dibuka", Toast.LENGTH_SHORT).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // apply grafik low sebelum launch kalau Shizuku aktif
        if (ShizukuManager.hasPermission()) {
            GraphicsTune.applyLowEnd(this)
        }
        startActivity(intent)
        // jalankan overlay indikator
        startService(Intent(this, OverlayService::class.java))
    }

    private fun removeGame(g: GameItem) {
        games.removeAll { it.pkg == g.pkg }
        adapter.notifyDataSetChanged()
        saveGames()
    }
}