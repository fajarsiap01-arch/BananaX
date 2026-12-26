package com.jarx.bananax

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class GameSpaceActivity : AppCompatActivity() {
    private val games = mutableListOf<GameItem>()
    private lateinit var adapter: GameAdapter
    private val prefs get() = getSharedPreferences("bananax_games", MODE_PRIVATE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_space)
        val rv = findViewById<RecyclerView>(R.id.rvGames)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = GameAdapter(games, ::launchGame, ::removeGame)
        rv.adapter = adapter
        val arr = runCatching { JSONArray(prefs.getString("list", "[]")) }.getOrNull()
        if (arr != null) for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val pkg = o.optString("pkg")
            if (packageManager.getLaunchIntentForPackage(pkg) != null)
                games.add(GameItem(o.optString("name"), pkg))
        }
        adapter.notifyDataSetChanged()
        findViewById<Button>(R.id.btnAddGame).setOnClickListener { chooseApp() }
    }
    private fun chooseApp() {
        val pm = packageManager
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { GameItem(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .distinctBy { it.pkg }.filter { it.pkg != packageName && games.none { g -> g.pkg == it.pkg } }
            .sortedBy { it.name.lowercase() }
        if (apps.isEmpty()) { Toast.makeText(this, "Tidak ada aplikasi lain", Toast.LENGTH_SHORT).show(); return }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Pilih aplikasi / game")
            .setItems(apps.map { it.name }.toTypedArray()) { _, i ->
                games.add(apps[i]); adapter.notifyDataSetChanged(); saveGames()
            }.setNegativeButton("Batal", null).show()
    }
    private fun saveGames() {
        val arr = JSONArray()
        games.forEach { arr.put(JSONObject().put("name", it.name).put("pkg", it.pkg)) }
        prefs.edit().putString("list", arr.toString()).apply()
    }
    private fun launchGame(g: GameItem) {
        val intent = packageManager.getLaunchIntentForPackage(g.pkg)
        if (intent == null) { Toast.makeText(this, "Aplikasi tidak tersedia", Toast.LENGTH_SHORT).show(); return }
        runCatching { startActivity(intent) }.onFailure { Toast.makeText(this, "Gagal membuka aplikasi", Toast.LENGTH_SHORT).show() }
    }
    private fun removeGame(g: GameItem) {
        games.removeAll { it.pkg == g.pkg }; adapter.notifyDataSetChanged(); saveGames()
    }
}
