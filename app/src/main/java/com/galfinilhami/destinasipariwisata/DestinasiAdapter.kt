package com.galfinilhami.destinasipariwisata

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.*

class DestinasiAdapter(
    private val destinasiList: List<Destinasi>,
    private val onItemClick: (Destinasi) -> Unit
) : RecyclerView.Adapter<DestinasiAdapter.DestinasiViewHolder>() {

    class DestinasiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvLokasi: TextView = itemView.findViewById(R.id.tvLokasi)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHarga)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val imgDestinasi: ImageView = itemView.findViewById(R.id.imgDestinasi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinasiViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destinasi, parent, false)
        return DestinasiViewHolder(view)
    }

    override fun onBindViewHolder(holder: DestinasiViewHolder, position: Int) {
        val destinasi = destinasiList[position]

        holder.tvNama.text = destinasi.nama
        holder.tvLokasi.text = destinasi.lokasi
        holder.tvKategori.text = destinasi.kategori
        holder.ratingBar.rating = destinasi.rating
        holder.tvRating.text = "${destinasi.rating}/5.0"

        // Format harga
        val hargaText = if (destinasi.harga > 0) {
            val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            format.format(destinasi.harga)
        } else {
            "Gratis"
        }
        holder.tvHarga.text = hargaText

        // Set click listener
        holder.itemView.setOnClickListener {
            onItemClick(destinasi)
        }

        // Load image with Glide (supports base64) or use default based on category
        if (destinasi.gambar.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(destinasi.gambar) // Glide automatically handles base64 data URLs
                .placeholder(getDefaultImageResource(destinasi.kategori))
                .error(getDefaultImageResource(destinasi.kategori))
                .into(holder.imgDestinasi)
        } else {
            holder.imgDestinasi.setImageResource(getDefaultImageResource(destinasi.kategori))
        }
    }

    override fun getItemCount(): Int = destinasiList.size

    private fun getDefaultImageResource(kategori: String): Int {
        return when (kategori.lowercase()) {
            "sejarah" -> R.drawable.ic_historical
            "alam" -> R.drawable.ic_nature
            "bahari" -> R.drawable.ic_beach
            "budaya" -> R.drawable.ic_culture
            else -> R.drawable.ic_beach
        }
    }
}