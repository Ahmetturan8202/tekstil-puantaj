package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM giderler ORDER BY date DESC, createdAt DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM giderler WHERE yearMonth = :yearMonth OR isRecurring = 1 ORDER BY date DESC")
    fun getExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM giderler WHERE yearMonth = :yearMonth OR isRecurring = 1 ORDER BY date DESC")
    suspend fun getExpensesForMonthDirect(yearMonth: String): List<ExpenseEntity>

    @Query("SELECT * FROM giderler WHERE isRecurring = 1 ORDER BY createdAt ASC")
    suspend fun getRecurringExpensesDirect(): List<ExpenseEntity>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM giderler WHERE yearMonth = :yearMonth OR isRecurring = 1")
    suspend fun getTotalExpenseForMonth(yearMonth: String): Double

    @Query("SELECT DISTINCT yearMonth FROM giderler ORDER BY yearMonth DESC")
    suspend fun getRecordedMonths(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("DELETE FROM giderler WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("SELECT * FROM giderler")
    suspend fun getAllExpensesDirect(): List<ExpenseEntity>
}
