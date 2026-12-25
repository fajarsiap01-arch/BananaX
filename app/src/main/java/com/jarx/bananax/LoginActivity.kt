package com.jarx.bananax

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    private val validKey = "Prabowo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val keyInput = findViewById<EditText>(R.id.keyInput)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val errorText = findViewById<TextView>(R.id.errorText)

        val prefs = getSharedPreferences("bananax", MODE_PRIVATE)
        if (prefs.getString("key", null) == validKey) {
            goMain()
            return
        }

        loginBtn.setOnClickListener {
            val k = keyInput.text.toString().trim()
            if (k == validKey) {
                prefs.edit().putString("key", k).apply()
                goMain()
            } else {
                errorText.text = "Key salah. Coba lagi."
            }
        }
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}