package com.example.gokulahealth

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MilkHistoryActivity : AppCompatActivity() {

    private lateinit var spinnerCow: Spinner
    private lateinit var tvHistory: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_milk_history)

        spinnerCow = findViewById(R.id.spinnerCow)
        tvHistory = findViewById(R.id.tvHistory)

        val db = AppDatabase.getDatabase(this)

        // ✅ LOAD ALL COWS INTO SPINNER
        db.cowDao().getAllCows().observe(this) { cows ->

            if (cows.isEmpty()) {
                tvHistory.text = "No cows registered"
                return@observe
            }

            val cowNames = cows.map { it.name }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                cowNames
            )

            spinnerCow.adapter = adapter

            // 👉 When user selects cow → load history
            spinnerCow.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {

                    val selectedCow = cowNames[position]

                    db.milkDao().getMilkHistory(selectedCow)
                        .observe(this@MilkHistoryActivity) { list ->

                            val text = if (list.isEmpty()) {
                                "No milk records for $selectedCow"
                            } else {
                                list.joinToString("\n\n") { milk ->
                                    "📅 ${milk.date}\n🥛 Morning: ${milk.morningMilk} L\n🌙 Evening: ${milk.eveningMilk} L"
                                }
                            }

                            tvHistory.text = text
                        }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
        }
    }
}