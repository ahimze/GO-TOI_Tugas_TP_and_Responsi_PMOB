package com.ahim.go_toiversiawal

import ToiletModel
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ahim.go_toiversiawal.databinding.ItemToiletBinding

class ToiletAdapter(
    private val list: List<ToiletModel>,
    private val userLat: Double,
    private val userLng: Double
) : RecyclerView.Adapter<ToiletAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemToiletBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemToiletBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val context = holder.itemView.context

        // =====================
        // DATA UTAMA
        // =====================
        holder.binding.tvName.text = item.name
        holder.binding.tvSchedule.text = "Jadwal: ${item.schedule}"
        holder.binding.tvDistance.text =
            "Jarak: ${calculateDistance(item.lat, item.lng)}"

        // =====================
        // GAMBAR TOILET
        // =====================
        val imageResId = context.resources.getIdentifier(
            item.imageName,
            "drawable",
            context.packageName
        )

        holder.binding.imgToilet.setImageResource(
            if (imageResId != 0) imageResId else R.drawable.ic_uad
        )

        // =====================
        // BUTTON KUNJUNGI (DETAIL)
        // =====================
        holder.binding.btnVisit.setOnClickListener {
            val intent = Intent(context, DetailToiletActivity::class.java)
            intent.putExtra("toiletId", item.id)
            context.startActivity(intent)
        }

        // =====================
        // BUTTON TRACK (GOOGLE MAPS)
        // =====================
        holder.binding.btnTrack.setOnClickListener {
            val uri = Uri.parse("google.navigation:q=${item.lat},${item.lng}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.google.android.apps.maps")

            // Cegah crash jika Maps tidak terinstall
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        }
        // ⭐ RATING AVG
        holder.binding.tvRating.text =
            "⭐ ${String.format("%.1f", item.ratingAvg)}"

    }

    override fun getItemCount(): Int = list.size

    // =====================
    // HITUNG JARAK USER → TOILET
    // =====================
    private fun calculateDistance(lat: Double, lng: Double): String {
        val userLocation = Location("user").apply {
            latitude = userLat
            longitude = userLng
        }

        val toiletLocation = Location("toilet").apply {
            latitude = lat
            longitude = lng
        }

        val distance = userLocation.distanceTo(toiletLocation)

        return if (distance < 1000) {
            "${distance.toInt()} m"
        } else {
            String.format("%.2f km", distance / 1000)
        }
    }
}
