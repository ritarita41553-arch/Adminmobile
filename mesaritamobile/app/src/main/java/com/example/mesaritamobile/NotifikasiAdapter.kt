package com.example.mesaritamobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotifikasiAdapter(
    private val dataList: List<Map<String, String>>,
    private val isGuru: Boolean // true = Guru, false = Wali Kelas
) : RecyclerView.Adapter<NotifikasiAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtAlert: TextView = itemView.findViewById(R.id.text_alert)
        val txtJam: TextView = itemView.findViewById(R.id.jam_notifikasi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notif_semua, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = dataList[position]

        val type = data["type"] ?: ""
        val nama = data["nama"] ?: ""
        val detail = data["detail"] ?: ""
        val jam = data["time"] ?: ""

        // Pesan utama
        val pesan = if (isGuru) {
            "$nama"
        } else {
            when (type) {
                "alpha" -> "$nama tidak hadir (Alpha)"
                "izin" -> "$nama izin tidak masuk"
                "sakit" -> "$nama sakit"
                "terlambat" -> "$nama terlambat"
                else -> nama
            }
        }

        // Set ke view (WARNA DIATUR XML)
        holder.txtAlert.text = pesan
        holder.txtJam.text = jam
    }

    override fun getItemCount(): Int = dataList.size
}
