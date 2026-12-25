package com.example.util

/**
 * KVKK uyumu için T.C. Kimlik No ve IBAN maskeleme yardımcıları.
 */
object PrivacyMaskUtils {

    /**
     * T.C. Kimlik Numarasını varsayılan olarak *******1234 biçiminde maskeler.
     */
    fun maskTcKimlik(tc: String, revealed: Boolean = false): String {
        val cleaned = tc.trim()
        if (cleaned.isBlank()) return "-"
        if (revealed) return cleaned
        val lastFour = if (cleaned.length >= 4) cleaned.takeLast(4) else cleaned
        val hiddenCount = (cleaned.length - lastFour.length).coerceAtLeast(7)
        return "*".repeat(hiddenCount) + lastFour
    }

    /**
     * IBAN numarasını varsayılan olarak TR** **** **** **01 biçiminde maskeler.
     */
    fun maskIban(iban: String, revealed: Boolean = false): String {
        val cleaned = iban.replace(" ", "").trim().uppercase()
        if (cleaned.isBlank()) return "-"
        if (revealed) {
            return cleaned.chunked(4).joinToString(" ")
        }
        val prefix = if (cleaned.startsWith("TR")) "TR**" else "**"
        val lastTwo = if (cleaned.length >= 2) cleaned.takeLast(2) else cleaned
        return "$prefix **** **** **$lastTwo"
    }
}
