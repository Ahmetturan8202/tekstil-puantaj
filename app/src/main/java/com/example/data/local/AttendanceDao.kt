package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE date = :date")
    suspend fun getAttendanceForDateDirect(date: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE date LIKE :yearMonth || '%'")
    fun getAttendanceForMonth(yearMonth: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date LIKE :yearMonth || '%' ORDER BY date ASC")
    fun getEmployeeAttendanceForMonth(employeeId: Long, yearMonth: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date = :date LIMIT 1")
    suspend fun getAttendance(employeeId: Long, date: String): AttendanceEntity?

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date >= :fromDate AND date <= :toDate ORDER BY date ASC")
    suspend fun getEmployeeAttendanceBetween(employeeId: Long, fromDate: String, toDate: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE date >= :fromDate AND date <= :toDate ORDER BY date ASC")
    suspend fun getAttendanceBetween(fromDate: String, toDate: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance ORDER BY date DESC")
    suspend fun getAllAttendanceDirect(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAttendance(attendance: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(attendances: List<AttendanceEntity>)

    /** Muhasebeci atölye değiştirirken önceki atölyenin yoklamalarını temizlemek için. */
    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)

    @Delete
    suspend fun deleteAttendance(attendance: AttendanceEntity)

    @Query("DELETE FROM attendance WHERE date = :date")
    suspend fun clearDateAttendance(date: String)
}
