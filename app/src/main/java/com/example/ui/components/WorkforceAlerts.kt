package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.EmployeeEntity
import com.example.data.model.SalaryType
import com.example.ui.theme.LocalAppColors
import com.example.util.MinimumWage
import com.example.util.NumberFormatUtils
import com.example.util.TurkishHolidays
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class WorkforceAlertKind { ABSENCE, LEAVE, HOLIDAY, OVERTIME, REST, WAGE, PROBATION, SGK }

/** İş Kanunu md. 15: deneme süresi en çok 2 aydır. */
const val PROBATION_MONTHS = 2L

/** Uyarıyı kimin gördüğü: metinler role göre yazılır. */
enum class AlertAudience { PATRON, USTA, MUHASEBECI }

data class WorkforceAlert(
    val text: String,
    val isAbsence: Boolean,
    val sortKey: Int,
    val kind: WorkforceAlertKind = if (isAbsence) WorkforceAlertKind.ABSENCE else WorkforceAlertKind.LEAVE
)

/** Hangi rol hangi uyarıları görür. */
fun alertKindsFor(audience: AlertAudience): Set<WorkforceAlertKind> = when (audience) {
    AlertAudience.PATRON -> WorkforceAlertKind.values().toSet()
    // Usta: yoklama ve mesaiyle ilgili olanlar (maaş, izin hakkı, deneme süresi ve SGK patron/muhasebe işi)
    AlertAudience.USTA -> setOf(WorkforceAlertKind.ABSENCE, WorkforceAlertKind.REST, WorkforceAlertKind.HOLIDAY, WorkforceAlertKind.OVERTIME)
    // Muhasebeci: mevzuat ve bordroyu etkileyen her şey
    AlertAudience.MUHASEBECI -> WorkforceAlertKind.values().toSet()
}

/**
 * Personel uyarıları:
 *  - Yaklaşan resmi tatiller, asgari ücret altı maaşlar
 *  - Yıllık 270 saat fazla mesai sınırı, 7+ gün ara vermeden çalışma
 *  - Üst üste 2+ gün gelmeme, yaklaşan iş yıldönümü (yeni yıllık izin hakkı)
 */
suspend fun buildWorkforceAlerts(
    employees: List<EmployeeEntity>,
    loadAttendance: suspend (String, String) -> List<AttendanceEntity>,
    audience: AlertAudience = AlertAudience.PATRON
): List<WorkforceAlert> {
    val kinds = alertKindsFor(audience)
    val today = LocalDate.now()
    val tr = Locale("tr", "TR")
    val dayFmt = DateTimeFormatter.ofPattern("d MMM", tr)
    val alerts = mutableListOf<WorkforceAlert>()

    // Yaklaşan resmi tatiller (7 gün içinde)
    if (WorkforceAlertKind.HOLIDAY in kinds) {
        TurkishHolidays.upcoming(today, 7).take(2).forEach { h ->
            val date = LocalDate.parse(h.date)
            val days = ChronoUnit.DAYS.between(today, date).toInt()
            val whenText = when (days) { 0 -> "Bugün"; 1 -> "Yarın"; else -> "$days gün sonra (${date.format(dayFmt)})" }
            val extra = when {
                h.isHalfDay -> "Öğleden sonra tatil (13.00'ten itibaren)."
                audience == AlertAudience.USTA -> "O gün çalışan olursa yoklamasını mutlaka girin; ek ücret hesaplanır."
                audience == AlertAudience.MUHASEBECI -> "O gün çalışanlara bir günlük ek ücret bordroya yansır."
                else -> "O gün çalışan işçiye bir günlük ek ücret ödenir."
            }
            alerts += WorkforceAlert("$whenText resmi tatil: ${h.name}. $extra", isAbsence = false, sortKey = 40 + days, kind = WorkforceAlertKind.HOLIDAY)
        }
    }
    if (employees.isEmpty()) return alerts

    // Asgari ücret kontrolü (aylık maaşlılar, net)
    if (WorkforceAlertKind.WAGE in kinds) {
        val upcomingWage = MinimumWage.upcoming(today)
        val wage = upcomingWage ?: MinimumWage.current(today)
        if (wage != null) {
            val below = employees.filter { it.salaryType == SalaryType.MONTHLY && it.baseSalary < wage.net }
            if (below.isNotEmpty()) {
                val who = if (below.size == 1) "${below.first().fullName} adlı işçinin" else "${below.size} işçinin"
                val net = NumberFormatUtils.formatCurrency(wage.net)
                val action = if (audience == AlertAudience.MUHASEBECI)
                    "Bordro yasaya aykırı olur; patronla görüşün."
                else "Personel'deki Toplu zam ile güncelleyin."
                val text = if (upcomingWage != null)
                    "1 Ocak'tan itibaren asgari ücret net $net. $who maaşı bunun altında kalıyor. $action"
                else
                    "$who maaşı ${wage.year} asgari ücretinin (net $net) altında. $action"
                alerts += WorkforceAlert(text, isAbsence = true, sortKey = -40, kind = WorkforceAlertKind.WAGE)
            }
        }
    }

    // Deneme süresi (2 ay) bitmek üzere olanlar
    if (WorkforceAlertKind.PROBATION in kinds) {
        employees.forEach { e ->
            val start = runCatching { LocalDate.parse(e.startDate.trim()) }.getOrNull() ?: return@forEach
            val end = start.plusMonths(PROBATION_MONTHS)
            val days = ChronoUnit.DAYS.between(today, end).toInt()
            if (start.isAfter(today) || days !in 0..7) return@forEach
            val whenText = when (days) { 0 -> "bugün"; 1 -> "yarın"; else -> "$days gün sonra (${end.format(dayFmt)})" }
            val tail = if (audience == AlertAudience.MUHASEBECI)
                "Bu tarihten sonra fesihte ihbar ve kıdem kuralları uygulanır."
            else
                "Devam edip etmeyeceğine şimdi karar verin; bu tarihten sonra çıkışta ihbar süresi ve tazminat kuralları geçerli olur."
            alerts += WorkforceAlert(
                "${e.fullName} için 2 aylık deneme süresi $whenText doluyor. $tail",
                isAbsence = false, sortKey = 10 + days, kind = WorkforceAlertKind.PROBATION
            )
        }
    }

    // SGK işe giriş bildirgesi: son 30 gün içinde başlayan ve SGK giriş tarihi girilmemiş olanlar
    if (WorkforceAlertKind.SGK in kinds) {
        val missing = employees.filter { e ->
            val start = runCatching { LocalDate.parse(e.startDate.trim()) }.getOrNull()
            e.sgkEntryDate.isBlank() && start != null && !start.isAfter(today.plusDays(7)) &&
                ChronoUnit.DAYS.between(start, today) <= 30
        }
        if (missing.isNotEmpty()) {
            val who = if (missing.size == 1) "${missing.first().fullName} için" else "${missing.size} yeni işçi için"
            val tail = if (audience == AlertAudience.MUHASEBECI)
                "İşe giriş bildirgesi işe başlamadan önce verilmelidir; geç bildirimde idari para cezası uygulanır."
            else
                "İşe giriş bildirgesi işe başlamadan önce verilmeli. Verdiyseniz Personel'den SGK giriş tarihini yazın."
            alerts += WorkforceAlert(
                "$who SGK giriş tarihi girilmemiş. $tail",
                isAbsence = true, sortKey = -30, kind = WorkforceAlertKind.SGK
            )
        }
    }

    val yearStart = today.withDayOfYear(1)
    val windowStart = today.minusDays(21)
    val from = if (yearStart.isBefore(windowStart)) yearStart else windowStart
    val allRecords = loadAttendance(from.toString(), today.toString())
    val windowStr = windowStart.toString()
    val records = allRecords
        .filter { it.isExplicitlyMarked && it.date >= windowStr }
        .groupBy { it.employeeId }

    // Yıllık fazla mesai sınırı (İş Kanunu md. 41: 270 saat)
    if (WorkforceAlertKind.OVERTIME in kinds) {
        val yearStr = yearStart.toString()
        val limitMin = YEARLY_OVERTIME_LIMIT_HOURS * 60
        allRecords.filter { it.date >= yearStr }.groupBy { it.employeeId }.forEach { (id, list) ->
            val e = employees.find { it.id == id } ?: return@forEach
            val ot = list.sumOf { it.overtimeMinutes }
            if (ot >= limitMin * 8 / 10) {
                val hours = ot / 60
                val text = if (ot >= limitMin) {
                    if (audience == AlertAudience.USTA) "${e.fullName} bu yıl $hours saat fazla mesai yaptı. Yasal 270 saat sınırı aşıldı; daha fazla mesai yazmayın."
                    else "${e.fullName} bu yıl $hours saat fazla mesai yaptı. Yasal 270 saat sınırı aşıldı!"
                } else
                    "${e.fullName} bu yıl $hours saat fazla mesai yaptı. 270 saatlik yasal sınıra ${(limitMin - ot) / 60} saat kaldı."
                alerts += WorkforceAlert(text, isAbsence = ot >= limitMin, sortKey = if (ot >= limitMin) -50 else 30, kind = WorkforceAlertKind.OVERTIME)
            }
        }
    }

    // Hafta tatili: 7 gün ve üzeri ara vermeden çalışanlar (İş Kanunu md. 46)
    if (WorkforceAlertKind.REST in kinds) {
        val cameStatuses = setOf(
            AttendanceStatus.PRESENT, AttendanceStatus.LATE,
            AttendanceStatus.EARLY_LEAVE, AttendanceStatus.LATE_AND_EARLY
        )
        employees.forEach { e ->
            val worked = records[e.id].orEmpty()
                .filter { it.status in cameStatuses }
                .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
                .toSortedSet()
            if (worked.isEmpty()) return@forEach
            val last = worked.last()
            if (ChronoUnit.DAYS.between(last, today) > 1) return@forEach
            var run = 1
            var d = last.minusDays(1)
            while (worked.contains(d)) { run++; d = d.minusDays(1) }
            if (run >= 7) {
                val tail = if (audience == AlertAudience.MUHASEBECI)
                    "Hafta tatilinde çalışma fazla mesai olarak ücretlendirilmelidir."
                else "Yasaya göre haftada en az 1 gün (24 saat) dinlenmesi gerekir."
                alerts += WorkforceAlert(
                    "${e.fullName} $run gündür hiç ara vermeden çalışıyor. $tail",
                    isAbsence = false, sortKey = 20, kind = WorkforceAlertKind.REST
                )
            }
        }
    }

    // Üst üste gelmeme
    if (WorkforceAlertKind.ABSENCE in kinds) {
        employees.forEach { e ->
            val list = records[e.id].orEmpty().sortedByDescending { it.date }
            val streak = list.takeWhile { it.status == AttendanceStatus.ABSENT }
            if (streak.size >= 2) {
                val last = runCatching { LocalDate.parse(streak.first().date) }.getOrNull()
                if (last != null && ChronoUnit.DAYS.between(last, today) <= 3) {
                    val tail = if (audience == AlertAudience.MUHASEBECI)
                        "Devamsızlık kesintisi bordroya yansır."
                    else "Arayıp durumunu sorun."
                    alerts += WorkforceAlert(
                        "${e.fullName} üst üste ${streak.size} gündür gelmiyor (son: ${last.format(dayFmt)}). $tail",
                        isAbsence = true,
                        sortKey = -streak.size,
                        kind = WorkforceAlertKind.ABSENCE
                    )
                }
            }
        }
    }

    // Yaklaşan iş yıldönümü (yeni yıllık izin hakkı)
    if (WorkforceAlertKind.LEAVE in kinds) {
        employees.forEach { e ->
            val st = AnnualLeaveRules.status(e, today) ?: return@forEach
            val days = ChronoUnit.DAYS.between(today, st.nextAnniversary).toInt()
            val isToday = st.periodStart == today
            if (isToday) {
                alerts += WorkforceAlert(
                    "${e.fullName} bugün ${st.completedYears}. yılını doldurdu. ${st.entitlement} gün yeni yıllık izin hakkı doğdu.",
                    isAbsence = false, sortKey = 100, kind = WorkforceAlertKind.LEAVE
                )
            } else if (days in 1..7) {
                val year = st.completedYears + 1
                val whenText = if (days == 1) "yarın" else "$days gün sonra"
                alerts += WorkforceAlert(
                    "${e.fullName} $whenText $year. yılını dolduruyor. ${st.nextEntitlement} gün yıllık izin hakkı doğacak.",
                    isAbsence = false, sortKey = 100 + days, kind = WorkforceAlertKind.LEAVE
                )
            }
        }
    }
    return alerts.sortedBy { it.sortKey }
}

/**
 * Usta ve muhasebeci ekranlarında gösterilen, açılıp kapanabilen uyarı kartı.
 * Uyarı yoksa hiçbir şey çizmez.
 */
@Composable
fun WorkforceAlertsCard(
    title: String,
    audience: AlertAudience,
    loadEmployees: suspend () -> List<EmployeeEntity>,
    loadAttendance: suspend (String, String) -> List<AttendanceEntity>,
    refreshKey: Any?,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true
) {
    val c = LocalAppColors.current
    val alerts by produceState(initialValue = emptyList<WorkforceAlert>(), refreshKey) {
        value = runCatching { buildWorkforceAlerts(loadEmployees(), loadAttendance, audience) }.getOrDefault(emptyList())
    }
    if (alerts.isEmpty()) return
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val urgent = alerts.any { it.isAbsence }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (urgent) c.statusAbsentFg.copy(alpha = 0.07f) else c.primary.copy(alpha = 0.07f),
        modifier = modifier.fillMaxWidth().testTag("workforce_alerts_card")
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Surface(onClick = { expanded = !expanded }, color = Color.Transparent) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Icon(Icons.Default.NotificationsActive, null, tint = if (urgent) c.statusAbsentFg else c.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("$title (${alerts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, modifier = Modifier.weight(1f))
                    Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, if (expanded) "Gizle" else "Göster", tint = c.textSecondary)
                }
            }
            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)) {
                    alerts.take(6).forEach { a ->
                        val color = when (a.kind) {
                            WorkforceAlertKind.ABSENCE, WorkforceAlertKind.WAGE, WorkforceAlertKind.SGK -> c.statusAbsentFg
                            WorkforceAlertKind.PROBATION -> c.statusLateFg
                            WorkforceAlertKind.OVERTIME -> if (a.isAbsence) c.statusAbsentFg else c.statusLateFg
                            WorkforceAlertKind.REST -> c.statusLateFg
                            WorkforceAlertKind.HOLIDAY -> c.primary
                            WorkforceAlertKind.LEAVE -> c.statusLeaveFg
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(color))
                            Spacer(Modifier.width(10.dp))
                            Text(a.text, style = MaterialTheme.typography.bodySmall, color = c.textPrimary)
                        }
                    }
                }
            }
        }
    }
}
