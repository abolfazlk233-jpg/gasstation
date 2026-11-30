package com.example.gasstation.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM daily_records WHERE dateJalali LIKE :monthPrefix || '%' ORDER BY dateJalali ASC, fuelType ASC")
    fun getRecordsForMonth(monthPrefix: String): Flow<List<DailyRecord>>

    @Query("SELECT * FROM daily_records WHERE dateJalali = :date AND fuelType = :fuelType LIMIT 1")
    suspend fun getRecord(date: String, fuelType: String): DailyRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: DailyRecord)

    @Delete
    suspend fun deleteRecord(record: DailyRecord)
}
