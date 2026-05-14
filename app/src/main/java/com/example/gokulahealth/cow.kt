package com.example.gokulahealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cow_table")
data class Cow(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val earTag: String,
    val imageUri: String? = null
)