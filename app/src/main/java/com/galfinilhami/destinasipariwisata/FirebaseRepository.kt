package com.galfinilhami.destinasipariwisata

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.InputStream

class FirebaseRepository(private val context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val destinasiCollection = db.collection("destinasi")
    
    companion object {
        private const val COLLECTION_NAME = "destinasi"
        private const val MAX_IMAGE_SIZE = 800 // Max width/height in pixels
        private const val JPEG_QUALITY = 70 // Compression quality
    }

    suspend fun addDestinasi(destinasi: Destinasi): String? {
        return try {
            // Add timestamp for sorting
            val destinasiWithTimestamp = destinasi.copy(
                documentId = "", // Will be set by Firestore
                // Add created timestamp
            )
            val docRef = destinasiCollection.add(
                mapOf(
                    "nama" to destinasi.nama,
                    "lokasi" to destinasi.lokasi,
                    "deskripsi" to destinasi.deskripsi,
                    "harga" to destinasi.harga,
                    "rating" to destinasi.rating,
                    "kategori" to destinasi.kategori,
                    "gambar" to destinasi.gambar,
                    "latitude" to destinasi.latitude,
                    "longitude" to destinasi.longitude,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            docRef.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getAllDestinasi(): List<Destinasi> {
        return try {
            val snapshot = destinasiCollection
                .orderBy("createdAt", Query.Direction.DESCENDING) // Show newest first
                .get()
                .await()
            
            snapshot.documents.mapNotNull { doc ->
                val data = doc.data
                if (data != null) {
                    Destinasi(
                        id = 0,
                        nama = data["nama"] as? String ?: "",
                        lokasi = data["lokasi"] as? String ?: "",
                        deskripsi = data["deskripsi"] as? String ?: "",
                        harga = (data["harga"] as? Number)?.toDouble() ?: 0.0,
                        rating = (data["rating"] as? Number)?.toFloat() ?: 0.0f,
                        kategori = data["kategori"] as? String ?: "",
                        gambar = data["gambar"] as? String ?: "",
                        latitude = (data["latitude"] as? Number)?.toDouble() ?: 0.0,
                        longitude = (data["longitude"] as? Number)?.toDouble() ?: 0.0,
                        documentId = doc.id
                    )
                } else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getDestinasi(id: String): Destinasi? {
        return try {
            val doc = destinasiCollection.document(id).get().await()
            val data = doc.data
            if (data != null) {
                Destinasi(
                    id = 0,
                    nama = data["nama"] as? String ?: "",
                    lokasi = data["lokasi"] as? String ?: "",
                    deskripsi = data["deskripsi"] as? String ?: "",
                    harga = (data["harga"] as? Number)?.toDouble() ?: 0.0,
                    rating = (data["rating"] as? Number)?.toFloat() ?: 0.0f,
                    kategori = data["kategori"] as? String ?: "",
                    gambar = data["gambar"] as? String ?: "",
                    latitude = (data["latitude"] as? Number)?.toDouble() ?: 0.0,
                    longitude = (data["longitude"] as? Number)?.toDouble() ?: 0.0,
                    documentId = id
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateDestinasi(id: String, destinasi: Destinasi): Boolean {
        return try {
            val updateData = mapOf(
                "nama" to destinasi.nama,
                "lokasi" to destinasi.lokasi,
                "deskripsi" to destinasi.deskripsi,
                "harga" to destinasi.harga,
                "rating" to destinasi.rating,
                "kategori" to destinasi.kategori,
                "gambar" to destinasi.gambar,
                "latitude" to destinasi.latitude,
                "longitude" to destinasi.longitude,
                "updatedAt" to System.currentTimeMillis()
            )
            destinasiCollection.document(id).update(updateData).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteDestinasi(id: String): Boolean {
        return try {
            destinasiCollection.document(id).delete().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun searchDestinasi(query: String): List<Destinasi> {
        return try {
            // Firestore doesn't support full-text search, so we'll get all and filter locally
            val allDestinasi = getAllDestinasi()
            allDestinasi.filter { destinasi ->
                destinasi.nama.contains(query, ignoreCase = true) ||
                destinasi.lokasi.contains(query, ignoreCase = true) ||
                destinasi.kategori.contains(query, ignoreCase = true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun convertImageToBase64(imageUri: Uri): String? {
        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(imageUri)!!
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            
            // Resize image to reduce size
            val resizedBitmap = resizeBitmap(bitmap, MAX_IMAGE_SIZE)
            
            // Convert to base64
            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            val byteArray = outputStream.toByteArray()
            
            "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun resizeBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }
        
        val scaleFactor = if (width > height) {
            maxSize.toFloat() / width.toFloat()
        } else {
            maxSize.toFloat() / height.toFloat()
        }
        
        val newWidth = (width * scaleFactor).toInt()
        val newHeight = (height * scaleFactor).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
    
    // Helper functions for sample data coordinates (famous Indonesian destinations)
    private fun getSampleLatitude(nama: String): Double {
        return when (nama) {
            "Borobudur" -> -7.6079
            "Raja Ampat" -> -0.2315
            "Danau Toba" -> 2.6845
            "Taman Nasional Komodo" -> -8.5539
            "Malioboro" -> -7.7926
            else -> 0.0
        }
    }
    
    private fun getSampleLongitude(nama: String): Double {
        return when (nama) {
            "Borobudur" -> 110.2038
            "Raja Ampat" -> 130.5256
            "Danau Toba" -> 98.8756
            "Taman Nasional Komodo" -> 119.4888
            "Malioboro" -> 110.3668
            else -> 0.0
        }
    }

    suspend fun initializeSampleData() {
        try {
            val snapshot = destinasiCollection.limit(1).get().await()
            if (snapshot.isEmpty) {
                val sampleData = listOf(
                    Destinasi(0, "Borobudur", "Magelang, Jawa Tengah", "Candi Buddha terbesar di dunia yang merupakan warisan dunia UNESCO", 50000.0, 4.8f, "Sejarah", ""),
                    Destinasi(0, "Raja Ampat", "Papua Barat", "Surga diving dengan keanekaragaman hayati laut terbaik di dunia", 2000000.0, 4.9f, "Bahari", ""),
                    Destinasi(0, "Danau Toba", "Sumatera Utara", "Danau vulkanik terbesar di Indonesia dengan pemandangan yang memukau", 0.0, 4.7f, "Alam", ""),
                    Destinasi(0, "Taman Nasional Komodo", "Nusa Tenggara Timur", "Habitat asli komodo dan keindahan alam yang luar biasa", 150000.0, 4.8f, "Alam", ""),
                    Destinasi(0, "Malioboro", "Yogyakarta", "Jalan legendaris dengan berbagai kuliner dan budaya Jogja", 0.0, 4.5f, "Budaya", "")
                )
                
                sampleData.forEach { destinasi ->
                    val sampleWithCoords = mapOf(
                        "nama" to destinasi.nama,
                        "lokasi" to destinasi.lokasi,
                        "deskripsi" to destinasi.deskripsi,
                        "harga" to destinasi.harga,
                        "rating" to destinasi.rating,
                        "kategori" to destinasi.kategori,
                        "gambar" to destinasi.gambar,
                        "latitude" to getSampleLatitude(destinasi.nama),
                        "longitude" to getSampleLongitude(destinasi.nama),
                        "createdAt" to System.currentTimeMillis()
                    )
                    destinasiCollection.add(sampleWithCoords).await()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}