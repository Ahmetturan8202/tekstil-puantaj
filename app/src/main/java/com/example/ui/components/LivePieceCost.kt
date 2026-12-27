package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppColors
import java.util.Locale

/**
 * Güncel giderlerden hesaplanan parça başı maliyet.
 * Ayın tüm giderleri (maaşlar + kayıtlı giderler) / o ay üretilen adet.
 * Üretim henüz girilmemişse aktif işlerin toplam adedine göre tahmin edilir.
 */
data class LivePieceCostInfo(
    val costPerPiece: Double,
    val totalExpenses: Double,
    val pieces: Int,
    val estimated: Boolean
)

/** Ayın ham değerleri: toplam gider, üretilen adet, devam eden işlerin adedi. */
data class LivePieceCostBase(val totalExpenses: Double, val produced: Int, val planned: Int)

val LocalLivePieceCost = compositionLocalOf<LivePieceCostBase?> { null }

fun computeLivePieceCost(totalExpenses: Double, producedPieces: Int, plannedPieces: Int): LivePieceCostInfo? {
    if (totalExpenses <= 0.0) return null
    return when {
        producedPieces > 0 -> LivePieceCostInfo(totalExpenses / producedPieces, totalExpenses, producedPieces, false)
        plannedPieces > 0 -> LivePieceCostInfo(totalExpenses / plannedPieces, totalExpenses, plannedPieces, true)
        else -> null
    }
}

private val tr = Locale("tr", "TR")
private fun money(v: Double) = String.format(tr, "%,.2f ₺", v)

/** Fiyatın yanında parça başı maliyet, kâr/zarar ve toplam kâr. */
@Composable
fun LivePieceCostRow(unitPrice: Double, quantity: Int, modifier: Modifier = Modifier, showExplanation: Boolean = false, extraPlanned: Int = 0) {
    val c = LocalAppColors.current
    val base = LocalLivePieceCost.current
    val info = base?.let { computeLivePieceCost(it.totalExpenses, it.produced, it.planned + extraPlanned.coerceAtLeast(0)) }
    Column(
        modifier
            .fillMaxWidth()
            .background(c.surfaceContainerHigh, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("live_piece_cost")
    ) {
        if (info == null) {
            Text("Parça başı maliyet", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Text(
                "Hesaplamak için bu aya maaş, gider ve üretim girin.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted
            )
            return@Column
        }
        val margin = unitPrice - info.costPerPiece
        val good = margin >= 0
        val fg = if (good) c.statusPresentFg else c.statusAbsentFg
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("Parça başı maliyet" + if (info.estimated) " (tahmini)" else "", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                Text(money(info.costPerPiece), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
            }
            if (unitPrice > 0) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (good) "Parça başı kâr" else "Parça başı zarar", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Text(
                        (if (good) "+" else "−") + money(kotlin.math.abs(margin)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = fg
                    )
                }
            }
        }
        if (unitPrice > 0 && quantity > 0) {
            Spacer(Modifier.height(4.dp))
            Text(
                (if (good) "Bu işten tahmini kâr: " else "Bu işten tahmini zarar: ") + money(kotlin.math.abs(margin) * quantity),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = fg
            )
        }
        if (showExplanation) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Bu ayın giderleri ${money(info.totalExpenses)} ÷ " +
                    (if (info.estimated) "aktif işlerin toplamı" else "bu ay üretilen") +
                    " ${String.format(tr, "%,d", info.pieces)} adet. Gider, maaş veya üretim girdikçe kendiliğinden güncellenir.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted
            )
        }
    }
}
