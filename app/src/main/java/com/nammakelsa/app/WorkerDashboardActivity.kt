package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerDashboardActivity : AppCompatActivity() {

    private lateinit var txtName: TextView
    private lateinit var txtSkill: TextView
    private lateinit var txtPhone: TextView
    private lateinit var txtLocation: TextView
    private lateinit var txtWage: TextView
    private lateinit var txtAvailable: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnViewWorkers: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_dashboard)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Match IDs from activity_worker_dashboard.xml
        txtName = findViewById(R.id.txtName)
        txtSkill = findViewById(R.id.txtSkill)
        txtPhone = findViewById(R.id.txtPhone)
        txtLocation = findViewById(R.id.txtLocation)
        txtWage = findViewById(R.id.txtWage)
        txtAvailable = findViewById(R.id.txtAvailable)
        btnViewWorkers = findViewById(R.id.btnViewWorkers)
        btnLogout = findViewById(R.id.btnLogoutDashboard)

        loadWorkerData()

        btnViewWorkers.setOnClickListener {
            startActivity(Intent(this, WorkersListActivity::class.java))
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadWorkerData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("workers").document(userId)
                .addSnapshotListener { document, error ->
                    if (error != null) {
                        Toast.makeText(this, "Error fetching data: ${error.message}", Toast.LENGTH_SHORT).show()
                        return@addSnapshotListener
                    }

                    if (document != null && document.exists()) {
                        txtName.text = "Name: ${document.getString("name")}"
                        txtSkill.text = "Skill: ${document.getString("skill")}"
                        txtPhone.text = "Phone: ${document.getString("phone")}"
                        txtLocation.text = "Location: ${document.getString("location")}"
                        txtWage.text = "Daily Wage: ₹${document.getString("wage")}"
                        
                        val available = document.getBoolean("available") ?: false
                        txtAvailable.text = if (available) "Available for Work" else "Not Available"
                    } else {
                        Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
