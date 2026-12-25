package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AuditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM islem_gecmisi ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM islem_gecmisi ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 200): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM islem_gecmisi WHERE workshopId = :workshopId ORDER BY timestamp DESC")
    fun getLogsForWorkshop(workshopId: String): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM islem_gecmisi ORDER BY timestamp DESC")
    suspend fun getAllLogsDirect(): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<AuditLogEntity>)

    @Query("DELETE FROM islem_gecmisi")
    suspend fun clearAllLogs()
}
