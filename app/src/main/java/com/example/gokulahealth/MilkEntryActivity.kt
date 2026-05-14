package com.example.gokulahealth

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class MilkEntryActivity : AppCompatActivity() {

    private lateinit var spinnerCow: Spinner
    private lateinit var etMorning: EditText
    private lateinit var etEvening: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_milk_entry)

        // 🧭 TOOLBAR
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        toolbar.setNavigationOnClickListener { finish() }

        // 🐄 INIT VIEWS
        spinnerCow = findViewById(R.id.spinnerCow)
        etMorning = findViewById(R.id.etMorningMilk)
        etEvening = findViewById(R.id.etEveningMilk)
        btnSave = findViewById(R.id.btnSaveMilk)

        // 🔥 DATABASE
        val cowDao = AppDatabase.getDatabase(this).cowDao()

        cowDao.getAllCows().observe(this) { cows ->

            val cowNames = ArrayList<String>()

            for (cow in cows) {
                cowNames.add(cow.name)
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                cowNames
            )

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            spinnerCow.adapter = adapter
        }

        // 💾 SAVE MILK
        btnSave.setOnClickListener {

            val selectedCow = spinnerCow.selectedItem?.toString()

            if (selectedCow.isNullOrEmpty()) {
                Toast.makeText(this, "Please select a cow", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val morningText = etMorning.text.toString().trim()
            val eveningText = etEvening.text.toString().trim()

            if (morningText.isEmpty() || eveningText.isEmpty()) {
                Toast.makeText(this, "Enter all values", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val morning = morningText.toDoubleOrNull()
            val evening = eveningText.toDoubleOrNull()

            if (morning == null || evening == null) {
                Toast.makeText(this, "Enter valid numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

            val milk = MilkEntity(
                cowName = selectedCow,
                morningMilk = morning,
                eveningMilk = evening,
                date = date
            )

            CoroutineScope(Dispatchers.IO).launch {

                AppDatabase.getDatabase(this@MilkEntryActivity)
                    .milkDao()
                    .insertMilk(milk)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MilkEntryActivity,
                        "Milk Saved for $selectedCow 🐄",
                        Toast.LENGTH_SHORT
                    ).show()

                    etMorning.text.clear()
                    etEvening.text.clear()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}