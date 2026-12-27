package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MonthlyEmployeeSummary
import com.example.ui.theme.LocalAppColors
import com.example.util.NumberFormatUtils

/**
 * Ayın yıldızı: bu ay en çok gelen, hiç devamsızlığı olmayan ve en az geç kalan işçi.
 * İşçiye teşekkür etmek / küçük bir prim vermek için patrona hatırlatır.
 */
fun pickStarOfMonth(summaries: List<MonthlyEmployeeSummary>): MonthlyEmployeeSummary? =
    summaries
        .filter { it.daysPresent > 0 && it.daysAbsent == 0 }
        .sortedWith(
            compareByDescending<MonthlyEmployeeSummary> { it.daysPresent }
                .thenBy { it.daysLate + it.daysEarlyLeave }
                .thenBy { it.totalLateMinutes }
                .thenByDescending { it.totalOvertimeMinutes }
        )
        .firstOrNull()

@Composable
fun StarOfMonthCard(summaries: List<MonthlyEmployeeSummary>, monthLabel: String, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    val star = pickStarOfMonth(summaries) ?: return
    if (summaries.size < 2) return
    val onTime = star.daysLate + star.daysEarlyLeave == 0
    AppCard(modifier = modifier.fillMaxWidth().testTag("star_of_month_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(c.goldBadgeBg), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.EmojiEvents, null, tint = c.goldBadgeFg, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("$monthLabel yıldızı", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                Text(star.employee.fullName, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(8.dp))
        val detail = buildString {
            append("${star.daysPresent} gün geldi, hiç devamsızlık yok")
            if (onTime) append(", hiç geç kalmadı") else append(", ${star.daysLate + star.daysEarlyLeave} kez geç/erken")
            if (star.totalOvertimeMinutes >= 60) append(", ${star.totalOvertimeMinutes / 60} saat fazla mesai")
            append(".")
        }
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Text(
            "Küçük bir teşekkür ya da prim, çalışanı ve atölyeyi motive eder.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** Ay sonu özeti metni (WhatsApp vb. ile paylaşmak için). */
fun buildMonthEndSummary(companyName: String, monthLabel: String, summaries: List<MonthlyEmployeeSummary>): String {
    if (summaries.isEmpty()) return "$companyName - $monthLabel: bu ay için kayıt yok."
    val totalNet = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalOtMin = summaries.sumOf { it.totalOvertimeMinutes }
    val totalAbsent = summaries.sumOf { it.daysAbsent }
    val totalLate = summaries.sumOf { it.daysLate }
    val totalLeave = summaries.sumOf { it.daysLeavePaid + it.daysLeaveUnpaid + it.daysSickReport }
    val totalAdvance = summaries.sumOf { it.salaryCalculation.advancesDeduction }
    val paid = summaries.count { it.isSalaryPaid }
    val star = pickStarOfMonth(summaries)
    val mostAbsent = summaries.filter { it.daysAbsent > 0 }.maxByOrNull { it.daysAbsent }
    return buildString {
        append("$companyName - $monthLabel özeti\n")
        append("Personel: ${summaries.size} kişi\n")
        append("Toplam ödenecek net maaş: ${NumberFormatUtils.formatCurrency(totalNet)}\n")
        if (totalAdvance > 0) append("Verilen avans: ${NumberFormatUtils.formatCurrency(totalAdvance)}\n")
        append("Maaşı ödenen: $paid / ${summaries.size}\n")
        append("Fazla mesai: ${totalOtMin / 60} saat\n")
        append("Devamsızlık: $totalAbsent gün · Geç kalma: $totalLate kez · İzin/rapor: $totalLeave gün\n")
        if (star != null) append("Ayın yıldızı: ${star.employee.fullName} (${star.daysPresent} gün, devamsızlık yok)\n")
        if (mostAbsent != null) append("En çok gelmeyen: ${mostAbsent.employee.fullName} (${mostAbsent.daysAbsent} gün)\n")
        append("\nTekstil Puantaj ile hazırlandı")
    }
}

fun shareText(context: Context, text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(send, title)) }
}
