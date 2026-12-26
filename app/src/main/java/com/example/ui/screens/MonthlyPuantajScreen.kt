package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttendanceStatus
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.TextileDepartments
import com.example.ui.components.AppCard
import com.example.ui.components.AppSearchField
import com.example.ui.components.ChoiceChipRow
import com.example.ui.components.EmptyState
import com.example.ui.components.HeaderIconButton
import com.example.ui.components.InitialAvatar
import com.example.ui.components.KeyValueRow
import com.example.ui.components.PeriodSwitcher
import com.example.ui.components.PuantajExportDialog
import com.example.ui.components.SalarySlipDialog
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalAppColors
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils
import com.example.util.TurkishHolidays
import java.util.Locale

@Composable
fun MonthlyPuantajScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summaries by viewModel.monthlySummaries.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val settings by viewModel.companySettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDepartmentFilter.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val c = LocalAppColors.current

    var selectedSalarySlipSummary by remember { mutableStateOf<MonthlyEmployeeSummary?>(null) }
    var expandedEmployeeId by remember { mutableStateOf<Long?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showSensitiveInfo by remember { mutableStateOf(false) }

    val departments = remember(summaries) {
        val dynamicDepts = summaries.map { it.employee.department }.filter { it.isNotBlank() }.distinct()
        listOf("Tümü") + (TextileDepartments.ALL + dynamicDepts).distinct()
    }

    fun shareMonthlyPuantaj() {
        val text = buildString {
            appendLine(settings.companyName.uppercase())
            appendLine("AY SONU PUANTAJ VE ÇALIŞMA RAPORU")
            appendLine("Dönem: ${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)}")
            appendLine("==========================================")
            summaries.forEachIndexed { index, s ->
                val emp = s.employee
                appendLine("${index + 1}. ${emp.fullName} (${emp.department})")
                appendLine("   • Çalışılan gün: ${s.daysPresent}")
                if (s.daysAbsent > 0) appendLine("   • Devamsızlık: ${s.daysAbsent} gün")
                if (s.daysLate > 0) appendLine("   • Geç kalma: ${s.daysLate} gün (${TimeUtils.formatMinutesToHours(s.totalLateMinutes)})")
                if (s.daysEarlyLeave > 0) appendLine("   • Erken çıkış: ${s.daysEarlyLeave} gün (${TimeUtils.formatMinutesToHours(s.totalEarlyMinutes)})")
                if (s.totalOvertimeMinutes > 0) appendLine("   • Fazla mesai: ${TimeUtils.formatMinutesToHours(s.totalOvertimeMinutes)}")
                appendLine("   Net ödenecek: ${TimeUtils.formatCurrency(s.salaryCalculation.netPayableSalary)}")
                appendLine("------------------------------------------")
            }
            appendLine("TOPLAM MAAŞ BÜTÇESİ: ${TimeUtils.formatCurrency(summaries.sumOf { it.salaryCalculation.netPayableSalary })}")
            appendLine("Rapor tarihi: ${TimeUtils.getTodayDateString()}")
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Puantaj Raporunu Paylaş"))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("monthly_puantaj_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "header") {
            ScreenHeader(title = "Puantaj", subtitle = "Aylık çalışma çizelgesi", help = "Puantaj, her işçinin ay boyunca kaç gün geldiğini gösteren çizelgedir.\n\nGünlük yoklamadan otomatik oluşur, ayrıca bir şey girmenize gerek yok. Üstten ayı değiştirebilir, çizelgeyi Excel veya PDF olarak alabilirsiniz.") {
                HeaderIconButton(
                    icon = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showSensitiveInfo) "TC ve IBAN gizle" else "TC ve IBAN göster",
                    onClick = { showSensitiveInfo = !showSensitiveInfo },
                    label = if (showSensitiveInfo) "Gizle" else "TC/IBAN",
                    modifier = Modifier.testTag("puantaj_privacy_toggle")
                )
            }
        }

        item(key = "month_selector") {
            PeriodSwitcher(
                label = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
                caption = "${summaries.size} personel",
                onPrevious = { viewModel.goToPreviousMonth() },
                onNext = { viewModel.goToNextMonth() },
                previousDescription = "Önceki Ay",
                nextDescription = "Sonraki Ay",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item(key = "search_and_filter_section") {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, c.outline),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF rapor", color = c.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { shareMonthlyPuantaj() },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, c.outline),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Share, null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Paylaş", color = c.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                AppSearchField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = "Personel veya bölüm ara",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                ChoiceChipRow(
                    options = departments,
                    selected = selectedDept ?: "Tümü",
                    onSelect = { dept -> viewModel.setDepartmentFilter(if (dept == "Tümü") null else dept) }
                )
            }
        }

        item(key = "sgk_summary_strip") {
            val totOtHours = summaries.sumOf { it.totalOvertimeMinutes } / 60.0
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCell("Mesai", "${String.format(Locale("tr", "TR"), "%.1f", totOtHours)} sa", c.statusOvertimeFg, Modifier.weight(1f))
                SummaryCell("Yıllık izin", "${summaries.sumOf { it.daysLeavePaid }} g", c.statusLeaveFg, Modifier.weight(1f))
                SummaryCell("Rapor (01)", "${summaries.sumOf { it.daysSickReport }} g", c.statusLateFg, Modifier.weight(1f))
                SummaryCell("Ücretsiz (21)", "${summaries.sumOf { it.daysLeaveUnpaid }} g", c.statusAbsentFg, Modifier.weight(1f))
            }
        }

        if (summaries.isEmpty()) {
            item(key = "empty_puantaj") {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    EmptyState(
                        icon = Icons.Default.CalendarMonth,
                        title = "Puantaj kaydı bulunamadı",
                        description = "Seçili dönem veya filtre için puantaj verisi yok.",
                        modifier = Modifier.testTag("puantaj_empty_state")
                    )
                }
            }
        } else {
            items(summaries, key = { it.employee.id }) { summary ->
                val isExpanded = expandedEmployeeId == summary.employee.id
                Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                    PuantajCard(
                        summary = summary,
                        showSensitiveInfo = showSensitiveInfo,
                        isExpanded = isExpanded,
                        onToggleExpand = { expandedEmployeeId = if (isExpanded) null else summary.employee.id },
                        onOpenSalarySlip = { selectedSalarySlipSummary = summary }
                    )
                }
            }
        }
    }

    selectedSalarySlipSummary?.let { sum ->
        SalarySlipDialog(
            summary = sum,
            settings = settings,
            yearMonth = selectedYearMonth,
            onDismiss = { selectedSalarySlipSummary = null },
            onDeleteAdjustment = { adj -> viewModel.deleteAdjustment(adj) }
        )
    }
    if (showExportDialog) {
        PuantajExportDialog(
            settings = settings,
            yearMonth = selectedYearMonth,
            summaries = summaries,
            userEmail = null,
            authorName = userAccount?.displayName?.takeIf { it.isNotBlank() } ?: settings.companyName,
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun SummaryCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Surface(shape = RoundedCornerShape(18.dp), color = c.surface, border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent), modifier = modifier) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuantajCard(
    summary: MonthlyEmployeeSummary,
    showSensitiveInfo: Boolean = false,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenSalarySlip: () -> Unit
) {
    val emp = summary.employee
    val calc = summary.salaryCalculation
    val c = LocalAppColors.current
    val lostMinutes = summary.totalLateMinutes + summary.totalEarlyMinutes

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        Row(
            Modifier.fillMaxWidth().clickable { onToggleExpand() }.padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialAvatar(name = emp.fullName, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(emp.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${emp.department} · ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(TimeUtils.formatCurrency(calc.netPayableSalary), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
                Text("net maaş", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
            }
            Icon(
                if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Günlük kayıtları kapat" else "Günlük kayıtları aç",
                tint = c.textSecondary,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatCell("Çalışılan", "${summary.daysPresent} g", c.statusPresentFg, Modifier.weight(1f))
            StatCell("Devamsız", "${summary.daysAbsent} g", if (summary.daysAbsent > 0) c.statusAbsentFg else c.textSecondary, Modifier.weight(1f))
            StatCell("Geç/erken", TimeUtils.formatMinutesToHours(lostMinutes), if (lostMinutes > 0) c.statusLateFg else c.textSecondary, Modifier.weight(1f))
            StatCell("Mesai", TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes), if (summary.totalOvertimeMinutes > 0) c.statusOvertimeFg else c.textSecondary, Modifier.weight(1f))
        }

        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            KeyValueRow("Normal hak ediş", TimeUtils.formatCurrency(calc.baseSalaryEarned))
            KeyValueRow(
                "Fazla mesai",
                if (calc.overtimeEarnings > 0) "+${TimeUtils.formatCurrency(calc.overtimeEarnings)}" else "—",
                valueColor = if (calc.overtimeEarnings > 0) c.statusPresentFg else c.textSecondary
            )
            KeyValueRow("Ödeme şekli", if (emp.iban.isNotBlank()) "Banka transferi" else "Elden nakit")

            val tags = buildList {
                if (calc.holidayExtraPay > 0.0) add("Resmi tatil ek +${TimeUtils.formatCurrency(calc.holidayExtraPay)}")
                if (summary.daysLeavePaid > 0) add("Ücretli izin ${summary.daysLeavePaid} g")
                if (summary.daysSickReport > 0) add("Raporlu (01) ${summary.daysSickReport} g")
                if (summary.daysLeaveUnpaid > 0) add("Ücretsiz (21) ${summary.daysLeaveUnpaid} g")
                if (emp.nationalId.isNotBlank()) add("TC ${PrivacyMaskUtils.maskTcKimlik(emp.nationalId, showSensitiveInfo)}")
                if (emp.sgkJobCode.isNotBlank()) add("SGK ${emp.sgkJobCode}")
            }
            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { StatusPill(label = it, fgColor = c.textSecondary, bgColor = c.surfaceContainer) }
                }
            }
            if (emp.iban.isNotBlank()) {
                Text(
                    "IBAN ${PrivacyMaskUtils.maskIban(emp.iban, showSensitiveInfo)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = onOpenSalarySlip,
                shape = RoundedCornerShape(18.dp),
                color = c.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, tint = c.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bordro / pusula", style = MaterialTheme.typography.labelLarge, color = c.primary)
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = c.outlineVariant)
                    Spacer(Modifier.height(10.dp))
                    Text("Ay içi günlük kayıtlar", style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    if (summary.attendanceMap.isEmpty()) {
                        Text("Bu ay için henüz yoklama kaydı yok.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            summary.attendanceMap.entries.sortedBy { it.key }.forEach { (date, att) ->
                                val holiday = TurkishHolidays.getHoliday(date)
                                val isHolidayAbsent = holiday != null && att.status == AttendanceStatus.ABSENT
                                val statusColor = when {
                                    isHolidayAbsent -> c.primary
                                    att.status == AttendanceStatus.PRESENT -> c.statusPresentFg
                                    att.status == AttendanceStatus.ABSENT -> c.statusAbsentFg
                                    att.status == AttendanceStatus.LATE || att.status == AttendanceStatus.LATE_AND_EARLY -> c.statusLateFg
                                    att.status == AttendanceStatus.EARLY_LEAVE -> c.statusEarlyFg
                                    else -> c.statusLeaveFg
                                }
                                val extras = buildList {
                                    if (att.lateMinutes > 0) add("+${att.lateMinutes} dk")
                                    if (att.earlyMinutes > 0) add("−${att.earlyMinutes} dk")
                                    if (att.overtimeMinutes > 0) add("mesai ${TimeUtils.formatMinutesToHours(att.overtimeMinutes)}")
                                }
                                Row(
                                    Modifier.fillMaxWidth().background(c.surfaceContainerLow, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(TimeUtils.formatDateToShortDisplay(date), style = MaterialTheme.typography.labelMedium, color = c.textPrimary, modifier = Modifier.width(72.dp))
                                    if (holiday != null) {
                                        StatusPill(label = if (holiday.isHalfDay) "Arife" else "Tatil", fgColor = c.statusLateFg, bgColor = c.statusLateBg)
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            if (isHolidayAbsent) "Resmi tatil (ücretli)" else att.status.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusColor
                                        )
                                        if (extras.isNotEmpty()) {
                                            Text(extras.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Column(
        modifier.background(c.surfaceContainerLow, RoundedCornerShape(16.dp)).padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
