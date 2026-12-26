package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.EmployeeEntity
import com.example.ui.theme.LocalAppColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * 4857 sayılı İş Kanunu md. 53'e göre yıllık ücretli izin hesabı.
 * 1-5 yıl (5 dahil): 14 gün, 5-15 yıl arası: 20 gün, 15 yıl ve üzeri: 26 gün.
 */
object AnnualLeaveRules {
    private val trFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun parseStart(employee: EmployeeEntity): LocalDate? {
        val text = employee.startDate.ifBlank { employee.sgkEntryDate }.trim()
        if (text.isBlank()) return null
        return runCatching { LocalDate.parse(text) }.getOrNull()
            ?: runCatching { LocalDate.parse(text, trFormat) }.getOrNull()
    }

    /** Tamamlanan hizmet yılına göre o yıl hak edilen izin günü. */
    fun entitlementForYears(years: Int): Int = when {
        years < 1 -> 0
        years <= 5 -> 14
        years < 15 -> 20
        else -> 26
    }

    data class LeaveStatus(
        val start: LocalDate,
        val completedYears: Int,
        val periodStart: LocalDate?,   // son yıldönümü (izin yılının başı)
        val nextAnniversary: LocalDate,
        val entitlement: Int,          // bu izin yılındaki hak
        val nextEntitlement: Int       // bir sonraki yıldönümünde doğacak hak
    )

    fun status(employee: EmployeeEntity, today: LocalDate = LocalDate.now()): LeaveStatus? {
        val start = parseStart(employee) ?: return null
        if (start.isAfter(today)) return null
        val years = ChronoUnit.YEARS.between(start, today).toInt()
        val periodStart = if (years >= 1) start.plusYears(years.toLong()) else null
        val next = start.plusYears((years + 1).toLong())
        return LeaveStatus(
            start = start,
            completedYears = years,
            periodStart = periodStart,
            nextAnniversary = next,
            entitlement = entitlementForYears(years),
            nextEntitlement = entitlementForYears(years + 1)
        )
    }
}

private data class ReportData(
    val records: List<AttendanceEntity>,
    val leaveUsed: Int,
    val yearOvertimeMinutes: Int
)

/** İş Kanunu md. 41: bir işçiye yılda en fazla 270 saat fazla çalışma yaptırılabilir. */
const val YEARLY_OVERTIME_LIMIT_HOURS = 270

private val CAME = setOf(
    AttendanceStatus.PRESENT, AttendanceStatus.LATE,
    AttendanceStatus.EARLY_LEAVE, AttendanceStatus.LATE_AND_EARLY
)

/**
 * İşçi karnesi: yıllık izin hakkı, son 12 ayın devam grafiği, istatistikler ve son gelmediği günler.
 */
@Composable
fun EmployeeReportDialog(
    employee: EmployeeEntity,
    loadAttendance: suspend (fromDate: String, toDate: String) -> List<AttendanceEntity>,
    onDismiss: () -> Unit
) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    val leave = remember(employee) { AnnualLeaveRules.status(employee, today) }
    val firstMonth = remember { YearMonth.from(today).minusMonths(11) }
    val trLocale = remember { Locale("tr", "TR") }

    val data by produceState<ReportData?>(initialValue = null, employee.id) {
        val yearStart = today.withDayOfYear(1)
        val fromCandidates = listOfNotNull(firstMonth.atDay(1), leave?.periodStart, yearStart)
        val from = fromCandidates.minOrNull() ?: firstMonth.atDay(1)
        val all = loadAttendance(from.toString(), today.toString())
        val used = leave?.periodStart?.let { ps ->
            all.count { it.status == AttendanceStatus.LEAVE_PAID && it.date >= ps.toString() }
        } ?: 0
        val last12 = all.filter { it.date >= firstMonth.atDay(1).toString() }
        val yearOt = all.filter { it.date >= yearStart.toString() }.sumOf { it.overtimeMinutes }
        value = ReportData(last12, used, yearOt)
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = c.surface, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                // Başlık
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    InitialAvatar(name = employee.fullName, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("İşçi karnesi", style = MaterialTheme.typography.labelMedium, color = c.primary)
                        Text(employee.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
                        Text("${employee.department} · ${employee.roleTitle}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("employee_report_close")) {
                        Icon(Icons.Default.Close, "Kapat", tint = c.textPrimary)
                    }
                }

                val d = data
                if (d == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.primary) }
                    return@Column
                }

                val came = d.records.count { it.status in CAME }
                val absent = d.records.count { it.status == AttendanceStatus.ABSENT }
                val late = d.records.count { it.status == AttendanceStatus.LATE || it.status == AttendanceStatus.LATE_AND_EARLY }
                val early = d.records.count { it.status == AttendanceStatus.EARLY_LEAVE || it.status == AttendanceStatus.LATE_AND_EARLY }
                val paidLeave = d.records.count { it.status == AttendanceStatus.LEAVE_PAID }
                val unpaidLeave = d.records.count { it.status == AttendanceStatus.LEAVE_UNPAID }
                val sick = d.records.count { it.status == AttendanceStatus.SICK_REPORT }
                val lateMin = d.records.sumOf { it.lateMinutes }
                val overtimeMin = d.records.sumOf { it.overtimeMinutes }
                val rate = if (came + absent > 0) came * 100 / (came + absent) else -1
                val score = if (rate < 0) -1 else (rate - (late * 100 / maxOf(1, came + absent)) / 2).coerceIn(0, 100)

                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Devam puanı
                    ScoreCard(score = score, rate = rate, came = came, absent = absent)

                    // Yıllık izin
                    LeaveCard(leave = leave, used = d.leaveUsed, today = today)

                    // Yıllık fazla mesai sınırı
                    OvertimeLimitCard(minutes = d.yearOvertimeMinutes, year = today.year)

                    // 12 aylık grafik
                    SectionCard(Icons.Default.Insights, "Son 12 ay devam oranı") {
                        MonthlyBars(records = d.records, firstMonth = firstMonth, locale = trLocale)
                    }

                    // İstatistikler
                    SectionCard(Icons.Default.Star, "Son 12 ay özeti") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth()) {
                                StatBox("$came", "gün geldi", c.statusPresentFg, Modifier.weight(1f))
                                StatBox("$absent", "gün gelmedi", c.statusAbsentFg, Modifier.weight(1f))
                                StatBox("$late", "kez geç kaldı", c.statusLateFg, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth()) {
                                StatBox("$early", "kez erken çıktı", c.statusEarlyFg, Modifier.weight(1f))
                                StatBox("$paidLeave", "gün ücretli izin", c.statusLeaveFg, Modifier.weight(1f))
                                StatBox("$sick", "gün raporlu", c.statusLeaveFg, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth()) {
                                StatBox("$unpaidLeave", "gün ücretsiz izin", c.textSecondary, Modifier.weight(1f))
                                StatBox(hoursText(lateMin), "geç kalma süresi", c.statusLateFg, Modifier.weight(1f))
                                StatBox(hoursText(overtimeMin), "fazla mesai", c.statusOvertimeFg, Modifier.weight(1f))
                            }
                        }
                    }

                    // Son gelmediği günler
                    val missed = d.records
                        .filter { it.status == AttendanceStatus.ABSENT || it.status == AttendanceStatus.SICK_REPORT || it.status == AttendanceStatus.LEAVE_UNPAID || it.status == AttendanceStatus.LEAVE_PAID }
                        .sortedByDescending { it.date }
                        .take(6)
                    SectionCard(Icons.Default.EventBusy, "Son gelmediği günler") {
                        if (missed.isEmpty()) {
                            Text("Son 12 ayda gelmediği gün yok. 👏", style = MaterialTheme.typography.bodyMedium, color = c.statusPresentFg)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                missed.forEach { r ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val color = when (r.status) {
                                            AttendanceStatus.ABSENT -> c.statusAbsentFg
                                            AttendanceStatus.SICK_REPORT, AttendanceStatus.LEAVE_PAID -> c.statusLeaveFg
                                            else -> c.textSecondary
                                        }
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                                        Spacer(Modifier.width(10.dp))
                                        Text(longDate(r.date, trLocale), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
                                        Text(shortStatus(r.status), style = MaterialTheme.typography.labelMedium, color = color)
                                    }
                                }
                            }
                        }
                    }

                    // Maaş, asgari ücret karşılaştırması, deneme süresi ve maaş geçmişi
                    val history = remember(employee.id, employee.baseSalary) {
                        runCatching { com.example.util.SalaryHistory.entries(context, employee.id) }.getOrDefault(emptyList())
                    }
                    SectionCard(Icons.Default.Payments, "Maaş geçmişi") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Şu anki ücret", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, modifier = Modifier.weight(1f))
                                Text(
                                    "${com.example.util.NumberFormatUtils.formatCurrency(employee.baseSalary)} · ${employee.salaryType.title}",
                                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary
                                )
                            }
                            val wage = com.example.util.MinimumWage.upcoming(today) ?: com.example.util.MinimumWage.current(today)
                            if (wage != null && employee.salaryType == com.example.data.model.SalaryType.MONTHLY) {
                                val diff = employee.baseSalary - wage.net
                                Text(
                                    if (diff < 0) "${wage.year} net asgari ücretinin ${com.example.util.NumberFormatUtils.formatCurrency(-diff)} altında. Personel'deki Toplu zam ile düzeltin."
                                    else "${wage.year} net asgari ücretinin (${com.example.util.NumberFormatUtils.formatCurrency(wage.net)}) %${String.format(trLocale, "%.0f", (employee.baseSalary / wage.net - 1.0) * 100.0)} üzerinde.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (diff < 0) c.statusAbsentFg else c.statusPresentFg
                                )
                            }
                            val start = runCatching { LocalDate.parse(employee.startDate.trim()) }.getOrNull()
                            if (start != null && !start.isAfter(today)) {
                                val probationEnd = start.plusMonths(PROBATION_MONTHS)
                                if (!probationEnd.isBefore(today)) {
                                    val left = ChronoUnit.DAYS.between(today, probationEnd)
                                    Text(
                                        "Deneme süresinde: ${probationEnd.format(DateTimeFormatter.ofPattern("d MMMM yyyy", trLocale))} tarihinde bitiyor ($left gün kaldı).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.statusLateFg
                                    )
                                }
                            }
                            if (history.isEmpty()) {
                                Text(
                                    "Henüz kayıtlı maaş değişikliği yok. Bundan sonra yapılan zamlar burada tarihleriyle listelenir.",
                                    style = MaterialTheme.typography.bodySmall, color = c.textMuted
                                )
                            } else {
                                history.take(8).forEach { h ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (h.newSalary >= h.oldSalary) c.statusPresentFg else c.statusAbsentFg))
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(longDate(h.date, trLocale), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                                            Text(h.note, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 2)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(com.example.util.NumberFormatUtils.formatCurrency(h.newSalary), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                            Text(
                                                "${if (h.percent >= 0) "+" else ""}%${String.format(trLocale, "%.1f", h.percent)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (h.percent >= 0) c.statusPresentFg else c.statusAbsentFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        "Bilgi: İzin hakkı 4857 sayılı İş Kanunu'nun 53. maddesindeki en az sürelere göre hesaplanır (18 yaşından küçük ve 50 yaşından büyükler için en az 20 gündür). Ücretli izin olarak işaretlenen günler kullanılan izinden düşülür.",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                    Spacer(Modifier.height(4.dp))
                }

                Button(
                    onClick = {
                        shareReport(
                            context, employee, leave, d.leaveUsed, came, absent, late, paidLeave, sick, unpaidLeave,
                            lateMin, overtimeMin, rate, today
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(52.dp).testTag("employee_report_share")
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Karneyi paylaş", fontWeight = FontWeight.Bold)
                }
                // Hareket çubuğunun altında kalmasın
                Spacer(Modifier.height(44.dp))
            }
        }
    }
}

@Composable
private fun ScoreCard(score: Int, rate: Int, came: Int, absent: Int) {
    val c = LocalAppColors.current
    val (label, color) = when {
        score < 0 -> "Henüz kayıt yok" to c.textSecondary
        score >= 95 -> "Çok iyi" to c.statusPresentFg
        score >= 85 -> "İyi" to c.statusPresentFg
        score >= 70 -> "Orta" to c.statusLateFg
        else -> "Dikkat" to c.statusAbsentFg
    }
    Surface(shape = RoundedCornerShape(22.dp), color = color.copy(alpha = 0.10f), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { if (score < 0) 0f else score / 100f },
                    modifier = Modifier.size(72.dp),
                    color = color,
                    trackColor = color.copy(alpha = 0.18f),
                    strokeWidth = 7.dp,
                    strokeCap = StrokeCap.Round
                )
                Text(if (score < 0) "–" else "$score", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("Devam puanı", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
                Text(
                    if (rate < 0) "Yoklama alındıkça puan oluşur."
                    else "Son 12 ayda $came gün geldi, $absent gün gelmedi (%$rate devam). Geç kalmalar puanı düşürür.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            }
        }
    }
}

@Composable
private fun LeaveCard(leave: AnnualLeaveRules.LeaveStatus?, used: Int, today: LocalDate) {
    val c = LocalAppColors.current
    SectionCard(Icons.Default.BeachAccess, "Yıllık izin hakkı") {
        if (leave == null) {
            Text(
                "İşe giriş tarihi girilmemiş. Personel düzenle ekranından \"İşe başlama\" veya \"SGK giriş tarihi\" girerseniz izin hakkı kendiliğinden hesaplanır.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary
            )
            return@SectionCard
        }
        val daysToNext = ChronoUnit.DAYS.between(today, leave.nextAnniversary)
        val fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR"))
        if (leave.completedYears < 1) {
            Text("Henüz izin hakkı doğmadı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
            Text(
                "İlk yılını ${leave.nextAnniversary.format(fmt)} tarihinde dolduracak ($daysToNext gün kaldı). O gün ${leave.nextEntitlement} gün yıllık izin hakkı doğar.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
            LinearProgressIndicator(
                progress = { (1f - daysToNext / 365f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = c.primary,
                trackColor = c.surfaceContainerHighest,
                strokeCap = StrokeCap.Round
            )
            return@SectionCard
        }
        val remaining = (leave.entitlement - used).coerceAtLeast(0)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$remaining", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = if (remaining > 0) c.primary else c.statusAbsentFg)
            Spacer(Modifier.width(8.dp))
            Text("gün izni kaldı", style = MaterialTheme.typography.titleMedium, color = c.textPrimary, modifier = Modifier.padding(bottom = 6.dp))
        }
        Text(
            "${leave.completedYears} yıllık çalışan · bu yılki hakkı ${leave.entitlement} gün · kullandığı $used gün",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary
        )
        LinearProgressIndicator(
            progress = { if (leave.entitlement == 0) 0f else (used.toFloat() / leave.entitlement).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = if (used > leave.entitlement) c.statusAbsentFg else c.statusLeaveFg,
            trackColor = c.surfaceContainerHighest,
            strokeCap = StrokeCap.Round
        )
        if (used > leave.entitlement) {
            Text(
                "Hakkından ${used - leave.entitlement} gün fazla ücretli izin kullanmış.",
                style = MaterialTheme.typography.bodySmall,
                color = c.statusAbsentFg,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Text(
            "Sonraki yıldönümü: ${leave.nextAnniversary.format(fmt)} ($daysToNext gün sonra) → ${leave.nextEntitlement} gün yeni izin hakkı",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun OvertimeLimitCard(minutes: Int, year: Int) {
    val c = LocalAppColors.current
    val limitMin = YEARLY_OVERTIME_LIMIT_HOURS * 60
    val ratio = minutes.toFloat() / limitMin
    val color = when {
        ratio >= 1f -> c.statusAbsentFg
        ratio >= 0.8f -> c.statusLateFg
        else -> c.statusOvertimeFg
    }
    SectionCard(Icons.Default.Bolt, "$year fazla mesai sınırı") {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(hoursText(minutes), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Spacer(Modifier.width(8.dp))
            Text("/ $YEARLY_OVERTIME_LIMIT_HOURS saat", style = MaterialTheme.typography.titleSmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 3.dp))
        }
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = c.surfaceContainerHighest,
            strokeCap = StrokeCap.Round
        )
        val leftMin = (limitMin - minutes).coerceAtLeast(0)
        Text(
            when {
                ratio >= 1f -> "Yasal sınır aşıldı! Bu yıl bu işçiye daha fazla mesai yazmayın; ceza riski var."
                ratio >= 0.8f -> "Sınıra yaklaştı. Bu yıl en fazla ${hoursText(leftMin)} daha mesai yapabilir."
                else -> "Bu yıl ${hoursText(leftMin)} daha fazla mesai yapabilir."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (ratio >= 0.8f) color else c.textSecondary,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun MonthlyBars(records: List<AttendanceEntity>, firstMonth: YearMonth, locale: Locale) {
    val c = LocalAppColors.current
    val months = remember(firstMonth) { (0 until 12).map { firstMonth.plusMonths(it.toLong()) } }
    val byMonth = remember(records) { records.groupBy { it.date.take(7) } }
    val monthFmt = remember { DateTimeFormatter.ofPattern("MMM", locale) }
    Row(
        Modifier.fillMaxWidth().height(140.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        months.forEach { ym ->
            val list = byMonth[ym.toString()].orEmpty()
            val cameN = list.count { it.status in CAME }
            val absN = list.count { it.status == AttendanceStatus.ABSENT }
            val pct = if (cameN + absN > 0) cameN * 100 / (cameN + absN) else -1
            val color = when {
                pct < 0 -> c.surfaceContainerHigh
                pct >= 95 -> c.statusPresentFg
                pct >= 80 -> c.statusLateFg
                else -> c.statusAbsentFg
            }
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text(
                    if (pct < 0) "" else "$pct",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary,
                    maxLines = 1
                )
                val frac = if (pct < 0) 0.04f else (pct / 100f).coerceIn(0.04f, 1f)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((96f * frac).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(color)
                )
                Text(
                    ym.format(monthFmt).take(3),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendDot(c.statusPresentFg, "%95+")
        LegendDot(c.statusLateFg, "%80-94")
        LegendDot(c.statusAbsentFg, "%80 altı")
        LegendDot(c.surfaceContainerHigh, "kayıt yok")
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val c = LocalAppColors.current
    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
    Spacer(Modifier.width(10.dp))
}

@Composable
private fun SectionCard(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    val c = LocalAppColors.current
    Surface(shape = RoundedCornerShape(22.dp), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                Icon(icon, null, tint = c.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
            content()
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Column(modifier.padding(end = 8.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 2)
    }
}

private fun hoursText(minutes: Int): String {
    if (minutes <= 0) return "0 sa"
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0 && m > 0) "$h sa $m dk" else if (h > 0) "$h sa" else "$m dk"
}

private fun longDate(date: String, locale: Locale): String =
    runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", locale)) }.getOrDefault(date)

private fun shortStatus(s: AttendanceStatus): String = when (s) {
    AttendanceStatus.ABSENT -> "Gelmedi"
    AttendanceStatus.SICK_REPORT -> "Raporlu"
    AttendanceStatus.LEAVE_PAID -> "Ücretli izin"
    AttendanceStatus.LEAVE_UNPAID -> "Ücretsiz izin"
    else -> s.label
}

private fun shareReport(
    context: Context,
    employee: EmployeeEntity,
    leave: AnnualLeaveRules.LeaveStatus?,
    used: Int,
    came: Int, absent: Int, late: Int, paidLeave: Int, sick: Int, unpaidLeave: Int,
    lateMin: Int, overtimeMin: Int, rate: Int, today: LocalDate
) {
    val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val text = buildString {
        appendLine("📋 İŞÇİ KARNESİ · ${today.format(fmt)}")
        appendLine("👤 ${employee.fullName} (${employee.department})")
        appendLine("-------------------------------")
        appendLine("Son 12 ay:")
        appendLine("✅ Geldi: $came gün")
        appendLine("❌ Gelmedi: $absent gün")
        if (rate >= 0) appendLine("📈 Devam oranı: %$rate")
        appendLine("⏰ Geç kaldı: $late kez (${hoursText(lateMin)})")
        if (overtimeMin > 0) appendLine("⚡ Fazla mesai: ${hoursText(overtimeMin)}")
        if (paidLeave > 0) appendLine("🏖️ Ücretli izin: $paidLeave gün")
        if (unpaidLeave > 0) appendLine("📝 Ücretsiz izin: $unpaidLeave gün")
        if (sick > 0) appendLine("🏥 Raporlu: $sick gün")
        if (leave != null && leave.completedYears >= 1) {
            appendLine("-------------------------------")
            appendLine("🌴 Yıllık izin: ${leave.entitlement} gün hak, $used gün kullanıldı, ${(leave.entitlement - used).coerceAtLeast(0)} gün kaldı")
            appendLine("Sonraki hak: ${leave.nextAnniversary.format(fmt)} → ${leave.nextEntitlement} gün")
        }
    }
    runCatching {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "Karneyi paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
