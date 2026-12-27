package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PriceCheck
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmployeeEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.TextileDepartments
import com.example.ui.components.AddAdjustmentDialog
import com.example.ui.components.AppCard
import com.example.ui.components.AppSearchField
import com.example.ui.components.BulkSalaryPaymentDialog
import com.example.ui.components.ChoiceChipRow
import com.example.ui.components.EmptyState
import com.example.ui.components.HeaderIconButton
import com.example.ui.components.InitialAvatar
import com.example.ui.components.KeyValueRow
import com.example.ui.components.PayrollCalculatorDialog
import com.example.ui.components.PeriodSwitcher
import com.example.ui.components.SalaryPaymentDialog
import com.example.ui.components.SalaryReportExportDialog
import com.example.ui.components.SalarySlipDialog
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.NumberFormatUtils
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils
import java.util.Locale

@Composable
fun SalaryReportScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val summaries by viewModel.monthlySummaries.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val settings by viewModel.companySettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDepartmentFilter.collectAsStateWithLifecycle()
    val c = LocalAppColors.current

    var selectedSalarySlipSummary by remember { mutableStateOf<MonthlyEmployeeSummary?>(null) }
    var adjustmentEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var paySalarySummary by remember { mutableStateOf<MonthlyEmployeeSummary?>(null) }
    var showBulkPayDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showPayrollCalculatorDialog by remember { mutableStateOf(false) }
    var calculatorSelectedEmployeeId by remember { mutableStateOf<Long?>(null) }
    var showSensitiveInfo by remember { mutableStateOf(false) }

    val departments = remember(summaries) {
        val dynamicDepts = summaries.map { it.employee.department }.filter { it.isNotBlank() }.distinct()
        listOf("Tümü") + (TextileDepartments.ALL + dynamicDepts).distinct()
    }

    val totalNetPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalDeductions = summaries.sumOf { it.salaryCalculation.totalDeductions }
    val totalOvertimePay = summaries.sumOf { it.salaryCalculation.overtimeEarnings }
    val totalAdvances = summaries.sumOf { it.salaryCalculation.advancesDeduction }
    val paidCount = summaries.count { it.isSalaryPaid }
    val unpaidCount = summaries.count { !it.isSalaryPaid }
    val totalPaidAmount = summaries.filter { it.isSalaryPaid }.sumOf { it.salaryCalculation.netPayableSalary }
    val totalUnpaidAmount = summaries.filter { !it.isSalaryPaid }.sumOf { it.salaryCalculation.netPayableSalary }
    val paidFraction = if (totalNetPayroll > 0) (totalPaidAmount / totalNetPayroll).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("salary_report_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "header") {
            ScreenHeader(title = "Maaşlar", subtitle = "Bordro ve ödemeler", help = "Her işçinin bu ay alacağı maaş burada otomatik hesaplanır. Gelmediği günler, geç kalmalar, mesai ve avanslar hesaba katılır.\n\n• Bir işçiye dokunarak maaş detayını (bordro) görebilirsiniz.\n• Ödeme yapınca \"Öde\" deyip kaydedin.\n• Avans verdiyseniz buraya ekleyin, maaştan düşülür.") {
                HeaderIconButton(
                    icon = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showSensitiveInfo) "TC ve IBAN gizle" else "TC ve IBAN göster",
                    onClick = { showSensitiveInfo = !showSensitiveInfo },
                    label = if (showSensitiveInfo) "Gizle" else "TC/IBAN",
                    modifier = Modifier.testTag("salary_privacy_toggle")
                )
            }
        }

        item(key = "month_selector") {
            PeriodSwitcher(
                label = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
                caption = "Maaş dönemi",
                onPrevious = { viewModel.goToPreviousMonth() },
                onNext = { viewModel.goToNextMonth() },
                previousDescription = "Önceki Ay",
                nextDescription = "Sonraki Ay",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Özet kartı: toplam + ödeme ilerlemesi + aksiyonlar (dikey yerleşim, sıkışma yok)
        item(key = "payroll_overview_card") {
            Surface(
                shape = HeroCardShape,
                color = androidx.compose.ui.graphics.Color.Transparent,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp).background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.heroSurface, c.heroSurfaceEnd)), HeroCardShape)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Toplam ödenecek net maaş", style = MaterialTheme.typography.bodySmall, color = c.onHeroMuted)
                    Text(
                        NumberFormatUtils.formatCurrency(totalNetPayroll),
                        style = MaterialTheme.typography.displayMedium,
                        color = c.onHeroSurface,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { paidFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = c.onHeroSurface,
                        trackColor = c.onHeroSurface.copy(alpha = 0.18f),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("Ödenen · $paidCount kişi", style = MaterialTheme.typography.labelSmall, color = c.onHeroMuted)
                            Text(NumberFormatUtils.formatCurrency(totalPaidAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onHeroSurface, maxLines = 1)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Kalan · $unpaidCount kişi", style = MaterialTheme.typography.labelSmall, color = c.onHeroMuted)
                            Text(NumberFormatUtils.formatCurrency(totalUnpaidAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onHeroSurface, maxLines = 1)
                        }
                    }
                    if (unpaidCount > 0) {
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { showBulkPayDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = c.energy, contentColor = c.onEnergy),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tümünü öde ($unpaidCount kişi)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item(key = "actions_and_metrics") {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            calculatorSelectedEmployeeId = null
                            showPayrollCalculatorDialog = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, c.outline),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Calculate, null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Maaş hesapla", color = c.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, c.outline),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("report_export_pdf_excel_btn")
                    ) {
                        Icon(Icons.Default.FileDownload, null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF / Excel", color = c.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                AppCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    KeyValueRow("Kesintiler", (if (totalDeductions > 0.004) "−" else "") + NumberFormatUtils.formatCurrency(totalDeductions), valueColor = if (totalDeductions > 0.004) c.statusAbsentFg else c.textSecondary)
                    KeyValueRow("Fazla mesai", (if (totalOvertimePay > 0.004) "+" else "") + NumberFormatUtils.formatCurrency(totalOvertimePay), valueColor = if (totalOvertimePay > 0.004) c.statusPresentFg else c.textSecondary)
                    KeyValueRow("Avanslar", (if (totalAdvances > 0.004) "−" else "") + NumberFormatUtils.formatCurrency(totalAdvances), valueColor = if (totalAdvances > 0.004) c.statusLateFg else c.textSecondary)
                }
            }
        }

        item(key = "search_and_filters") {
            Column(Modifier.padding(top = 14.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

        if (summaries.isEmpty()) {
            item(key = "empty_salary_state") {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    EmptyState(
                        icon = Icons.Default.Payments,
                        title = "Maaş kaydı bulunamadı",
                        description = "Seçili dönem veya arama kriterleri için görüntülenecek maaş kaydı yok."
                    )
                }
            }
        } else {
            items(summaries, key = { it.employee.id }) { summary ->
                Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                    SalaryEmployeeCard(
                        summary = summary,
                        showSensitiveInfo = showSensitiveInfo,
                        onOpenSlip = { selectedSalarySlipSummary = summary },
                        onAddAdjustment = { adjustmentEmployee = summary.employee },
                        onOpenCalculator = {
                            calculatorSelectedEmployeeId = summary.employee.id
                            showPayrollCalculatorDialog = true
                        },
                        onPaySalary = { paySalarySummary = summary },
                        onMarkUnpaid = { viewModel.markSalaryUnpaid(summary.employee.id) }
                    )
                }
            }
        }
    }

    if (showPayrollCalculatorDialog) {
        PayrollCalculatorDialog(
            summaries = summaries,
            settings = settings,
            selectedYearMonth = selectedYearMonth,
            initialSelectedEmployeeId = calculatorSelectedEmployeeId,
            onDismiss = {
                showPayrollCalculatorDialog = false
                calculatorSelectedEmployeeId = null
            }
        )
    }
    paySalarySummary?.let { sum ->
        SalaryPaymentDialog(
            summary = sum,
            yearMonth = selectedYearMonth,
            onDismiss = { paySalarySummary = null },
            onConfirmPay = { amount, date, method, note ->
                viewModel.markSalaryPaid(
                    employee = sum.employee,
                    amount = amount,
                    paymentDate = date,
                    paymentMethod = method,
                    note = note,
                    onComplete = { paySalarySummary = null }
                )
            }
        )
    }
    if (showBulkPayDialog) {
        BulkSalaryPaymentDialog(
            summaries = summaries,
            yearMonth = selectedYearMonth,
            onDismiss = { showBulkPayDialog = false },
            onConfirmBulkPay = { date, method ->
                viewModel.markAllSalariesPaid(paymentDate = date, paymentMethod = method, onComplete = { showBulkPayDialog = false })
            }
        )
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
    adjustmentEmployee?.let { emp ->
        AddAdjustmentDialog(
            employee = emp,
            yearMonth = selectedYearMonth,
            onDismiss = { adjustmentEmployee = null },
            onSave = { type, amount, note ->
                viewModel.addAdjustment(emp.id, type, amount, note)
                adjustmentEmployee = null
            }
        )
    }
    if (showExportDialog) {
        SalaryReportExportDialog(
            settings = settings,
            yearMonth = selectedYearMonth,
            summaries = summaries,
            onDismiss = { showExportDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SalaryEmployeeCard(
    summary: MonthlyEmployeeSummary,
    showSensitiveInfo: Boolean = false,
    onOpenSlip: () -> Unit,
    onAddAdjustment: () -> Unit,
    onOpenCalculator: () -> Unit = {},
    onPaySalary: () -> Unit = {},
    onMarkUnpaid: () -> Unit = {}
) {
    val emp = summary.employee
    val calc = summary.salaryCalculation
    val isPaid = summary.isSalaryPaid
    val paymentRecord = summary.salaryPaymentRecord
    val c = LocalAppColors.current
    val tr = remember { Locale("tr", "TR") }
    val attendanceDeduction = calc.absenteeismDeduction + calc.lateArrivalDeduction + calc.earlyLeaveDeduction

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, if (isPaid) c.statusPresentBorder else c.outlineVariant),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(name = emp.fullName, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(emp.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${emp.department} · ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                StatusPill(
                    label = if (isPaid) "Ödendi" else "Bekliyor",
                    fgColor = if (isPaid) c.statusPresentFg else c.statusLateFg,
                    bgColor = if (isPaid) c.statusPresentBg else c.statusLateBg
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Ödenecek net", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Text(
                        NumberFormatUtils.formatCurrency(calc.netPayableSalary),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) c.statusPresentFg else c.textPrimary,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${summary.daysPresent} gün · ${String.format(tr, "%.1f", calc.actualTrackedHours)} sa",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textPrimary
                    )
                    Text("Birim ${NumberFormatUtils.formatCurrency(calc.hourlyRate)}/sa", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                }
            }

            if (isPaid && paymentRecord != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${paymentRecord.paymentDate} · ${paymentRecord.paymentMethod} ile ödendi · giderlere eklendi",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.statusPresentFg
                )
            }

            // Kalem dökümü
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = c.outlineVariant)
            Spacer(Modifier.height(4.dp))
            KeyValueRow("Taban maaş", NumberFormatUtils.formatCurrency(calc.baseSalary))
            if (calc.overtimeHours > 0 || calc.overtimeEarnings > 0) {
                KeyValueRow("Fazla mesai (${String.format(tr, "%.1f", calc.overtimeHours)} sa)", "+${NumberFormatUtils.formatCurrency(calc.overtimeEarnings)}", valueColor = c.statusPresentFg)
            }
            if (calc.holidayExtraPay > 0.0) {
                KeyValueRow("Resmi tatil ek ücreti", "+${NumberFormatUtils.formatCurrency(calc.holidayExtraPay)}", valueColor = c.statusPresentFg)
            }
            KeyValueRow(
                "Devamsızlık / geç / erken",
                "−${NumberFormatUtils.formatCurrency(attendanceDeduction)}",
                valueColor = if (attendanceDeduction > 0) c.statusAbsentFg else c.textSecondary
            )
            KeyValueRow(
                "Avans",
                "−${NumberFormatUtils.formatCurrency(calc.advancesDeduction)}",
                valueColor = if (calc.advancesDeduction > 0) c.statusLateFg else c.textSecondary
            )

            // Özlük, izin etiketleri
            val tags = buildList {
                if (emp.nationalId.isNotBlank()) add("TC ${PrivacyMaskUtils.maskTcKimlik(emp.nationalId, revealed = showSensitiveInfo)}")
                if (emp.sgkJobCode.isNotBlank()) add("SGK ${emp.sgkJobCode}")
                if (summary.daysLeavePaid > 0) add("Yıllık izin ${summary.daysLeavePaid}g")
                if (summary.daysSickReport > 0) add("Raporlu (01) ${summary.daysSickReport}g")
                if (summary.daysLeaveUnpaid > 0) add("Ücretsiz (21) ${summary.daysLeaveUnpaid}g")
            }
            if (tags.isNotEmpty() || emp.iban.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { t -> StatusPill(label = t, fgColor = c.textSecondary, bgColor = c.surfaceContainer) }
                }
                if (emp.iban.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "IBAN ${PrivacyMaskUtils.maskIban(emp.iban, revealed = showSensitiveInfo)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!isPaid) {
                Button(
                    onClick = onPaySalary,
                    colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.PriceCheck, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Maaşı öde", style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isPaid) {
                    CardAction("Ödemeyi geri al", null, c.statusAbsentFg, Modifier.weight(1f), onMarkUnpaid)
                } else {
                    CardAction("Hesapla", Icons.Default.Calculate, c.primary, Modifier.weight(1f), onOpenCalculator)
                }
                CardAction("Avans", Icons.Default.Add, c.primary, Modifier.weight(1f), onAddAdjustment)
                CardAction("Pusula", Icons.AutoMirrored.Filled.ReceiptLong, c.primary, Modifier.weight(1f), onOpenSlip)
            }
        }
    }
}

@Composable
private fun CardAction(label: String, icon: ImageVector?, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = c.surfaceContainerLow,
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
