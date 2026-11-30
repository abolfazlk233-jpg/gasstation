package com.example.hesabdar.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM companies ORDER BY id ASC")
    fun companies(): Flow<List<Company>>

    @Insert
    suspend fun addCompany(c: Company): Long

    @Delete
    suspend fun deleteCompany(c: Company)

    @Query("SELECT * FROM entries WHERE companyId = :cid ORDER BY id DESC")
    fun entries(cid: Long): Flow<List<AccountingEntry>>

    @Insert
    suspend fun addEntry(e: AccountingEntry): Long

    @Delete
    suspend fun deleteEntry(e: AccountingEntry)
}