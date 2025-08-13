package com.galfinilhami.destinasipariwisata

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class DetailDestinasiActivity : AppCompatActivity() {

    private lateinit var tvNama: TextView
    private lateinit var tvLokasi: TextView
    private lateinit var tvDeskripsi: TextView
    private lateinit var tvHarga: TextView
    private lateinit var tvKategori: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var tvRating: TextView
    private lateinit var imgDestinasi: ImageView
    private lateinit var btnLihatLokasi: Button

    private lateinit var firebaseRepository: FirebaseRepository
    private var destinasiId: String = ""
    private var destinasi: Destinasi? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_destinasi)

        initViews()
        setupToolbar()

        firebaseRepository = FirebaseRepository(this)
        destinasiId = intent.getStringExtra("destinasi_id") ?: ""

        if (destinasiId.isNotEmpty()) {
            loadDestinasiDetail()
        } else {
            finish()
        }
    }

    private fun initViews() {
        tvNama = findViewById(R.id.tvNama)
        tvLokasi = findViewById(R.id.tvLokasi)
        tvDeskripsi = findViewById(R.id.tvDeskripsi)
        tvHarga = findViewById(R.id.tvHarga)
        tvKategori = findViewById(R.id.tvKategori)
        ratingBar = findViewById(R.id.ratingBar)
        tvRating = findViewById(R.id.tvRating)
        imgDestinasi = findViewById(R.id.imgDestinasi)
        btnLihatLokasi = findViewById(R.id.btnLihatLokasi)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detail Destinasi"
    }

    private fun loadDestinasiDetail() {
        lifecycleScope.launch {
            destinasi = firebaseRepository.getDestinasi(destinasiId)
            destinasi?.let { dest ->
                runOnUiThread {
                    tvNama.text = dest.nama
                    tvLokasi.text = dest.lokasi
                    tvDeskripsi.text = dest.deskripsi
                    tvKategori.text = dest.kategori
                    ratingBar.rating = dest.rating
                    tvRating.text = "${dest.rating}/5.0"

                    // Format harga
                    val hargaText = if (dest.harga > 0) {
                        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                        format.format(dest.harga)
                    } else {
                        "Gratis"
                    }
                    tvHarga.text = hargaText

                    // Load image with Glide (supports base64) or use default
                    if (dest.gambar.isNotEmpty()) {
                        Glide.with(this@DetailDestinasiActivity)
                            .load(dest.gambar) // Glide handles base64 data URLs automatically
                            .placeholder(getDefaultImageResource(dest.kategori))
                            .error(getDefaultImageResource(dest.kategori))
                            .into(imgDestinasi)
                    } else {
                        imgDestinasi.setImageResource(getDefaultImageResource(dest.kategori))
                    }

                    supportActionBar?.title = dest.nama
                    
                    // Show/hide location button based on coordinates
                    if (dest.hasValidCoordinates()) {
                        btnLihatLokasi.visibility = View.VISIBLE
                        btnLihatLokasi.setOnClickListener {
                            openMapsLocation(dest)
                        }
                    } else {
                        btnLihatLokasi.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun getDefaultImageResource(kategori: String): Int {
        return when (kategori.lowercase()) {
            "sejarah" -> R.drawable.ic_historical
            "alam" -> R.drawable.ic_nature
            "bahari" -> R.drawable.ic_beach
            "budaya" -> R.drawable.ic_culture
            else -> R.drawable.ic_beach
        }
    }
    
    private fun openMapsLocation(destinasi: Destinasi) {
        try {
            // Try to open in Maps app first
            val gmmIntentUri = Uri.parse(destinasi.getMapsIntentUri())
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            
            // Check if Google Maps is installed
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                // Fallback to web browser
                openMapsInBrowser(destinasi)
            }
        } catch (e: Exception) {
            // Fallback to web browser
            openMapsInBrowser(destinasi)
        }
    }
    
    private fun openMapsInBrowser(destinasi: Destinasi) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(destinasi.getMapsUrl()))
            startActivity(browserIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka lokasi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.detail_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit -> {
                val intent = Intent(this, TambahEditDestinasiActivity::class.java)
                intent.putExtra("destinasi_id", destinasiId)
                startActivity(intent)
                true
            }
            R.id.action_delete -> {
                showDeleteConfirmation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Destinasi")
            .setMessage("Apakah Anda yakin ingin menghapus destinasi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    val success = firebaseRepository.deleteDestinasi(destinasiId)
                    runOnUiThread {
                        if (success) {
                            Toast.makeText(this@DetailDestinasiActivity, "Destinasi berhasil dihapus", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@DetailDestinasiActivity, "Gagal menghapus destinasi", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadDestinasiDetail()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}