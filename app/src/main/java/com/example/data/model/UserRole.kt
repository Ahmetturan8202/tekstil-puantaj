package com.example.data.model

enum class UserRole(
    val roleKey: String,
    val title: String,
    val subtitle: String
) {
    PATRON(
        roleKey = "PATRON",
        title = "Patron Girişi",
        subtitle = "Atölye Sahibi & Genel Yönetim"
    ),
    USTA(
        roleKey = "USTA",
        title = "Usta Girişi",
        subtitle = "Yetkili Usta (Puantaj & Yoklama)"
    ),
    MUHASEBECI(
        roleKey = "MUHASEBECI",
        title = "Muhasebeci Girişi",
        subtitle = "Mali Müşavir / Muhasebe Paneli"
    );

    val displayName: String get() = title
}
