package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * VisualTransformation and utilities for formatting numbers with dots (.) as thousands separator.
 * Example: "10000" -> "10.000", "1500000" -> "1.500.000", "42.50" -> "42,50"
 */
class ThousandsSeparatorVisualTransformation(
    private val isDecimal: Boolean = true
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        // Split integer and fractional parts if any
        val hasCommaOrDot = raw.contains(',') || (isDecimal && raw.contains('.'))
        val splitChar = if (raw.contains(',')) ',' else '.'
        val parts = if (hasCommaOrDot) raw.split(splitChar, limit = 2) else listOf(raw)
        
        val integerPart = parts[0].filter { it.isDigit() }
        val fractionalPart = if (parts.size > 1) parts[1].filter { it.isDigit() } else null

        // Add dots every 3 digits from the right
        val formattedInt = buildString {
            val len = integerPart.length
            for (i in 0 until len) {
                if (i > 0 && (len - i) % 3 == 0) {
                    append('.')
                }
                append(integerPart[i])
            }
        }

        val formattedText = buildString {
            append(if (formattedInt.isEmpty() && hasCommaOrDot) "0" else formattedInt)
            if (hasCommaOrDot) {
                append(',')
                if (fractionalPart != null) {
                    append(fractionalPart)
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val safeOffset = offset.coerceAtMost(raw.length)
                
                // Count digits in raw up to offset
                var digitCountInInt = 0
                var hitSeparator = false
                var fractionDigitsCount = 0

                for (i in 0 until safeOffset) {
                    val c = raw[i]
                    if (c == ',' || c == '.') {
                        hitSeparator = true
                    } else if (c.isDigit()) {
                        if (!hitSeparator) {
                            digitCountInInt++
                        } else {
                            fractionDigitsCount++
                        }
                    }
                }

                val intLen = integerPart.length
                val dotsBefore = if (intLen > 0) {
                    val leftOverDigits = intLen - digitCountInInt
                    val totalDots = if (intLen > 0) (intLen - 1) / 3 else 0
                    val dotsAfter = if (leftOverDigits > 0) (leftOverDigits - 1) / 3 else 0
                    (totalDots - dotsAfter).coerceAtLeast(0)
                } else 0

                var transformedPos = digitCountInInt + dotsBefore
                if (hitSeparator) {
                    transformedPos += 1 + fractionDigitsCount // comma + fractional digits
                }

                return transformedPos.coerceIn(0, formattedText.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                val safeOffset = offset.coerceAtMost(formattedText.length)
                
                // Count non-dot characters in formattedText up to safeOffset
                var origOffset = 0
                for (i in 0 until safeOffset) {
                    if (i < formattedText.length && formattedText[i] != '.') {
                        origOffset++
                    }
                }
                return origOffset.coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}

object NumberFormatUtils {
    private val symbols = DecimalFormatSymbols(Locale("tr", "TR")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val currencyFormat = DecimalFormat("#,##0.00", symbols)
    private val integerFormat = DecimalFormat("#,##0", symbols)

    /**
     * Formats a double value with dot thousands separator and comma decimal (e.g. 25000.5 -> "25.000,50")
     */
    fun formatCurrency(amount: Double): String {
        return currencyFormat.format(amount) + " ₺"
    }

    /**
     * Formats integer with dot thousands separator (e.g. 5000 -> "5.000")
     */
    fun formatInteger(value: Long): String {
        return integerFormat.format(value)
    }

    fun formatInteger(value: Int): String {
        return integerFormat.format(value)
    }

    /**
     * Safely parse user input from text fields into Double.
     * Supports both Turkish format (10.000,50 or 10000,50) and Standard format (10000.50).
     */
    fun parseFormattedDouble(input: String?): Double {
        if (input.isNullOrBlank()) return 0.0
        val trimmed = input.trim().replace(" ", "").replace("₺", "").replace("TL", "")
        
        return try {
            if (trimmed.contains(',') && trimmed.contains('.')) {
                // E.g. "1.500,50" -> remove dot (thousands), replace comma with dot
                val clean = trimmed.replace(".", "").replace(",", ".")
                clean.toDoubleOrNull() ?: 0.0
            } else if (trimmed.contains(',')) {
                // E.g. "1500,50" -> replace comma with dot
                trimmed.replace(",", ".").toDoubleOrNull() ?: 0.0
            } else if (trimmed.contains('.')) {
                // Could be "1.500" (thousands) or "1500.50" (decimal)
                val parts = trimmed.split('.')
                if (parts.size > 2 || (parts.size == 2 && parts[1].length == 3)) {
                    // Likely thousands separator like "1.500" or "1.500.000"
                    trimmed.replace(".", "").toDoubleOrNull() ?: 0.0
                } else {
                    trimmed.toDoubleOrNull() ?: 0.0
                }
            } else {
                trimmed.toDoubleOrNull() ?: 0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    /**
     * Safely parse user input into Int.
     */
    fun parseFormattedInt(input: String?): Int {
        if (input.isNullOrBlank()) return 0
        val trimmed = input.trim().replace(" ", "").replace(".", "").replace(",", "")
        return trimmed.toIntOrNull() ?: 0
    }

    /**
     * Formats raw numeric input string in real time by inserting dots for thousands.
     */
    fun formatInputAsDigitsWithDots(input: String, allowDecimal: Boolean = false): String {
        val clean = input.filter { it.isDigit() || (allowDecimal && (it == '.' || it == ',')) }
        if (clean.isEmpty()) return ""

        if (allowDecimal && (clean.contains(',') || clean.contains('.'))) {
            val separator = if (clean.contains(',')) ',' else '.'
            val parts = clean.split(separator, limit = 2)
            val intDigits = parts[0].filter { it.isDigit() }
            val formattedInt = formatDigitsOnly(intDigits)
            val fracDigits = if (parts.size > 1) parts[1].filter { it.isDigit() } else ""
            return "$formattedInt,$fracDigits"
        } else {
            val intDigits = clean.filter { it.isDigit() }
            return formatDigitsOnly(intDigits)
        }
    }

    private fun formatDigitsOnly(digits: String): String {
        if (digits.isEmpty()) return ""
        val sb = StringBuilder()
        val len = digits.length
        for (i in 0 until len) {
            if (i > 0 && (len - i) % 3 == 0) {
                sb.append('.')
            }
            sb.append(digits[i])
        }
        return sb.toString()
    }
}
