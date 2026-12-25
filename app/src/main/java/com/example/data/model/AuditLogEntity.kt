package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Entity representing an audit log entry for transactions and modifications.
 * Synced to Firestore collection 'islem_gecmisi'.
 */
@Entity(tableName = "islem_gecmisi")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userName: String,           // örn. "Ahmet Turan", "Mustafa Usta", "Mali Müşavir Ali"
    val userRole: String,           // "Patron", "Usta", "Mali Müşavir / Muhasebeci", "Sistem"
    val userEmail: String? = null,
    val actionType: String,         // "GİDER_EKLEME", "GİDER_SİLME", "GİDER_GÜNCELLEME", "AVANS_KAYDI", "MAAŞ_ÖDEMESİ", "YOKLAMA_KAYDI", "PARTİ_GİRİŞİ", "SİSTEM_AYARI", "GİRİŞ_YAPILDI", "OTOMATİK_GİDER"
    val description: String,        // Yapılan işlemin detaylı açıklaması
    val targetItem: String? = null, // "Gider", "Avans", "Maaş", "Yoklama", "Parti", "Personel", "Sistem"
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale("tr", "TR")).format(Date()),
    val workshopId: String? = null
)
