package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerProfileActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_profile)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etWorkerName)
        val etSkill = findViewById<EditText>(R.id.etSkill)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etWage = findViewById<EditText>(R.id.etWage)
        val switchAvailable = findViewById<Switch>(R.id.switchAvailable)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)

        // Load existing data if available
        loadExistingData(etName, etSkill, etPhone, etLocation, etWage, switchAvailable)

        btnSave.setOnClickListener {
            val userId = auth.currentUser?.uid ?: return@setOnClickListener
            val name = etName.text.toString().trim()
            val skill = etSkill.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val wage = etWage.text.toString().trim()
            val available = switchAvailable.isChecked

            if (name.isEmpty() || skill.isEmpty() || phone.isEmpty() || location.isEmpty() || wage.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveProfileData(userId, name, skill, phone, location, wage, available)
        }
    }

    private fun loadExistingData(
        etName: EditText, etSkill: EditText, etPhone: EditText, 
        etLocation: EditText, etWage: EditText, switchAvailable: Switch
    ) {
        val userId = auth.currentUser?.uid ?: return
        firestore.collection("workers").document(userId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    etName.setText(document.getString("name"))
                    etSkill.setText(document.getString("skill"))
                    etPhone.setText(document.getString("phone"))
                    etLocation.setText(document.getString("location"))
                    etWage.setText(document.getString("wage"))
                    switchAvailable.isChecked = document.getBoolean("available") ?: false
                }
            }
    }

    private fun saveProfileData(
        userId: String, name: String, skill: String, phone: String, 
        location: String, wage: String, available: Boolean
    ) {
        val workerData = hashMapOf(
            "name" to name,
            "skill" to skill,
            "phone" to phone,
            "location" to location,
            "wage" to wage,
            "available" to available
        )

        firestore.collection("workers")
            .document(userId)
            .set(workerData)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile Saved", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, WorkerDashboardActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
