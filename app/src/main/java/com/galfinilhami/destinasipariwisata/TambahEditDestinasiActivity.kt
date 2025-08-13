package com.galfinilhami.destinasipariwisata

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch

class TambahEditDestinasiActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etLokasi: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var etHarga: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var spinnerKategori: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button
    private lateinit var btnPilihGambar: Button
    private lateinit var imgPreview: ImageView
    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText

    private lateinit var firebaseRepository: FirebaseRepository
    private var destinasiId: String = ""
    private var isEditMode = false
    private var selectedImageUri: Uri? = null
    private var currentImageUrl: String = ""

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            selectedImageUri?.let { uri ->
                imgPreview.setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_edit_destinasi)

        initViews()
        setupToolbar()
        setupSpinner()

        firebaseRepository = FirebaseRepository(this)

        // Check if this is edit mode
        destinasiId = intent.getStringExtra("destinasi_id") ?: ""
        isEditMode = destinasiId.isNotEmpty()

        if (isEditMode) {
            loadDestinasiData()
            supportActionBar?.title = "Edit Destinasi"
        } else {
            supportActionBar?.title = "Tambah Destinasi"
        }

        setupClickListeners()
    }

    private fun initViews() {
        etNama = findViewById(R.id.etNama)
        etLokasi = findViewById(R.id.etLokasi)
        etDeskripsi = findViewById(R.id.etDeskripsi)
        etHarga = findViewById(R.id.etHarga)
        ratingBar = findViewById(R.id.ratingBar)
        spinnerKategori = findViewById(R.id.spinnerKategori)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnBatal = findViewById(R.id.btnBatal)
        btnPilihGambar = findViewById(R.id.btnPilihGambar)
        imgPreview = findViewById(R.id.imgPreview)
        etLatitude = findViewById(R.id.etLatitude)
        etLongitude = findViewById(R.id.etLongitude)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupSpinner() {
        val kategori = arrayOf("Alam", "Sejarah", "Budaya", "Bahari", "Kuliner", "Adventure")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategori)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKategori.adapter = adapter
    }

    private fun loadDestinasiData() {
        lifecycleScope.launch {
            val destinasi = firebaseRepository.getDestinasi(destinasiId)
            destinasi?.let {
                etNama.setText(it.nama)
                etLokasi.setText(it.lokasi)
                etDeskripsi.setText(it.deskripsi)
                etHarga.setText(if (it.harga > 0) it.harga.toString() else "")
                ratingBar.rating = it.rating
                currentImageUrl = it.gambar
                
                // Load coordinates if available
                if (it.latitude != 0.0) etLatitude.setText(it.latitude.toString())
                if (it.longitude != 0.0) etLongitude.setText(it.longitude.toString())

                // Load existing image
                if (it.gambar.isNotEmpty()) {
                    Glide.with(this@TambahEditDestinasiActivity)
                        .load(it.gambar)
                        .into(imgPreview)
                }

                // Set spinner selection
                val adapter = spinnerKategori.adapter as ArrayAdapter<String>
                val position = adapter.getPosition(it.kategori)
                if (position >= 0) {
                    spinnerKategori.setSelection(position)
                }
            }
        }
    }

    private fun setupClickListeners() {
        btnSimpan.setOnClickListener {
            simpanDestinasi()
        }

        btnBatal.setOnClickListener {
            finish()
        }

        btnPilihGambar.setOnClickListener {
            pilihGambar()
        }
    }

    private fun pilihGambar() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        imagePickerLauncher.launch(intent)
    }

    private fun simpanDestinasi() {
        val nama = etNama.text.toString().trim()
        val lokasi = etLokasi.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()
        val hargaText = etHarga.text.toString().trim()
        val rating = ratingBar.rating
        val kategori = spinnerKategori.selectedItem.toString()
        val latitudeText = etLatitude.text.toString().trim()
        val longitudeText = etLongitude.text.toString().trim()

        // Validasi input
        if (nama.isEmpty()) {
            etNama.error = "Nama destinasi harus diisi"
            return
        }
        if (lokasi.isEmpty()) {
            etLokasi.error = "Lokasi harus diisi"
            return
        }
        if (deskripsi.isEmpty()) {
            etDeskripsi.error = "Deskripsi harus diisi"
            return
        }

        val harga = try {
            if (hargaText.isEmpty()) 0.0 else hargaText.toDouble()
        } catch (e: NumberFormatException) {
            etHarga.error = "Format harga tidak valid"
            return
        }
        
        // Parse coordinates (optional)
        val latitude = try {
            if (latitudeText.isEmpty()) 0.0 else latitudeText.toDouble()
        } catch (e: NumberFormatException) {
            etLatitude.error = "Format latitude tidak valid"
            return
        }
        
        val longitude = try {
            if (longitudeText.isEmpty()) 0.0 else longitudeText.toDouble()
        } catch (e: NumberFormatException) {
            etLongitude.error = "Format longitude tidak valid"
            return
        }
        
        // Validate coordinates if provided
        if ((latitude != 0.0 || longitude != 0.0) && 
            (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180)) {
            if (latitude < -90 || latitude > 90) {
                etLatitude.error = "Latitude harus antara -90 dan 90"
            }
            if (longitude < -180 || longitude > 180) {
                etLongitude.error = "Longitude harus antara -180 dan 180"
            }
            return
        }

        btnSimpan.isEnabled = false
        btnSimpan.text = "Menyimpan..."

        lifecycleScope.launch {
            var imageUrl = currentImageUrl

            // Convert gambar ke base64 jika ada
            selectedImageUri?.let { uri ->
                val base64Image = firebaseRepository.convertImageToBase64(uri)
                if (base64Image != null) {
                    imageUrl = base64Image
                }
            }

            val destinasi = Destinasi(
                id = 0,
                nama = nama,
                lokasi = lokasi,
                deskripsi = deskripsi,
                harga = harga,
                rating = rating,
                kategori = kategori,
                gambar = imageUrl,
                latitude = latitude,
                longitude = longitude,
                documentId = destinasiId
            )

            val success = if (isEditMode) {
                firebaseRepository.updateDestinasi(destinasiId, destinasi)
            } else {
                firebaseRepository.addDestinasi(destinasi) != null
            }

            runOnUiThread {
                btnSimpan.isEnabled = true
                btnSimpan.text = "Simpan"

                if (success) {
                    val message = if (isEditMode) "Destinasi berhasil diperbarui" else "Destinasi berhasil ditambahkan"
                    Toast.makeText(this@TambahEditDestinasiActivity, message, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val message = if (isEditMode) "Gagal memperbarui destinasi" else "Gagal menambahkan destinasi"
                    Toast.makeText(this@TambahEditDestinasiActivity, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}