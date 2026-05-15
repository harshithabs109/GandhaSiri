package com.example.gandha_siri.ui

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.example.gandha_siri.R
import com.example.gandha_siri.database.AppDatabase
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

class GrowthTrackerActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var chart: LineChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_growth_tracker)

        chart = findViewById(R.id.growthChart)
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tree-db"
        ).fallbackToDestructiveMigration(true).build()

        loadChart()
    }

    private fun loadChart() {
        Thread {
            val trees = db.treeDao().getAllTrees().sortedBy { it.createdAtMillis }
            val entries = if (trees.isEmpty()) {
                listOf(Entry(0f, 0f))
            } else {
                trees.mapIndexed { index, tree -> Entry((index + 1).toFloat(), tree.girthCm) }
            }
            runOnUiThread { renderChart(entries) }
        }.start()
    }

    private fun renderChart(entries: List<Entry>) {
        val dataSet = LineDataSet(entries, getString(R.string.growth_chart_label)).apply {
            color = Color.rgb(47, 93, 58)
            setCircleColor(Color.rgb(111, 67, 40))
            lineWidth = 3f
            circleRadius = 5f
            valueTextColor = Color.rgb(46, 27, 18)
            valueTextSize = 11f
        }
        chart.data = LineData(dataSet)
        chart.description = Description().apply { text = getString(R.string.growth_chart_description) }
        chart.axisRight.isEnabled = false
        chart.invalidate()
    }
}
