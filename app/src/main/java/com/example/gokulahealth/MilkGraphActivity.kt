package com.example.gokulahealth

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.gokulahealth.components.MilkChart
import com.github.mikephil.charting.charts.BarChart
import com.google.android.material.appbar.MaterialToolbar

class MilkGraphActivity : AppCompatActivity() {

    private lateinit var spinnerCow: Spinner
    private lateinit var milkChart: MilkChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_milk_graph)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        spinnerCow = findViewById(R.id.spinnerCow)
        val chartView = findViewById<BarChart>(R.id.barChart)
        
        // Initialize the modular component
        milkChart = MilkChart(chartView)

        val db = AppDatabase.getDatabase(this)

        db.cowDao().getAllCows().observe(this) { cows ->
            if (cows.isEmpty()) {
                Toast.makeText(this, "No cows registered", Toast.LENGTH_SHORT).show()
                return@observe
            }

            val cowNames = cows.map { it.name }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cowNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCow.adapter = adapter
        }

        spinnerCow.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCow = parent?.getItemAtPosition(position).toString()
                
                db.milkDao().getMilkData(selectedCow).observe(this@MilkGraphActivity) { milkList ->
                    milkChart.setData(milkList)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}
