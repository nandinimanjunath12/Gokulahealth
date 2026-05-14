package com.example.gokulahealth.components

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.gokulahealth.AppDatabase
import com.example.gokulahealth.R
import com.example.gokulahealth.VaccinationEntity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class AddVaccinationModal(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val onSaved: () -> Unit
) {
    private var selectedDate = ""

    fun show() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_vaccination, null)
        val dialog = MaterialAlertDialogBuilder(context).setView(dialogView).create()

        val spinnerCow = dialogView.findViewById<Spinner>(R.id.spinnerCow)
        val spinnerVaccine = dialogView.findViewById<Spinner>(R.id.spinnerVaccine)
        val btnDate = dialogView.findViewById<Button>(R.id.btnDate)
        val tvDate = dialogView.findViewById<TextView>(R.id.tvDate)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)

        AppDatabase.getDatabase(context).cowDao().getAllCows().observe(lifecycleOwner) { cows ->
            val cowNames = cows.map { it.name }
            spinnerCow.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, cowNames)
        }

        val vaccines = listOf("FMD", "HS", "BQ", "Brucellosis", "LSD", "Anthrax", "Deworming")
        spinnerVaccine.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, vaccines)

        btnDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(context, { _, year, month, day ->
                selectedDate = "$day/${month + 1}/$year"
                tvDate.text = "Date: $selectedDate"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val cow = spinnerCow.selectedItem?.toString() ?: ""
            val vaccine = spinnerVaccine.selectedItem?.toString() ?: ""

            if (cow.isEmpty() || selectedDate.isEmpty()) {
                Toast.makeText(context, "Fill all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val status = getVaccinationStatus(selectedDate, vaccine)
            
            // Save to DB
            (lifecycleOwner as? androidx.lifecycle.LifecycleOwner)?.lifecycleScope?.launch(Dispatchers.IO) {
                AppDatabase.getDatabase(context).vaccinationDao().insertVaccination(
                    VaccinationEntity(cowName = cow, vaccineName = vaccine, date = selectedDate, status = status)
                )
                withContext(Dispatchers.Main) {
                    onSaved()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun getVaccinationStatus(dateStr: String, vaccine: String): String {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val vaccineDate = sdf.parse(dateStr) ?: return "Unknown"
            val days = TimeUnit.MILLISECONDS.toDays(Date().time - vaccineDate.time)
            if (vaccine == "FMD" && days > 180 || days > 365) "⚠ Overdue" else "✅ Up to Date"
        } catch (e: Exception) { "Unknown" }
    }
}
