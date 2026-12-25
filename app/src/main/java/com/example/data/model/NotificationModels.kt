package com.example.data.model

import androidx.annotation.Keep

@Keep
data class PatronNotificationItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val eventType: String = "",
    val companyId: String = "",
    val companyName: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val timestamp: Long = 0L,
    val read: Boolean = false
)
