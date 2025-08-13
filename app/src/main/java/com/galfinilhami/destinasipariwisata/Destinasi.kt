package com.galfinilhami.destinasipariwisata

data class Destinasi(
    val id: Long = 0,
    val nama: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val harga: Double = 0.0,
    val rating: Float = 0.0f,
    val kategori: String = "",
    val gambar: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val documentId: String = ""
) {
    // Empty constructor required for Firestore
    constructor() : this(0, "", "", "", 0.0, 0.0f, "", "", 0.0, 0.0, "")
    
    // Helper method to check if coordinates are valid
    fun hasValidCoordinates(): Boolean {
        return latitude != 0.0 && longitude != 0.0 &&
               latitude >= -90 && latitude <= 90 &&
               longitude >= -180 && longitude <= 180
    }
    
    // Helper method to get Maps URL
    fun getMapsUrl(): String {
        return if (hasValidCoordinates()) {
            "https://www.google.com/maps?q=$latitude,$longitude"
        } else ""
    }
    
    // Helper method to get Maps Intent URI
    fun getMapsIntentUri(): String {
        return if (hasValidCoordinates()) {
            "geo:$latitude,$longitude?q=$latitude,$longitude($nama)"
        } else ""
    }
}