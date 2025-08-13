package com.galfinilhami.destinasipariwisata
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "pariwisata.db"
        private const val TABLE_DESTINASI = "destinasi"

        // Kolom tabel
        private const val KEY_ID = "id"
        private const val KEY_NAMA = "nama"
        private const val KEY_LOKASI = "lokasi"
        private const val KEY_DESKRIPSI = "deskripsi"
        private const val KEY_HARGA = "harga"
        private const val KEY_RATING = "rating"
        private const val KEY_KATEGORI = "kategori"
        private const val KEY_GAMBAR = "gambar"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_DESTINASI + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAMA + " TEXT,"
                + KEY_LOKASI + " TEXT,"
                + KEY_DESKRIPSI + " TEXT,"
                + KEY_HARGA + " REAL,"
                + KEY_RATING + " REAL,"
                + KEY_KATEGORI + " TEXT,"
                + KEY_GAMBAR + " TEXT" + ")")
        db?.execSQL(createTable)

        // Insert data awal
        insertSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_DESTINASI")
        onCreate(db)
    }

    private fun insertSampleData(db: SQLiteDatabase?) {
        val sampleData = listOf(
            Destinasi(0, "Borobudur", "Magelang, Jawa Tengah", "Candi Buddha terbesar di dunia yang merupakan warisan dunia UNESCO", 50000.0, 4.8f, "Sejarah", ""),
            Destinasi(0, "Raja Ampat", "Papua Barat", "Surga diving dengan keanekaragaman hayati laut terbaik di dunia", 2000000.0, 4.9f, "Bahari", ""),
            Destinasi(0, "Danau Toba", "Sumatera Utara", "Danau vulkanik terbesar di Indonesia dengan pemandangan yang memukau", 0.0, 4.7f, "Alam", ""),
            Destinasi(0, "Taman Nasional Komodo", "Nusa Tenggara Timur", "Habitat asli komodo dan keindahan alam yang luar biasa", 150000.0, 4.8f, "Alam", ""),
            Destinasi(0, "Malioboro", "Yogyakarta", "Jalan legendaris dengan berbagai kuliner dan budaya Jogja", 0.0, 4.5f, "Budaya", "")
        )

        sampleData.forEach { destinasi ->
            val values = ContentValues().apply {
                put(KEY_NAMA, destinasi.nama)
                put(KEY_LOKASI, destinasi.lokasi)
                put(KEY_DESKRIPSI, destinasi.deskripsi)
                put(KEY_HARGA, destinasi.harga)
                put(KEY_RATING, destinasi.rating)
                put(KEY_KATEGORI, destinasi.kategori)
                put(KEY_GAMBAR, destinasi.gambar)
            }
            db?.insert(TABLE_DESTINASI, null, values)
        }
    }

    // CREATE
    fun addDestinasi(destinasi: Destinasi): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_NAMA, destinasi.nama)
        values.put(KEY_LOKASI, destinasi.lokasi)
        values.put(KEY_DESKRIPSI, destinasi.deskripsi)
        values.put(KEY_HARGA, destinasi.harga)
        values.put(KEY_RATING, destinasi.rating)
        values.put(KEY_KATEGORI, destinasi.kategori)
        values.put(KEY_GAMBAR, destinasi.gambar)

        val id = db.insert(TABLE_DESTINASI, null, values)
        db.close()
        return id
    }

    // READ
    fun getAllDestinasi(): List<Destinasi> {
        val destinasiList = mutableListOf<Destinasi>()
        val selectQuery = "SELECT * FROM $TABLE_DESTINASI ORDER BY $KEY_NAMA ASC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val destinasi = Destinasi(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                    nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                    lokasi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOKASI)),
                    deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESKRIPSI)),
                    harga = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HARGA)),
                    rating = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_RATING)),
                    kategori = cursor.getString(cursor.getColumnIndexOrThrow(KEY_KATEGORI)),
                    gambar = cursor.getString(cursor.getColumnIndexOrThrow(KEY_GAMBAR))
                )
                destinasiList.add(destinasi)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return destinasiList
    }

    // READ by ID
    fun getDestinasi(id: Long): Destinasi? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_DESTINASI,
            arrayOf(KEY_ID, KEY_NAMA, KEY_LOKASI, KEY_DESKRIPSI, KEY_HARGA, KEY_RATING, KEY_KATEGORI, KEY_GAMBAR),
            "$KEY_ID=?",
            arrayOf(id.toString()),
            null, null, null, null
        )

        return if (cursor.moveToFirst()) {
            val destinasi = Destinasi(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                lokasi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOKASI)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESKRIPSI)),
                harga = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HARGA)),
                rating = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_RATING)),
                kategori = cursor.getString(cursor.getColumnIndexOrThrow(KEY_KATEGORI)),
                gambar = cursor.getString(cursor.getColumnIndexOrThrow(KEY_GAMBAR))
            )
            cursor.close()
            db.close()
            destinasi
        } else {
            cursor.close()
            db.close()
            null
        }
    }

    // UPDATE
    fun updateDestinasi(destinasi: Destinasi): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_NAMA, destinasi.nama)
        values.put(KEY_LOKASI, destinasi.lokasi)
        values.put(KEY_DESKRIPSI, destinasi.deskripsi)
        values.put(KEY_HARGA, destinasi.harga)
        values.put(KEY_RATING, destinasi.rating)
        values.put(KEY_KATEGORI, destinasi.kategori)
        values.put(KEY_GAMBAR, destinasi.gambar)

        val result = db.update(TABLE_DESTINASI, values, "$KEY_ID=?", arrayOf(destinasi.id.toString()))
        db.close()
        return result
    }

    // DELETE
    fun deleteDestinasi(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_DESTINASI, "$KEY_ID=?", arrayOf(id.toString()))
        db.close()
    }

    // SEARCH
    fun searchDestinasi(query: String): List<Destinasi> {
        val destinasiList = mutableListOf<Destinasi>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_DESTINASI WHERE $KEY_NAMA LIKE ? OR $KEY_LOKASI LIKE ? OR $KEY_KATEGORI LIKE ?",
            arrayOf("%$query%", "%$query%", "%$query%")
        )

        if (cursor.moveToFirst()) {
            do {
                val destinasi = Destinasi(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                    nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                    lokasi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOKASI)),
                    deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESKRIPSI)),
                    harga = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HARGA)),
                    rating = cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_RATING)),
                    kategori = cursor.getString(cursor.getColumnIndexOrThrow(KEY_KATEGORI)),
                    gambar = cursor.getString(cursor.getColumnIndexOrThrow(KEY_GAMBAR))
                )
                destinasiList.add(destinasi)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return destinasiList
    }
}