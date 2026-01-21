package com.example.mesaritamobile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class Dashboard : AppCompatActivity() {

    private lateinit var tvTanggal: TextView
    private lateinit var tvJam: TextView
    private lateinit var tvTotalSiswa: TextView
    private lateinit var tvTotalGuru: TextView
    private lateinit var tvTotalJurusan: TextView
    private lateinit var tvTotalKelas: TextView
    private lateinit var tvHadir: TextView
    private lateinit var tvTerlambat: TextView
    private lateinit var tvIzin: TextView
    private lateinit var tvSakit: TextView
    private lateinit var tvAlpha: TextView
    private lateinit var barChart: BarChart
    private lateinit var tvDateCard: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = true
    private var lastUpdateTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dashboard)

        // ===== INISIALISASI VIEW =====
        tvTanggal = findViewById(R.id.textView9)   // tanggal header
        tvJam = findViewById(R.id.textView21)      // jam
        tvTotalSiswa = findViewById(R.id.textView12)
        tvTotalGuru = findViewById(R.id.textView16)
        tvTotalJurusan = findViewById(R.id.textView17)
        tvTotalKelas = findViewById(R.id.textView18)
        tvDateCard = findViewById(R.id.textView20) // tanggal di card riwayat

        // Inisialisasi statistik kehadiran
        tvHadir = findViewById(R.id.tvTepatWaktuDashboard)
        tvTerlambat = findViewById(R.id.tvTerlambatDashboard)
        tvIzin = findViewById(R.id.tvIzinDashboard)
        tvSakit = findViewById(R.id.tvSakitDashboard)
        tvAlpha = findViewById(R.id.tvAlphaDashboard)

        barChart = findViewById(R.id.barChartBulanan)

        updateTanggalJam()
        updateDataStatistik()

        // ===== NAVIGASI =====
        findViewById<ImageButton>(R.id.imageButton2).setOnClickListener {
            // HOME - sudah di dashboard, tidak perlu navigasi
        }

        findViewById<ImageButton>(R.id.imageButton3).setOnClickListener {
            startActivity(Intent(this, RekapKehadiranSiswa::class.java))
        }

        findViewById<ImageButton>(R.id.imageButton4).setOnClickListener {
            startActivity(Intent(this, StatistikKehadiran::class.java))
        }

        findViewById<ImageButton>(R.id.imageButton6).setOnClickListener {
            startActivity(Intent(this, NotifikasiSemua::class.java))
        }

        findViewById<ImageButton>(R.id.imageButton87).setOnClickListener {
            startActivity(Intent(this, RiwayatKehadiranSiswa::class.java))
        }

        findViewById<ImageButton>(R.id.imageView16).setOnClickListener {
            startActivity(Intent(this, TotalGuru::class.java))
        }

        findViewById<ImageButton>(R.id.imageView17).setOnClickListener {
            startActivity(Intent(this, TotalJurusan::class.java))
        }

        findViewById<ImageButton>(R.id.imageView18).setOnClickListener {
            startActivity(Intent(this, TotalKelas::class.java))
        }

        findViewById<ImageButton>(R.id.imageView6).setOnClickListener {
            startActivity(Intent(this, TotalSiswa::class.java))
        }
    }

    // ===== UPDATE DATA STATISTIK DINAMIS =====
    private fun updateDataStatistik() {
        // Data statistik
        val totalSiswa = Random.nextInt(80, 120)
        val totalGuru = Random.nextInt(10, 20)
        val totalJurusan = 5
        val totalKelas = Random.nextInt(8, 15)

        // Data kehadiran hari ini
        val hadir = Random.nextInt(60, totalSiswa - 20)
        val terlambat = Random.nextInt(5, 15)
        val izin = Random.nextInt(3, 10)
        val sakit = Random.nextInt(2, 8)
        val alpha = totalSiswa - (hadir + terlambat + izin + sakit)

        // Pastikan alpha tidak negatif
        val finalAlpha = if (alpha >= 0) alpha else 0

        // Update TextView
        tvTotalSiswa.text = totalSiswa.toString()
        tvTotalGuru.text = totalGuru.toString()
        tvTotalJurusan.text = totalJurusan.toString()
        tvTotalKelas.text = totalKelas.toString()

        // Update statistik kehadiran hari ini
        tvHadir.text = hadir.toString()
        tvTerlambat.text = terlambat.toString()
        tvIzin.text = izin.toString()
        tvSakit.text = sakit.toString()
        tvAlpha.text = finalAlpha.toString()

        // Update chart dengan data baru
        setupChartHariIni()
    }

    // ===== SETUP CHART DATA HARI INI =====
    private fun setupChartHariIni() {
        // Ambil data dari statistik yang sudah ada
        val hadir = tvHadir.text.toString().toIntOrNull() ?: 0
        val terlambat = tvTerlambat.text.toString().toIntOrNull() ?: 0
        val izin = tvIzin.text.toString().toIntOrNull() ?: 0
        val sakit = tvSakit.text.toString().toIntOrNull() ?: 0

        // Labels untuk 4 bar
        val labels = arrayOf("Hadir", "Terlambat", "Izin", "Sakit")

        // Data untuk 4 bar
        val entries = mutableListOf<BarEntry>()
        entries.add(BarEntry(0f, hadir.toFloat()))      // Bar 0: Hadir
        entries.add(BarEntry(1f, terlambat.toFloat()))  // Bar 1: Terlambat
        entries.add(BarEntry(2f, izin.toFloat()))       // Bar 2: Izin
        entries.add(BarEntry(3f, sakit.toFloat()))      // Bar 3: Sakit

        // Setup dataset dengan 1 set data saja
        val dataSet = BarDataSet(entries, "Kehadiran Hari Ini").apply {
            // Beri warna berbeda untuk setiap bar
            colors = listOf(
                Color.parseColor("#4CAF50"),  // Hijau - Hadir
                Color.parseColor("#FF9800"),  // Oranye - Terlambat
                Color.parseColor("#2196F3"),  // Biru - Izin
                Color.parseColor("#9C27B0")   // Ungu - Sakit
            )
            valueTextSize = 12f
            valueTextColor = Color.BLACK
        }

        // Setup BarData
        val barData = BarData(dataSet).apply {
            barWidth = 0.6f  // Lebar bar lebih besar karena cuma 4 bar
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString()
                }
            })
        }

        // Setup chart
        barChart.apply {
            data = barData
            description.isEnabled = false // Sembunyikan deskripsi default

            // X Axis - Label status
            xAxis.apply {
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return labels.getOrNull(value.toInt()) ?: ""
                    }
                }
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                labelCount = labels.size
                textSize = 11f
                axisMinimum = -0.5f  // Margin kiri
                axisMaximum = labels.size - 0.5f // Margin kanan
            }

            // Y Axis - Jumlah
            axisLeft.apply {
                axisMinimum = 0f
                granularity = 10f
                setDrawGridLines(true)
                textSize = 10f
                axisMaximum = (maxOf(hadir, terlambat, izin, sakit) + 10).toFloat()
            }

            axisRight.isEnabled = false

            // Legend
            legend.isEnabled = false  // Matikan legend karena label sudah ada di X-axis

            // Interaksi
            setTouchEnabled(true)
            setPinchZoom(false)  // Nonaktifkan pinch zoom karena cuma 4 bar
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setDrawValueAboveBar(true)  // Tampilkan nilai di atas bar

            // Nonaktifkan animasi yang tidak perlu
            setDragEnabled(false)
            setScaleEnabled(false)
            setDoubleTapToZoomEnabled(false)

            // Animate
            animateY(1000)

            // Refresh chart
            invalidate()
        }
    }

    // ===== UPDATE JAM & TANGGAL REAL TIME =====
    private fun updateTanggalJam() {
        isRunning = true
        handler.post(object : Runnable {
            override fun run() {
                if (!isRunning) return

                val tanggalFormat = SimpleDateFormat(
                    "EEEE, dd MMMM yyyy",
                    Locale("id", "ID")
                )
                val jamFormat = SimpleDateFormat(
                    "HH:mm:ss",
                    Locale.getDefault()
                )

                val now = Date()
                val tanggal = tanggalFormat.format(now)
                val jam = jamFormat.format(now)

                tvTanggal.text = tanggal
                tvJam.text = jam
                tvDateCard.text = tanggal  // Update tanggal di card juga

                // Update data statistik setiap 30 detik (hanya jika belum di-update dalam 30 detik terakhir)
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastUpdateTime >= 30000) {
                    updateDataStatistik()
                    lastUpdateTime = currentTime
                }

                handler.postDelayed(this, 1000)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    override fun onResume() {
        super.onResume()
        // Refresh data saat kembali ke dashboard
        updateDataStatistik()
    }
}