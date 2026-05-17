package com.nammakelsa.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class WorkersFragment : Fragment() {

    private lateinit var recyclerViewWorkers: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var workerAdapter: WorkerAdapter
    private val workerList = ArrayList<Worker>()
    private val filteredList = ArrayList<Worker>()
    private lateinit var chipGroupCategories: com.google.android.material.chip.ChipGroup
    private var selectedCategory: String = "All"
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_workers, container, false)

        firestore = FirebaseFirestore.getInstance()

        recyclerViewWorkers = view.findViewById(R.id.recyclerViewWorkers)
        searchView = view.findViewById(R.id.searchView)
        chipGroupCategories = view.findViewById(R.id.chipGroupCategories)
        
        recyclerViewWorkers.layoutManager = LinearLayoutManager(context)
        
        workerAdapter = WorkerAdapter(filteredList)
        recyclerViewWorkers.adapter = workerAdapter

        loadWorkers()
        setupSearchView()
        setupCategories()

        return view
    }

    private fun setupCategories() {
        chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])
                selectedCategory = chip.text.toString()
                filter(searchView.query.toString())
            }
        }
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }
        })
    }

    private fun filter(text: String?) {
        val query = text?.lowercase(Locale.ROOT) ?: ""
        filteredList.clear()
        
        for (worker in workerList) {
            val matchesQuery = query.isEmpty() || 
                    worker.name.lowercase(Locale.ROOT).contains(query) ||
                    worker.skill.lowercase(Locale.ROOT).contains(query) ||
                    worker.location.lowercase(Locale.ROOT).contains(query)
            
            val matchesCategory = selectedCategory == "All" || 
                    worker.skill.equals(selectedCategory, ignoreCase = true)

            if (matchesQuery && matchesCategory) {
                filteredList.add(worker)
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
                filter(searchView.query.toString())
            }
            .addOnFailureListener { e ->
                context?.let {
                    Toast.makeText(it, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
