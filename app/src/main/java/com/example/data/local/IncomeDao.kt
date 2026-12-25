package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.IncomeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes ORDER BY date DESC, createdAt DESC")
    fun getAllIncomes(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE yearMonth = :yearMonth ORDER BY date DESC, createdAt DESC")
    fun getIncomesForMonth(yearMonth: String): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE yearMonth = :yearMonth ORDER BY date DESC")
    suspend fun getIncomesForMonthDirect(yearMonth: String): List<IncomeEntity>

    @Query("SELECT * FROM incomes WHERE batchId = :batchId ORDER BY date DESC")
    fun getIncomesForBatch(batchId: Long): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE batchId = :batchId ORDER BY date DESC")
    suspend fun getIncomesForBatchDirect(batchId: Long): List<IncomeEntity>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM incomes WHERE yearMonth = :yearMonth")
    suspend fun getTotalIncomeForMonth(yearMonth: String): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: IncomeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncomes(incomes: List<IncomeEntity>)

    @Update
    suspend fun updateIncome(income: IncomeEntity)

    @Delete
    suspend fun deleteIncome(income: IncomeEntity)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteIncomeById(id: Long)

    @Query("SELECT * FROM incomes")
    suspend fun getAllIncomesDirect(): List<IncomeEntity>
}
