package com.example.mesaritamobile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.highlight.Highlight

class StatistikKehadiran : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart

    private var selectedRole = "Semua"
    private var selectedTime = "Bulanan"

    private var hadir = 0f
    private var izin = 0f
    private var sakit = 0f
    private var alpha = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.statistik_kehadiran)

        // ===== CHART =====
        barChart = findViewById(R.id.barChart)
        pieChart = findViewById(R.id.pieChart)

        // ===== FILTER =====
        val txtRole = findViewById<TextView>(R.id.textView2)
        val btnRole = findViewById<ImageButton>(R.id.imageButton1)

        val txtTime = findViewById<TextView>(R.id.textView3)
        val btnTime = findViewById<ImageButton>(R.id.imageButton2)

        // ===== BOTTOM NAV =====
        val btnHome = findViewById<ImageButton>(R.id.imageButton27)
        val btnPeople = findViewById<ImageButton>(R.id.imageButton3)
        val btnStatistik = findViewById<ImageButton>(R.id.imageButton4)
        val btnNotif = findViewById<ImageButton>(R.id.imageButton6)

        // ===== NAVIGATION ACTION =====
        btnHome.setOnClickListener {
            startActivity(Intent(this, Dashboard::class.java))
            finish()
        }

        btnPeople.setOnClickListener {
            startActivity(Intent(this, RekapKehadiranSiswa::class.java))
            finish()
        }

        btnNotif.setOnClickListener {
            startActivity(Intent(this, NotifikasiSemua::class.java))
            finish()
        }

        // ===== DROPDOWN ROLE =====
        btnRole.setOnClickListener {
            val popup = PopupMenu(this, btnRole)
            popup.menu.add("Semua")
            popup.menu.add("Guru")
            popup.menu.add("Siswa")

            popup.setOnMenuItemClickListener {
                selectedRole = it.title.toString()
                txtRole.text = selectedRole
                updateAllChart()
                true
            }
            popup.show()
        }

        // ===== DROPDOWN TIME =====
        btnTime.setOnClickListener {
            val popup = PopupMenu(this, btnTime)
            popup.menu.add("Harian")
            popup.menu.add("Mingguan")
            popup.menu.add("Bulanan")
            popup.menu.add("Tahunan")

            popup.setOnMenuItemClickListener {
                selectedTime = it.title.toString()
                txtTime.text = selectedTime
                updateAllChart()
                true
            }
            popup.show()
        }

        setupBarChart()
        setupPieChart()
        updateAllChart()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // =================================================
    // BAR CHART
    // =================================================
    private fun setupBarChart() {
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.axisRight.isEnabled = false
        barChart.setDrawGridBackground(false)

        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.valueFormatter =
            IndexAxisValueFormatter(listOf("Hadir", "Izin", "Sakit", "Alpha"))
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)

        barChart.axisLeft.axisMinimum = 0f

        barChart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                e ?: return
                Toast.makeText(
                    this@StatistikKehadiran,
                    "Jumlah: ${e.y.toInt()}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onNothingSelected() {}
        })
    }

    // =================================================
    // PIE CHART
    // =================================================
    private fun setupPieChart() {
        pieChart.description.isEnabled = false
        pieChart.isDrawHoleEnabled = true
        pieChart.holeRadius = 55f
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.legend.isEnabled = false
    }

    // =================================================
    // UPDATE ALL
    // =================================================
    private fun updateAllChart() {
        generateDummyData()
        updateBarChart()
        updatePieChart()
    }

    private fun generateDummyData() {
        hadir = 25f
        izin = 10f
        sakit = 5f
        alpha = 2f
    }

    private fun updateBarChart() {
        val entries = listOf(
            BarEntry(0f, hadir),
            BarEntry(1f, izin),
            BarEntry(2f, sakit),
            BarEntry(3f, alpha)
        )

        val dataSet = BarDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#4CAF50"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#F44336")
        )

        val data = BarData(dataSet)
        data.barWidth = 0.6f

        barChart.data = data
        barChart.animateY(800)
        barChart.invalidate()
    }

    private fun updatePieChart() {
        val entries = listOf(
            PieEntry(hadir, "Hadir"),
            PieEntry(izin, "Izin"),
            PieEntry(sakit, "Sakit"),
            PieEntry(alpha, "Alpha")
        )

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#4CAF50"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#F44336")
        )

        val data = PieData(dataSet)
        data.setDrawValues(true)

        pieChart.data = data
        pieChart.animateY(800)
        pieChart.invalidate()
    }
}
