package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.EmployeeEntity
import com.example.ui.theme.LocalAppColors
import java.time.DayOfWeek
import java.time.LocalDate

/** Bir günün tek kişi için özet durumu (haftalık dokuma tablosunda bir hücre). */
private enum class DayCell { PRESENT, LATE, ABSENT, LEAVE, NONE }

private fun AttendanceEntity.toCell(): DayCell = when (status) {
    AttendanceStatus.PRESENT -> DayCell.PRESENT
    AttendanceStatus.LATE, AttendanceStatus.EARLY_LEAVE, AttendanceStatus.LATE_AND_EARLY -> DayCell.LATE
    AttendanceStatus.ABSENT -> DayCell.ABSENT
    AttendanceStatus.LEAVE_PAID, AttendanceStatus.LEAVE_UNPAID, AttendanceStatus.SICK_REPORT -> DayCell.LEAVE
}

private data class WeekData(
    val days: List<LocalDate>,
    val rows: List<Pair<EmployeeEntity, List<DayCell>>>,
    val dayRates: List<Int?>
)

private val TR_DAY = mapOf(
    DayOfWeek.MONDAY to "Pzt", DayOfWeek.TUESDAY to "Sal", DayOfWeek.WEDNESDAY to "Çar",
    DayOfWeek.THURSDAY to "Per", DayOfWeek.FRIDAY to "Cum", DayOfWeek.SATURDAY to "Cmt", DayOfWeek.SUNDAY to "Paz"
)

/**
 * "Haftalık dokuma": son 7 günün yoklamasını kumaş dokusu gibi bir ızgarada gösterir.
 * Her satır bir işçi, her sütun bir gün. Üstte günlük katılım yüzdeleri çubuk olarak durur.
 */
@Composable
fun WeeklyAttendanceCard(
    loadEmployees: suspend () -> List<EmployeeEntity>,
    loadAttendance: suspend (from: String, to: String) -> List<AttendanceEntity>,
    refreshKey: Any?,
    modifier: Modifier = Modifier,
    onOpenPuantaj: (() -> Unit)? = null
) {
    val c = LocalAppColors.current
    val data by produceState<WeekData?>(null, refreshKey) {
        value = runCatching {
            val today = LocalDate.now()
            val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
            val employees = loadEmployees()
            val records = loadAttendance(days.first().toString(), days.last().toString())
            val byKey = records.associateBy { it.employeeId to it.date }
            val rows = employees.map { e ->
                e to days.map { d -> byKey[e.id to d.toString()]?.toCell() ?: DayCell.NONE }
            }
            val rates = days.indices.map { i ->
                val marked = rows.map { it.second[i] }.filter { it != DayCell.NONE }
                if (marked.isEmpty()) null
                else (marked.count { it == DayCell.PRESENT || it == DayCell.LATE } * 100 / marked.size)
            }
            WeekData(days, rows, rates)
        }.getOrNull()
    }
    val d = data ?: return
    if (d.rows.isEmpty()) return

    AppCard(modifier = modifier.fillMaxWidth().testTag("weekly_weave_card"), onClick = onOpenPuantaj, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.GridView, null, tint = c.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Haftanın dokusu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("Son 7 gün kim geldi, kim gelmedi", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(14.dp))

        val nameWidth = 92.dp
        // Günlük katılım çubukları
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.Bottom) {
            Spacer(Modifier.width(nameWidth))
            d.dayRates.forEach { rate ->
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                    Text(
                        rate?.let { "%$it" } ?: "–",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.sp),
                        color = c.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                    )
                    Spacer(Modifier.height(2.dp))
                    val frac = ((rate ?: 0) / 100f).coerceIn(0.06f, 1f)
                    Box(
                        Modifier.width(14.dp).fillMaxHeight(frac * 0.62f)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(if (rate == null) c.surfaceContainerHigh else if (rate >= 90) c.primary else if (rate >= 70) c.accentAmber else c.statusAbsentFg)
                    )
                }
            }
        }
        // Gün başlıkları
        Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp)) {
            Spacer(Modifier.width(nameWidth))
            d.days.forEach { day ->
                val isToday = day == LocalDate.now()
                Text(
                    TR_DAY[day.dayOfWeek] ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isToday) c.primary else c.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        // Dokuma ızgarası
        val shown = d.rows.take(10)
        shown.forEach { (emp, cells) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    emp.fullName,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(nameWidth).padding(end = 6.dp)
                )
                cells.forEach { cell ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(width = 22.dp, height = 16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(cellColor(cell))
                        )
                    }
                }
            }
        }
        if (d.rows.size > shown.size) {
            Text("ve ${d.rows.size - shown.size} kişi daha", style = MaterialTheme.typography.labelSmall, color = c.textMuted, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(10.dp))
        // Açıklama
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Legend("Geldi", cellColor(DayCell.PRESENT))
            Legend("Geç/erken", cellColor(DayCell.LATE))
            Legend("Gelmedi", cellColor(DayCell.ABSENT))
            Legend("İzin", cellColor(DayCell.LEAVE))
        }
    }
}

@Composable
private fun cellColor(cell: DayCell): Color {
    val c = LocalAppColors.current
    return when (cell) {
        DayCell.PRESENT -> c.primary
        DayCell.LATE -> c.accentAmber
        DayCell.ABSENT -> c.statusAbsentFg
        DayCell.LEAVE -> c.info
        DayCell.NONE -> c.surfaceContainerHigh
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    val c = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1)
    }
}
