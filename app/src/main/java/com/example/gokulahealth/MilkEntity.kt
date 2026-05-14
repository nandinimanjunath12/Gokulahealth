package com.example.gokulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_table")
data class MilkEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val cowName: String,
    val morningMilk: Double,
    val eveningMilk: Double,
    val date: String
)