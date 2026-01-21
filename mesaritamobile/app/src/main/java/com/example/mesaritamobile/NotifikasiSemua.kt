package com.example.mesaritamobile

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class NotifikasiSemua : AppCompatActivity() {

    // ===== DATA CLASS =====
    data class NotifikasiItem(
        val id: Int,
        val nama: String,
        val pesan: String,
        val detail: String,
        val waktu: String,
        val tipe: String, // tepat_waktu, terlambat, alpha, sakit, rapor
        val kategori: String, // guru, siswa
        val jamKe: Int = 0 // 0 = semua jam, 1-10 = jam ke tertentu
    )

    // ===== ADAPTER =====
    inner class NotifikasiAdapter(
        private val listNotifikasi: List<NotifikasiItem>
    ) : RecyclerView.Adapter<NotifikasiAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val textAlert: TextView = view.findViewById(R.id.text_alert)
            val jamNotifikasi: TextView = view.findViewById(R.id.jam_notifikasi)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_notif_semua, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val notif = listNotifikasi[position]

            holder.textAlert.text = "${notif.nama}: ${notif.pesan}"
            holder.jamNotifikasi.text = "${notif.waktu} (Jam ke-${notif.jamKe})"

            holder.itemView.setOnClickListener {
                // Panggil fungsi untuk menampilkan popup
                showDetailPopup(notif)
            }
        }

        override fun getItemCount(): Int = listNotifikasi.size
    }

    // ===== COMPONENTS =====
    private lateinit var rvHariIni: RecyclerView
    private lateinit var rvKemarin: RecyclerView
    private lateinit var rvBulanLalu: RecyclerView
    private lateinit var layoutSemua: LinearLayout
    private lateinit var layoutJamKe: LinearLayout
    private lateinit var tvPilihKelas: TextView
    private lateinit var tvJamKe: TextView
    private lateinit var btnDropdownJamKe: ImageButton
    private lateinit var tvHariIni: TextView
    private lateinit var tvKemarin: TextView
    private lateinit var tvBulanLalu: TextView

    // ===== STATE =====
    private var filterKategori = "Semua"
    private var filterJamKe: Int = 0 // 0 = semua, 1-10 = jam ke tertentu
    private var isFilterSemuaActive = true

    // ===== DUMMY DATA =====
    private val semuaNotifikasi = listOf(
        NotifikasiItem(1, "Pak Ahmad", "Hadir tepat waktu", "Matematika - XII RPL 1", "07:30", "tepat_waktu", "guru", 1),
        NotifikasiItem(2, "Bu Siti", "Terlambat 15 menit", "Bahasa Inggris - XII TKJ 2", "09:15", "terlambat", "guru", 2),
        NotifikasiItem(3, "XII Mekatronika 1", "3 siswa alpha", "Pelajaran Fisika", "11:00", "alpha", "siswa", 3),
        NotifikasiItem(4, "Andi Wijaya", "Sakit dengan surat dokter", "XII RPL 2", "08:45", "sakit", "siswa", 2),
        NotifikasiItem(5, "Pak Budi", "Hadir tepat waktu", "Kimia - XII IPA 1", "07:30", "tepat_waktu", "guru", 1),
        NotifikasiItem(6, "Citra Dewi", "Izin keluarga", "XII IPS 2", "10:30", "alpha", "siswa", 4),
        NotifikasiItem(7, "Dewi Lestari", "Sakit panas", "XII RPL 3", "10:45", "sakit", "siswa", 4),
        NotifikasiItem(8, "Pak Eko", "Hadir tepat waktu", "Pemrograman - XII RPL 2", "07:30", "tepat_waktu", "guru", 1),
        NotifikasiItem(9, "Fajar Ramadan", "Terlambat 20 menit", "XII TKJ 1", "08:50", "terlambat", "siswa", 2),
        NotifikasiItem(10, "Sistem", "Rapor kehadiran tersedia", "Bulan Desember 2024", "16:30", "rapor", "guru", 7)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.notifikasi_semua)

        initViews()
        setupRecyclerViews()
        setupFilterActions()
        setupFooterNavigation()
        setupDateFilter()
        setupJenisFilter()
        filterData()
    }

    private fun initViews() {
        // RecyclerViews
        rvHariIni = findViewById(R.id.rvNotifHariIni)
        rvKemarin = findViewById(R.id.rvNotifKemarin)
        rvBulanLalu = findViewById(R.id.rvNotifBulanLalu)

        // Filter components
        layoutSemua = findViewById(R.id.icon_notif_belum)
        layoutJamKe = findViewById(R.id.icon_notif_semua)
        tvPilihKelas = findViewById(R.id.tvPilihKelas)
        tvJamKe = findViewById(R.id.tvJamKe)
        btnDropdownJamKe = findViewById(R.id.btnDropdownJamKe)

        // Section titles
        tvHariIni = findViewById(R.id.tvHariIni)
        tvKemarin = findViewById(R.id.tvKemarin)
        tvBulanLalu = findViewById(R.id.tvBulanLalu)
    }

    private fun setupRecyclerViews() {
        rvHariIni.layoutManager = LinearLayoutManager(this)
        rvKemarin.layoutManager = LinearLayoutManager(this)
        rvBulanLalu.layoutManager = LinearLayoutManager(this)

        // Set minimal height agar tidak crash
        rvHariIni.minimumHeight = 300
        rvKemarin.minimumHeight = 200
        rvBulanLalu.minimumHeight = 120
    }

    // ===== FUNGSI UNTUK MENAMPILKAN POPUP DETAIL =====
    private fun showDetailPopup(notif: NotifikasiItem) {
        // Inflate layout popup
        val dialogView = LayoutInflater.from(this).inflate(R.layout.pop_up_detail_notif_tepat_waktu, null)

        // Setup komponen popup
        val textViewNama = dialogView.findViewById<TextView>(R.id.textViewNama)
        val textViewTanggal = dialogView.findViewById<TextView>(R.id.textViewTanggal)
        val textViewDetail = dialogView.findViewById<TextView>(R.id.textViewDetail)
        val btnTutup = dialogView.findViewById<Button>(R.id.btnTutup)

        // Buat dialog dengan AlertDialog.Builder
        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setView(dialogView)

        val dialog = dialogBuilder.create()

        // Set dialog agar transparan dan full screen
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        // Set tanggal sesuai dengan data (gunakan tanggal hari ini sebagai contoh)
        val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
        val today = Calendar.getInstance().time
        val formattedDate = dateFormat.format(today)

        // Atur data sesuai tipe notifikasi
        when (notif.tipe) {
            "tepat_waktu" -> {
                textViewNama.text = notif.nama
                textViewTanggal.text = formattedDate
                textViewDetail.text = """
                    Status: Tepat Waktu
                    Waktu: ${notif.waktu}
                    Role: ${if (notif.kategori == "guru") "Guru" else "Siswa"}
                    Keterangan: Hadir
                    Mata Pelajaran: ${notif.detail}
                    Jam ke: ${notif.jamKe}
                """.trimIndent()
            }
            "terlambat" -> {
                textViewNama.text = notif.nama
                textViewTanggal.text = formattedDate
                textViewDetail.text = """
                    Status: Terlambat
                    Waktu: ${notif.waktu}
                    Role: ${if (notif.kategori == "guru") "Guru" else "Siswa"}
                    Keterangan: Terlambat
                    Detail: ${notif.pesan}
                    Jam ke: ${notif.jamKe}
                """.trimIndent()
            }
            "alpha" -> {
                textViewNama.text = notif.nama
                textViewTanggal.text = formattedDate
                textViewDetail.text = """
                    Status: Alpha/Tidak Hadir
                    Waktu: ${notif.waktu}
                    Role: ${if (notif.kategori == "guru") "Guru" else "Siswa"}
                    Keterangan: Tidak Hadir
                    Detail: ${notif.pesan}
                    Jam ke: ${notif.jamKe}
                """.trimIndent()
            }
            "sakit" -> {
                textViewNama.text = notif.nama
                textViewTanggal.text = formattedDate
                textViewDetail.text = """
                    Status: Sakit
                    Waktu: ${notif.waktu}
                    Role: ${if (notif.kategori == "guru") "Guru" else "Siswa"}
                    Keterangan: Sakit
                    Detail: ${notif.pesan}
                    Jam ke: ${notif.jamKe}
                """.trimIndent()
            }
            "rapor" -> {
                textViewNama.text = notif.nama
                textViewTanggal.text = formattedDate
                textViewDetail.text = """
                    Status: Rapor Kehadiran
                    Waktu: ${notif.waktu}
                    Keterangan: Rapor Tersedia
                    Detail: ${notif.detail}
                    Jam ke: ${notif.jamKe}
                """.trimIndent()
            }
        }

        // Setup tombol tutup
        btnTutup.setOnClickListener {
            dialog.dismiss()
        }

        // Tampilkan dialog
        dialog.show()
    }

    private fun setupFilterActions() {
        // FILTER: SEMUA vs JAM KE
        layoutSemua.setOnClickListener {
            activateSemuaFilter()
        }

        layoutJamKe.setOnClickListener {
            activateJamKeFilter()
        }

        // Setup dropdown Jam Ke
        btnDropdownJamKe.setOnClickListener {
            showJamKePopupMenu()
        }

        tvJamKe.setOnClickListener {
            showJamKePopupMenu()
        }

        // Set awal: "Semua" aktif
        activateSemuaFilter()

        // FILTER: Pilih Kelas/Jurusan
        tvPilihKelas.setOnClickListener {
            showKelasJurusanDialog()
        }

        // Arrow kelas
        findViewById<ImageButton>(R.id.btnArrowKelas).setOnClickListener {
            showKelasJurusanDialog()
        }
    }

    private fun activateSemuaFilter() {
        isFilterSemuaActive = true
        layoutSemua.setBackgroundResource(R.drawable.rectangle_86)
        layoutJamKe.background = null
        tvJamKe.text = "Jam ke-"
        filterJamKe = 0
        updateSectionTitles()
        filterData()
    }

    private fun activateJamKeFilter() {
        isFilterSemuaActive = false
        layoutJamKe.setBackgroundResource(R.drawable.rectangle_86)
        layoutSemua.background = null

        // Jika belum memilih jam ke, tampilkan popup
        if (tvJamKe.text == "Jam ke-" || tvJamKe.text == "Jam ke-") {
            showJamKePopupMenu()
        } else {
            filterData()
        }
    }

    private fun showJamKePopupMenu() {
        val popupMenu = PopupMenu(this, btnDropdownJamKe)
        val menu = popupMenu.menu

        // Tambahkan pilihan Jam ke 1 sampai 10
        for (i in 1..10) {
            menu.add(0, i, 0, "Jam ke $i")
        }

        popupMenu.setOnMenuItemClickListener { item ->
            val jamKe = item.itemId
            filterJamKe = jamKe
            tvJamKe.text = "Jam ke $jamKe"

            // Aktifkan filter Jam Ke
            activateJamKeFilter()

            true
        }

        popupMenu.show()
    }

    private fun setupDateFilter() {
        val btnCalendar = findViewById<ImageButton>(R.id.btnCalendar)
        val tvTanggal = findViewById<TextView>(R.id.tvTanggal)

        // Set tanggal hari ini
        val currentDate = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
        tvTanggal.text = dateFormat.format(currentDate.time)

        btnCalendar.setOnClickListener {
            showDatePickerDialog(tvTanggal)
        }

        tvTanggal.setOnClickListener {
            showDatePickerDialog(tvTanggal)
        }
    }

    private fun showDatePickerDialog(tvTanggal: TextView) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
                tvTanggal.text = dateFormat.format(selectedDate.time)

                // Filter data berdasarkan tanggal
                Toast.makeText(this, "Filter tanggal: ${tvTanggal.text}", Toast.LENGTH_SHORT).show()
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun setupJenisFilter() {
        val btnArrowFilter = findViewById<ImageButton>(R.id.btnArrowFilter)
        val tvFilter = findViewById<TextView>(R.id.tvFilter)

        btnArrowFilter.setOnClickListener {
            showJenisPopupMenu(tvFilter)
        }

        tvFilter.setOnClickListener {
            showJenisPopupMenu(tvFilter)
        }
    }

    private fun showJenisPopupMenu(tvFilter: TextView) {
        val jenisList = arrayOf("Semua", "Guru", "Siswa", "Tepat Waktu", "Terlambat", "Alpha", "Sakit", "Rapor")

        AlertDialog.Builder(this)
            .setTitle("Pilih Jenis Notifikasi")
            .setItems(jenisList) { _, which ->
                val selected = jenisList[which]
                tvFilter.text = selected
                filterKategori = selected
                filterData()
                Toast.makeText(this, "Filter: $selected", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun setupFooterNavigation() {
        try {
            // HOME
            findViewById<ImageButton>(R.id.btnHome).setOnClickListener {
                startActivity(Intent(this, Dashboard::class.java))
                finish()
            }

            // CONTACTS
            findViewById<ImageButton>(R.id.btnContacts).setOnClickListener {
                startActivity(Intent(this, TotalSiswa::class.java))
                finish()
            }

            // CHART
            findViewById<ImageButton>(R.id.btnChart).setOnClickListener {
                startActivity(Intent(this, RiwayatKehadiranSiswa::class.java))
                finish()
            }

            // NOTIFICATIONS (sudah di halaman ini)
            findViewById<ImageButton>(R.id.btnNotif).setOnClickListener {
                // Refresh data
                filterData()
                Toast.makeText(this, "Notifikasi direfresh", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun filterData() {
        var filteredList = semuaNotifikasi

        // Filter berdasarkan kategori/jenis
        filteredList = when (filterKategori) {
            "Guru" -> filteredList.filter { it.kategori == "guru" }
            "Siswa" -> filteredList.filter { it.kategori == "siswa" }
            "Tepat Waktu" -> filteredList.filter { it.tipe == "tepat_waktu" }
            "Terlambat" -> filteredList.filter { it.tipe == "terlambat" }
            "Alpha" -> filteredList.filter { it.tipe == "alpha" }
            "Sakit" -> filteredList.filter { it.tipe == "sakit" }
            "Rapor" -> filteredList.filter { it.tipe == "rapor" }
            else -> filteredList
        }

        // Filter berdasarkan jam ke jika aktif
        if (!isFilterSemuaActive && filterJamKe > 0) {
            filteredList = filteredList.filter { it.jamKe == filterJamKe }
        }

        // Pisahkan data berdasarkan waktu (sederhana saja untuk contoh)
        val hariIniList = filteredList.take(4)
        val kemarinList = filteredList.drop(4).take(3)
        val bulanLaluList = filteredList.drop(7)

        // Update adapters
        rvHariIni.adapter = NotifikasiAdapter(hariIniList)
        rvKemarin.adapter = NotifikasiAdapter(kemarinList)
        rvBulanLalu.adapter = NotifikasiAdapter(bulanLaluList)

        // Update visibility berdasarkan data
        updateSectionVisibility(hariIniList, kemarinList, bulanLaluList)
    }

    private fun updateSectionVisibility(
        hariIniList: List<NotifikasiItem>,
        kemarinList: List<NotifikasiItem>,
        bulanLaluList: List<NotifikasiItem>
    ) {
        if (hariIniList.isEmpty()) {
            tvHariIni.visibility = View.GONE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollHariIni).visibility = View.GONE
        } else {
            tvHariIni.visibility = View.VISIBLE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollHariIni).visibility = View.VISIBLE
        }

        if (kemarinList.isEmpty()) {
            tvKemarin.visibility = View.GONE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollKemarin).visibility = View.GONE
        } else {
            tvKemarin.visibility = View.VISIBLE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollKemarin).visibility = View.VISIBLE
        }

        if (bulanLaluList.isEmpty()) {
            tvBulanLalu.visibility = View.GONE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollBulanLalu).visibility = View.GONE
        } else {
            tvBulanLalu.visibility = View.VISIBLE
            findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollBulanLalu).visibility = View.VISIBLE
        }
    }

    private fun updateSectionTitles() {
        if (filterJamKe > 0 && !isFilterSemuaActive) {
            tvHariIni.text = "Jam ke $filterJamKe (Hari Ini)"
            tvKemarin.text = "Jam ke $filterJamKe (Kemarin)"
            tvBulanLalu.text = "Jam ke $filterJamKe (Bulan Lalu)"
        } else {
            tvHariIni.text = "Hari Ini"
            tvKemarin.text = "Kemarin"
            tvBulanLalu.text = "Bulan Lalu"
        }
    }

    private fun showKelasJurusanDialog() {
        val kelasJurusan = arrayOf(
            "Semua Kelas",
            "X RPL 1", "X RPL 2", "X RPL 3",
            "XI RPL 1", "XI RPL 2", "XI RPL 3",
            "XII RPL 1", "XII RPL 2", "XII RPL 3"
        )

        AlertDialog.Builder(this)
            .setTitle("Pilih Kelas/Jurusan")
            .setItems(kelasJurusan) { _, which ->
                val selected = kelasJurusan[which]
                tvPilihKelas.text = selected
                Toast.makeText(this, "Filter: $selected", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}