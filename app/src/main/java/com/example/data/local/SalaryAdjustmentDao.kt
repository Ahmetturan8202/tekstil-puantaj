package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.SalaryAdjustmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryAdjustmentDao {
    @Query("SELECT * FROM salary_adjustments WHERE yearMonth = :yearMonth")
    fun getAdjustmentsForMonth(yearMonth: String): Flow<List<SalaryAdjustmentEntity>>

    @Query("SELECT * FROM salary_adjustments WHERE employeeId = :employeeId AND yearMonth = :yearMonth")
    fun getEmployeeAdjustments(employeeId: Long, yearMonth: String): Flow<List<SalaryAdjustmentEntity>>

    @Query("SELECT * FROM salary_adjustments ORDER BY date DESC")
    suspend fun getAllAdjustmentsDirect(): List<SalaryAdjustmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(adjustment: SalaryAdjustmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustments(adjustments: List<SalaryAdjustmentEntity>)

    @Delete
    suspend fun deleteAdjustment(adjustment: SalaryAdjustmentEntity)
}
