package com.galfinilhami.destinasipariwisata

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DestinasiAdapter
    private lateinit var firebaseRepository: FirebaseRepository
    private lateinit var fab: FloatingActionButton
    private lateinit var etSearch: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    
    private var allDestinasi = listOf<Destinasi>()
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Destinasi Pariwisata"

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView)
        fab = findViewById(R.id.fab)
        etSearch = findViewById(R.id.etSearch)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        firebaseRepository = FirebaseRepository(this)
        
        // Initialize sample data
        lifecycleScope.launch {
            firebaseRepository.initializeSampleData()
        }

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        loadDestinasi()

        // Setup Search
        setupSearch()

        // Setup FAB
        fab.setOnClickListener {
            val intent = Intent(this, TambahEditDestinasiActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadDestinasi()
    }

    private fun loadDestinasi() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                allDestinasi = firebaseRepository.getAllDestinasi()
                showLoading(false)
                updateAdapter(allDestinasi)
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(this@MainActivity, "Gagal memuat data: ${e.message}", Toast.LENGTH_SHORT).show()
                updateAdapter(emptyList())
            }
        }
    }
    
    private fun updateAdapter(destinasiList: List<Destinasi>) {
        if (destinasiList.isEmpty()) {
            showEmpty(true)
            recyclerView.visibility = View.GONE
        } else {
            showEmpty(false)
            recyclerView.visibility = View.VISIBLE
            adapter = DestinasiAdapter(destinasiList) { destinasi ->
                val intent = Intent(this@MainActivity, DetailDestinasiActivity::class.java)
                intent.putExtra("destinasi_id", destinasi.documentId)
                startActivity(intent)
            }
            recyclerView.adapter = adapter
        }
    }
    
    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        recyclerView.visibility = if (show) View.GONE else View.VISIBLE
        tvEmpty.visibility = View.GONE
    }
    
    private fun showEmpty(show: Boolean) {
        tvEmpty.visibility = if (show) View.VISIBLE else View.GONE
        progressBar.visibility = View.GONE
    }
    
    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(300) // Debounce search
                    val query = s.toString().trim()
                    if (query.isEmpty()) {
                        updateAdapter(allDestinasi)
                    } else {
                        val filteredList = allDestinasi.filter { destinasi ->
                            destinasi.nama.contains(query, ignoreCase = true) ||
                            destinasi.lokasi.contains(query, ignoreCase = true) ||
                            destinasi.kategori.contains(query, ignoreCase = true)
                        }
                        updateAdapter(filteredList)
                    }
                }
            }
        })
    }
}
