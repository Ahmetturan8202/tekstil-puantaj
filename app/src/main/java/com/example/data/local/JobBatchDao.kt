package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.JobBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobBatchDao {
    @Query("SELECT * FROM job_batches ORDER BY createdAt DESC")
    fun getAllBatches(): Flow<List<JobBatchEntity>>

    @Query("SELECT * FROM job_batches WHERE status = 'ACTIVE' ORDER BY deadlineDate ASC")
    fun getActiveBatches(): Flow<List<JobBatchEntity>>

    @Query("SELECT * FROM job_batches WHERE id = :id")
    suspend fun getBatchById(id: Long): JobBatchEntity?

    @Query("SELECT * FROM job_batches WHERE id = :id")
    fun getBatchFlowById(id: Long): Flow<JobBatchEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: JobBatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<JobBatchEntity>)

    @Update
    suspend fun updateBatch(batch: JobBatchEntity)

    @Delete
    suspend fun deleteBatch(batch: JobBatchEntity)

    @Query("DELETE FROM job_batches WHERE id = :id")
    suspend fun deleteBatchById(id: Long)

    @Query("SELECT COUNT(*) FROM job_batches WHERE status = 'ACTIVE'")
    suspend fun getActiveBatchCount(): Int

    @Query("SELECT * FROM job_batches")
    suspend fun getAllBatchesDirect(): List<JobBatchEntity>
}
