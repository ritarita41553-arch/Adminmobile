package com.example.mesaritamobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GuruAdapter(
    private var guruList: List<Guru>,
    private val onEditClick: (Guru, Int) -> Unit,
    private val onDeleteClick: (Guru, Int) -> Unit
) : RecyclerView.Adapter<GuruAdapter.GuruViewHolder>() {

    inner class GuruViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNo: TextView = itemView.findViewById(R.id.tvNo)
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvKode: TextView = itemView.findViewById(R.id.tvKode)
        val tvNip: TextView = itemView.findViewById(R.id.tvSandi) // Sandi = NIP
        val tvMapel: TextView = itemView.findViewById(R.id.tvMapel)
        val tvRole: TextView = itemView.findViewById(R.id.tvKeterangan)
        val btnEdit: View = itemView.findViewById(R.id.btnEdit)
        val btnHapus: View = itemView.findViewById(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuruViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_crud_guru, parent, false)
        return GuruViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuruViewHolder, position: Int) {
        val guru = guruList[position]

        // Set data ke view
        holder.tvNo.text = (position + 1).toString()
        holder.tvNama.text = guru.nama
        holder.tvKode.text = guru.kode
        holder.tvNip.text = guru.nip  // Tampilkan NIP asli
        holder.tvMapel.text = guru.mapel
        holder.tvRole.text = guru.role

        // Button Edit
        holder.btnEdit.setOnClickListener {
            onEditClick(guru, position)
        }

        // Button Hapus
        holder.btnHapus.setOnClickListener {
            onDeleteClick(guru, position)
        }
    }

    override fun getItemCount(): Int = guruList.size

    fun updateData(newList: List<Guru>) {
        (guruList as ArrayList<Guru>).clear()
        (guruList as ArrayList<Guru>).addAll(newList)
        notifyDataSetChanged()
    }

    fun filter(query: String): List<Guru> {
        return if (query.isEmpty()) {
            guruList
        } else {
            guruList.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.kode.contains(query, ignoreCase = true) ||
                        it.nip.contains(query, ignoreCase = true) ||
                        it.mapel.contains(query, ignoreCase = true) ||
                        it.role.contains(query, ignoreCase = true)
            }
        }
    }
}