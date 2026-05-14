package com.example.gokulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vaccination_table")
data class VaccinationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cowName: String,
    val vaccineName: String,
    val date: String,
    val status: String
)
