package com.nammakelsa.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class WorkersListActivity : AppCompatActivity() {

    private lateinit var recyclerViewWorkers: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var workerAdapter: WorkerAdapter
    private val workerList = ArrayList<Worker>()
    private val filteredList = ArrayList<Worker>()
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workers_list)

        firestore = FirebaseFirestore.getInstance()

        recyclerViewWorkers = findViewById(R.id.recyclerViewWorkers)
        searchView = findViewById(R.id.searchView)
        
        recyclerViewWorkers.layoutManager = LinearLayoutManager(this)
        
        // Initialize adapter with filteredList (which will initially contain all workers)
        workerAdapter = WorkerAdapter(filteredList)
        recyclerViewWorkers.adapter = workerAdapter

        loadWorkers()

        setupSearchView()
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }
        })
    }

    private fun filter(text: String?) {
        val query = text?.lowercase(Locale.ROOT) ?: ""
        filteredList.clear()
        
        if (query.isEmpty()) {
            filteredList.addAll(workerList)
        } else {
            for (worker in workerList) {
                if (worker.name.lowercase(Locale.ROOT).contains(query) ||
                    worker.skill.lowercase(Locale.ROOT).contains(query) ||
                    worker.location.lowercase(Locale.ROOT).contains(query)
                ) {
                    filteredList.add(worker)
                }
            }
        }
        workerAdapter.notifyDataSetChanged()
    }

    private fun loadWorkers() {
        firestore.collection("workers")
            .get()
            .addOnSuccessListener { documents ->
                workerList.clear()
                for (document in documents) {
                    val worker = document.toObject(Worker::class.java)
                    workerList.add(worker)
                }
                // Initial display: show all workers
                filter("")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
