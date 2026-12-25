package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AttendanceStatus(val label: String, val shortCode: String) {
    PRESENT("Geldi (Tam Gün)", "G"),
    ABSENT("Gelmedi (Devamsız)", "D"),
    LATE("Geç Geldi", "GG"),
    EARLY_LEAVE("Erken Çıktı", "EÇ"),
    LATE_AND_EARLY("Geç Geldi & Erken Çıktı", "G-E"),
    LEAVE_PAID("Ücretli İzin", "Üİ"),
    LEAVE_UNPAID("Ücretsiz İzin", "Sİ"),
    SICK_REPORT("Raporlu / Sevkli", "R")
}

@Entity(
    tableName = "attendance",
    indices = [
        Index(value = ["employeeId", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long,
    val date: String, // Format: YYYY-MM-DD
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val arrivalTime: String? = null, // e.g. "09:15"
    val departureTime: String? = null, // e.g. "17:30"
    val lateMinutes: Int = 0,
    val earlyMinutes: Int = 0,
    val overtimeMinutes: Int = 0,
    val note: String? = null,
    val isExplicitlyMarked: Boolean = true
)
