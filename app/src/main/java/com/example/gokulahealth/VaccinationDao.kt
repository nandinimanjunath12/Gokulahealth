package com.example.gokulahealth

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface VaccinationDao {
    @Insert
    suspend fun insertVaccination(vaccination: VaccinationEntity)

    @Query("SELECT * FROM vaccination_table ORDER BY id DESC")
    fun getAllVaccinations(): LiveData<List<VaccinationEntity>>
}
