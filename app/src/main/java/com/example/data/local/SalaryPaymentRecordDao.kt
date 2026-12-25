package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SalaryPaymentRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryPaymentRecordDao {
    @Query("SELECT * FROM salary_payment_records WHERE yearMonth = :yearMonth")
    fun getPaymentRecordsForMonth(yearMonth: String): Flow<List<SalaryPaymentRecordEntity>>

    @Query("SELECT * FROM salary_payment_records WHERE yearMonth = :yearMonth")
    suspend fun getPaymentRecordsForMonthDirect(yearMonth: String): List<SalaryPaymentRecordEntity>

    @Query("SELECT * FROM salary_payment_records WHERE employeeId = :employeeId AND yearMonth = :yearMonth LIMIT 1")
    suspend fun getPaymentRecord(employeeId: Long, yearMonth: String): SalaryPaymentRecordEntity?

    @Query("SELECT * FROM salary_payment_records WHERE employeeId = :employeeId AND yearMonth = :yearMonth LIMIT 1")
    fun getPaymentRecordFlow(employeeId: Long, yearMonth: String): Flow<SalaryPaymentRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: SalaryPaymentRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<SalaryPaymentRecordEntity>)

    @Update
    suspend fun update(record: SalaryPaymentRecordEntity)

    @Delete
    suspend fun delete(record: SalaryPaymentRecordEntity)

    @Query("DELETE FROM salary_payment_records WHERE employeeId = :employeeId AND yearMonth = :yearMonth")
    suspend fun deleteByEmployeeAndMonth(employeeId: Long, yearMonth: String)

    @Query("SELECT * FROM salary_payment_records")
    fun getAllRecords(): Flow<List<SalaryPaymentRecordEntity>>

    @Query("SELECT * FROM salary_payment_records ORDER BY recordedAt DESC")
    suspend fun getAllRecordsDirect(): List<SalaryPaymentRecordEntity>
}
