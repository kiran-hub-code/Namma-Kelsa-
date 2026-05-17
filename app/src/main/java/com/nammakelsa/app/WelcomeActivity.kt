package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnFindWorkers = findViewById<MaterialButton>(R.id.btnFindWorkers)
        val btnWorkerLogin = findViewById<MaterialButton>(R.id.btnWorkerLogin)

        val btnAdminLogin = findViewById<MaterialButton>(R.id.btnAdminLogin)

        btnFindWorkers.setOnClickListener {
            // Open MainActivity with Workers tab selected
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("START_TAB", R.id.nav_workers)
            startActivity(intent)
        }

        btnWorkerLogin.setOnClickListener {
            // Open LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        btnAdminLogin.setOnClickListener {
            // Open AdminLoginActivity
            val intent = Intent(this, AdminLoginActivity::class.java)
            startActivity(intent)
        }
    }
}
