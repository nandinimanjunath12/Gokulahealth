package com.example.gokulahealth.components

import android.graphics.Color
import androidx.core.content.ContextCompat
import com.example.gokulahealth.MilkEntity
import com.example.gokulahealth.R
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry

class MilkChart(private val chart: BarChart) {

    init {
        setupChart()
    }

    private fun setupChart() {
        chart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            isHighlightFullBarEnabled = false
            
            // Interaction
            setPinchZoom(true)
            setScaleEnabled(true)
            
            // X-Axis (Dates/Labels)
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                setCenterAxisLabels(true)
                textColor = Color.parseColor("#1B5E20") // nature_green_dark
            }

            // Y-Axis
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#E0E0E0")
                axisMinimum = 0f
                textColor = Color.parseColor("#1B5E20")
            }
            axisRight.isEnabled = false
            
            // Legend
            legend.apply {
                textColor = Color.parseColor("#1B5E20")
                form = com.github.mikephil.charting.components.Legend.LegendForm.CIRCLE
            }
        }
    }

    fun setData(milkList: List<MilkEntity>) {
        if (milkList.isEmpty()) {
            chart.clear()
            return
        }

        val morningEntries = ArrayList<BarEntry>()
        val eveningEntries = ArrayList<BarEntry>()
        val totalEntries = ArrayList<BarEntry>()

        // Process data (Latest on the right)
        milkList.reversed().forEachIndexed { index, milk ->
            val m = milk.morningMilk.toFloat()
            val e = milk.eveningMilk.toFloat()
            
            morningEntries.add(BarEntry(index.toFloat(), m))
            eveningEntries.add(BarEntry(index.toFloat(), e))
            totalEntries.add(BarEntry(index.toFloat(), m + e))
        }

        // Fresh Nature Datasets
        val morningSet = BarDataSet(morningEntries, "Morning").apply {
            color = Color.parseColor("#81D4FA") // Nature Sky Blue
            setDrawValues(false)
        }

        val eveningSet = BarDataSet(eveningEntries, "Evening").apply {
            color = Color.parseColor("#4CAF50") // Nature Grass Vibrant
            setDrawValues(false)
        }

        val totalSet = BarDataSet(totalEntries, "Daily Total").apply {
            color = Color.parseColor("#2E7D32") // Nature Green Primary
            valueTextColor = Color.parseColor("#1B5E20")
            valueTextSize = 10f
        }

        val data = BarData(morningSet, eveningSet, totalSet)
        data.barWidth = 0.2f // width of each bar

        chart.data = data

        // Grouping bars (Morning | Evening | Total)
        val groupSpace = 0.31f
        val barSpace = 0.03f
        
        chart.xAxis.axisMinimum = 0f
        chart.xAxis.axisMaximum = data.getGroupWidth(groupSpace, barSpace) * milkList.size
        
        chart.groupBars(0f, groupSpace, barSpace)
        chart.animateY(1000)
        chart.invalidate()
    }
}
