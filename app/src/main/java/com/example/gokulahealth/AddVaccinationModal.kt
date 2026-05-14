package com.example.gokulahealth

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class AddVaccinationModal(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val onSave: (String) -> Unit
) {
    private var selectedDate = ""

    fun show() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_vaccination, null)
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        val spinnerCow = dialogView.findViewById<Spinner>(R.id.spinnerCow)
        val spinnerVaccine = dialogView.findViewById<Spinner>(R.id.spinnerVaccine)
        val btnDate = dialogView.findViewById<Button>(R.id.btnDate)
        val tvDate = dialogView.findViewById<TextView>(R.id.tvDate)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)

        // 🐄 Load Cows from DB
        AppDatabase.getDatabase(context).cowDao().getAllCows().observe(lifecycleOwner) { cows ->
            val cowNames = cows.map { it.name }
            spinnerCow.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, cowNames)
        }

        // 💉 Vaccine List
        val vaccines = listOf("FMD", "HS", "BQ", "Brucellosis", "LSD", "Anthrax", "Deworming")
        spinnerVaccine.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, vaccines)

        // 📅 Date Picker
        btnDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(context, { _, year, month, day ->
                selectedDate = "$day/${month + 1}/$year"
                tvDate.text = "Selected: $selectedDate"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val cow = spinnerCow.selectedItem?.toString()
            val vaccine = spinnerVaccine.selectedItem?.toString()

            if (cow.isNullOrEmpty() || selectedDate.isEmpty()) {
                Toast.makeText(context, "Please fill all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val status = getVaccinationStatus(selectedDate, vaccine ?: "")
            val record = "🐄 $cow | 💉 $vaccine | 📅 $selectedDate | $status"

            onSave(record)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getVaccinationStatus(dateStr: String, vaccine: String): String {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val vaccineDate = sdf.parse(dateStr) ?: return "Unknown"
            val diff = Date().time - vaccineDate.time
            val days = TimeUnit.MILLISECONDS.toDays(diff)

            when {
                vaccine == "FMD" && days > 180 -> "⚠ FMD Overdue"
                days > 365 -> "⚠ Overdue"
                else -> "✅ Up to Date"
            }
        } catch (e: Exception) { "Unknown" }
    }
}
