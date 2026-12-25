package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BatchOutputEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchOutputDao {
    @Query("SELECT * FROM batch_outputs WHERE batchId = :batchId ORDER BY outputDate DESC, loggedAt DESC")
    fun getOutputsForBatch(batchId: Long): Flow<List<BatchOutputEntity>>

    @Query("SELECT * FROM batch_outputs WHERE batchId = :batchId")
    suspend fun getOutputsForBatchDirect(batchId: Long): List<BatchOutputEntity>

    @Query("SELECT * FROM batch_outputs ORDER BY outputDate DESC")
    fun getAllOutputs(): Flow<List<BatchOutputEntity>>

    @Query("SELECT * FROM batch_outputs WHERE outputDate LIKE :yearMonth || '%' ORDER BY outputDate DESC")
    fun getOutputsForMonth(yearMonth: String): Flow<List<BatchOutputEntity>>

    @Query("SELECT * FROM batch_outputs WHERE outputDate LIKE :yearMonth || '%'")
    suspend fun getOutputsForMonthDirect(yearMonth: String): List<BatchOutputEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutput(output: BatchOutputEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutputs(outputs: List<BatchOutputEntity>)

    @Update
    suspend fun updateOutput(output: BatchOutputEntity)

    @Delete
    suspend fun deleteOutput(output: BatchOutputEntity)

    @Query("DELETE FROM batch_outputs WHERE id = :id")
    suspend fun deleteOutputById(id: Long)

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM batch_outputs WHERE batchId = :batchId")
    suspend fun getTotalProducedForBatch(batchId: Long): Int

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM batch_outputs WHERE outputDate = :date")
    suspend fun getTotalProducedForDate(date: String): Int

    @Query("SELECT * FROM batch_outputs")
    suspend fun getAllOutputsDirect(): List<BatchOutputEntity>
}
