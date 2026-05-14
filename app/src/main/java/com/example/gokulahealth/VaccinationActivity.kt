package com.example.gokulahealth

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.example.gokulahealth.components.AddVaccinationModal
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class VaccinationActivity : AppCompatActivity() {

    private val vaccinationList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vaccination)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val listView = findViewById<ListView>(R.id.listView)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddVaccination)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, vaccinationList)
        listView.adapter = adapter

        // 📋 Observe Vaccination History from Database
        AppDatabase.getDatabase(this).vaccinationDao().getAllVaccinations().observe(this) { records ->
            vaccinationList.clear()
            records.forEach { v ->
                vaccinationList.add("🐄 ${v.cowName} | 💉 ${v.vaccineName} | 📅 ${v.date} | ${v.status}")
            }
            adapter.notifyDataSetChanged()
        }

        fab.setOnClickListener {
            AddVaccinationModal(this, this) {
                // The observer above will automatically update the list when a new record is saved to DB
            }.show()
        }
    }
}
