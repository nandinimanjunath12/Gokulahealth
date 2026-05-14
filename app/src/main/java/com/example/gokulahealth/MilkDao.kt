package com.example.gokulahealth

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MilkDao {

    @Insert
    suspend fun insertMilk(milk: MilkEntity)

    @Query("SELECT * FROM milk_table WHERE cowName = :cowName ORDER BY date DESC")
    fun getMilkHistory(cowName: String): LiveData<List<MilkEntity>>

    @Query("SELECT * FROM milk_table WHERE cowName = :cowName")
    fun getMilkData(cowName: String): LiveData<List<MilkEntity>>
}