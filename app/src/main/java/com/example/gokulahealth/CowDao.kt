package com.example.gokulahealth

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CowDao {

    @Insert
    suspend fun insertCow(cow: Cow)

    @Query("SELECT * FROM cow_table")
    fun getAllCows(): LiveData<List<Cow>>
    @Query("SELECT * FROM cow_table")
    suspend fun getAllCowsList(): List<Cow>
}