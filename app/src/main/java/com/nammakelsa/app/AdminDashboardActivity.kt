package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var rvAdminWorkers: RecyclerView
    private lateinit var tvWorkerCount: TextView
    private lateinit var btnRefresh: ImageButton
    private lateinit var btnLogout: ImageButton
    private lateinit var firestore: FirebaseFirestore
    private lateinit var adapter: AdminWorkerAdapter
    private val workerList = mutableListOf<Worker>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        firestore = FirebaseFirestore.getInstance()

        rvAdminWorkers = findViewById(R.id.rvAdminWorkers)
        tvWorkerCount = findViewById(R.id.tvWorkerCount)
        btnRefresh = findViewById(R.id.btnRefreshAdmin)
        btnLogout = findViewById(R.id.btnAdminLogout)

        rvAdminWorkers.layoutManager = LinearLayoutManager(this)
        adapter = AdminWorkerAdapter(workerList) { worker, action ->
            handleWorkerAction(worker, action)
        }
        rvAdminWorkers.adapter = adapter

        btnRefresh.setOnClickListener { loadWorkers() }
        btnLogout.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }

        loadWorkers()
    }

    private fun loadWorkers() {
        firestore.collection("workers").get()
            .addOnSuccessListener { documents ->
                workerList.clear()
                for (document in documents) {
                    val worker = document.toObject(Worker::class.java)
                    // We need the document ID to delete or update. 
                    // Assuming Worker.kt doesn't have a field for ID, we might need to handle it.
                    // But for simple "delete", we can use phone as a key if it's unique, 
                    // or better, fetch document IDs.
                    workerList.add(worker)
                }
                tvWorkerCount.text = "Total Workers: ${workerList.size}"
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun handleWorkerAction(worker: Worker, action: String) {
        val docId = worker.docId
        if (docId.isEmpty()) {
            Toast.makeText(this, "Error: Document ID missing", Toast.LENGTH_SHORT).show()
            return
        }

        when (action) {
            "DELETE" -> {
                firestore.collection("workers").document(docId).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Worker deleted", Toast.LENGTH_SHORT).show()
                        loadWorkers()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            "TOGGLE_AVAILABILITY" -> {
                val newStatus = !worker.available
                firestore.collection("workers").document(docId)
                    .update("available", newStatus)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Status updated", Toast.LENGTH_SHORT).show()
                        loadWorkers()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
