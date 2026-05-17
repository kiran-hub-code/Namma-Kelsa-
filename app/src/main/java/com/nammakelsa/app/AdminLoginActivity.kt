package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AdminLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        val etAdminEmail = findViewById<TextInputEditText>(R.id.etAdminEmail)
        val etAdminPassword = findViewById<TextInputEditText>(R.id.etAdminPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnAdminLoginSubmit)

        btnLogin.setOnClickListener {
            val email = etAdminEmail.text.toString().trim()
            val password = etAdminPassword.text.toString().trim()

            // Admin credentials
            if (email == "admin@nammakelsa.com" && password == "admin123") {
                Toast.makeText(this, "Admin Login Successful", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, AdminDashboardActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
