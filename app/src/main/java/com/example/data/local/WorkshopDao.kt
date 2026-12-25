package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.WorkshopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkshopDao {
    @Query("SELECT * FROM workshops ORDER BY id ASC")
    fun getAllWorkshops(): Flow<List<WorkshopEntity>>

    @Query("SELECT * FROM workshops ORDER BY id ASC")
    suspend fun getAllWorkshopsDirect(): List<WorkshopEntity>

    @Query("SELECT * FROM workshops WHERE id = :id LIMIT 1")
    suspend fun getWorkshopById(id: Long): WorkshopEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkshop(workshop: WorkshopEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkshops(workshops: List<WorkshopEntity>)

    @Update
    suspend fun updateWorkshop(workshop: WorkshopEntity)

    @Delete
    suspend fun deleteWorkshop(workshop: WorkshopEntity)

    @Query("UPDATE workshops SET licenseEndTimestamp = :newEndTimestamp, licenseStatus = :status WHERE id = :id")
    suspend fun updateWorkshopLicense(id: Long, newEndTimestamp: Long, status: String)
}
