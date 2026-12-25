package com.example.ui.components

import androidx.compose.foundation.layout.widthIn
import com.example.ui.theme.LocalAppColors

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.SalaryType
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.PayrollCalculator
import com.example.util.TimeUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollCalculatorDialog(
    summaries: List<MonthlyEmployeeSummary>,
    settings: CompanySettingsEntity,
    selectedYearMonth: String,
    initialSelectedEmployeeId: Long? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Detaylı Bordro & Formüller, 1: Canlı Simülatör, 2: Toplu İcmal
    var selectedEmpId by remember {
        mutableStateOf(
            initialSelectedEmployeeId ?: summaries.firstOrNull()?.employee?.id
        )
    }

    val selectedSummary = summaries.find { it.employee.id == selectedEmpId } ?: summaries.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(0.92f)
            .testTag("payroll_calculator_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainerSleek),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Calculate,
                            contentDescription = null,
                            tint = PrimarySleek,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Otomatik Maaş & Puantaj Hesaplayıcı",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} • Saat Bazlı Bordro Motoru",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextSecondarySleek)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxSize()) {
                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceVariantSleek.copy(alpha = 0.5f),
                    contentColor = PrimarySleek,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "Bordro",
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "Simülatör",
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                "Toplu icmal",
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    0 -> DetailedPayrollInspectionTab(
                        summaries = summaries,
                        selectedSummary = selectedSummary,
                        settings = settings,
                        onSelectEmployee = { selectedEmpId = it }
                    )
                    1 -> LivePayrollSimulatorTab(
                        settings = settings,
                        initialEmployee = selectedSummary?.employee
                    )
                    2 -> BatchPayrollOverviewTab(
                        summaries = summaries,
                        settings = settings,
                        selectedYearMonth = selectedYearMonth
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Kapat", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailedPayrollInspectionTab(
    summaries: List<MonthlyEmployeeSummary>,
    selectedSummary: MonthlyEmployeeSummary?,
    settings: CompanySettingsEntity,
    onSelectEmployee: (Long) -> Unit
) {
    if (summaries.isEmpty() || selectedSummary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Hesaplanmış personel kaydı bulunamadı.", color = TextSecondarySleek)
        }
        return
    }

    var isDropdownExpanded by remember { mutableStateOf(false) }
    var showAllFormulas by remember { mutableStateOf(true) }

    val dailyHours = TimeUtils.calculateDailyStandardHours(
        settings.shiftStartTime,
        settings.shiftEndTime,
        settings.lunchBreakMinutes
    )

    val payrollInput = PayrollCalculator.PayrollInput(
        employee = selectedSummary.employee,
        baseSalary = selectedSummary.employee.baseSalary,
        salaryType = selectedSummary.employee.salaryType,
        standardWorkDays = settings.monthlyStandardWorkDays.coerceAtLeast(1),
        dailyStandardHours = dailyHours,
        overtimeMultiplier = settings.overtimeMultiplier,
        deductLateArrivals = settings.deductLateArrivals,
        deductEarlyLeaves = settings.deductEarlyLeaves,
        daysPresent = selectedSummary.daysPresent,
        daysAbsent = selectedSummary.daysAbsent,
        daysLeavePaid = selectedSummary.daysLeavePaid,
        daysLeaveUnpaid = selectedSummary.daysLeaveUnpaid,
        daysSickReport = selectedSummary.daysSickReport,
        totalLateMinutes = selectedSummary.totalLateMinutes,
        totalEarlyMinutes = selectedSummary.totalEarlyMinutes,
        totalOvertimeMinutes = selectedSummary.totalOvertimeMinutes,
        holidayWorkedDays = selectedSummary.holidayWorkedDays,
        payExtraForHolidayWork = settings.payExtraForHolidayWork,
        adjustments = selectedSummary.adjustments
    )

    val detailedReport = remember(selectedSummary, settings) {
        PayrollCalculator.calculateDetailed(payrollInput)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Employee Selector Dropdown
        ExposedDropdownMenuBox(
            expanded = isDropdownExpanded,
            onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = "${selectedSummary.employee.fullName} (${selectedSummary.employee.department} - ${selectedSummary.employee.roleTitle})",
                onValueChange = {},
                readOnly = true,
                label = { Text("Personel Seçin") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            )
            ExposedDropdownMenu(
                expanded = isDropdownExpanded,
                onDismissRequest = { isDropdownExpanded = false }
            ) {
                summaries.forEach { summary ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(summary.employee.fullName, fontWeight = FontWeight.Bold)
                                Text(
                                    "${summary.employee.department} • ${summary.employee.salaryType.title}: ${TimeUtils.formatCurrency(summary.employee.baseSalary)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondarySleek
                                )
                            }
                        },
                        onClick = {
                            onSelectEmployee(summary.employee.id)
                            isDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Net Salary Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = PrimaryContainerSleek),
            border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hesaplanan net maaş",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryContainerSleek,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = selectedSummary.employee.salaryType.title,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Text(
                    text = TimeUtils.formatCurrency(detailedReport.netPayableSalary),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimarySleek,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(10.dp))

                // Rate Breakdown Grid (2 x 2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        RateCell("Taban ücret", TimeUtils.formatCurrency(detailedReport.baseSalary), Modifier.weight(1f))
                        RateCell("Günlük birim", TimeUtils.formatCurrency(detailedReport.dailyRate), Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth()) {
                        RateCell("Saatlik birim", TimeUtils.formatCurrency(detailedReport.hourlyRate), Modifier.weight(1f))
                        RateCell("Dakika birimi", String.format(Locale.US, "%.2f ₺", detailedReport.minuteRate), Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Tracked Attendance Hours Breakdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OutlineSleek)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Takip Edilen Çalışma Saatleri & Puantaj",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HourStatBox(
                        title = "Planlanan",
                        value = "${String.format(Locale.US, "%.1f", detailedReport.expectedMonthlyHours)} sa",
                        subtitle = "${detailedReport.standardWorkDays} gün × ${String.format(Locale.US, "%.1f", dailyHours)} sa",
                        color = PrimarySleek,
                        modifier = Modifier.weight(1f)
                    )
                    HourStatBox(
                        title = "Fiili Çalışılan",
                        value = "${String.format(Locale.US, "%.1f", detailedReport.actualWorkedHours)} sa",
                        subtitle = "${detailedReport.workedDays} gün hazır",
                        color = StatusPresentFg,
                        modifier = Modifier.weight(1f)
                    )
                    HourStatBox(
                        title = "Fazla Mesai",
                        value = "${String.format(Locale.US, "%.1f", detailedReport.overtimeHours)} sa",
                        subtitle = "+${TimeUtils.formatCurrency(detailedReport.overtimeEarnings)}",
                        color = LocalAppColors.current.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (detailedReport.lostHours > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StatusAbsentBg.copy(alpha = 0.5f), MaterialTheme.shapes.extraSmall)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = StatusAbsentFg, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Geç kalma / erken çıkış kaynaklı ${String.format(Locale.US, "%.1f", detailedReport.lostHours)} saat (${TimeUtils.formatMinutesToHours(detailedReport.totalLateMinutes + detailedReport.totalEarlyMinutes)}) çalışma kaybı kesildi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusAbsentFg
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Step-by-Step Mathematical Formulas Audit Trail
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = SurfaceVariantSleek.copy(alpha = 0.3f)),
            border = BorderStroke(1.dp, OutlineSleek)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAllFormulas = !showAllFormulas },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Functions, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Matematiksel Hesaplama Adımları & Formüller",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                    }
                    Icon(
                        if (showAllFormulas) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TextSecondarySleek
                    )
                }

                AnimatedVisibility(visible = showAllFormulas) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        detailedReport.formulaSteps.forEachIndexed { index, step ->
                            FormulaStepRow(step = step, index = index + 1)
                            if (index < detailedReport.formulaSteps.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = OutlineVariantSleek.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaStepRow(step: PayrollCalculator.PayrollFormulaItem, index: Int) {
    val resultColor = when (step.isPositive) {
        true -> StatusPresentFg
        false -> StatusAbsentFg
        null -> TextPrimarySleek
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainerSleek),
                contentAlignment = Alignment.Center
            ) {
                Text("$index", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimarySleek)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                step.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimarySleek,
                modifier = Modifier.weight(1f)
            )
        }
        Column(modifier = Modifier.fillMaxWidth().padding(start = 36.dp, top = 2.dp)) {
            Text(
                text = step.resultFormatted,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = resultColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(step.description, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = step.formula,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = PrimarySleek,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainerSleek.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun RateCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek, maxLines = 1)
    }
}
@Composable
private fun HourStatBox(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek, fontSize = 10.sp)
        }
    }
}

@Composable
private fun LivePayrollSimulatorTab(
    settings: CompanySettingsEntity,
    initialEmployee: com.example.data.model.EmployeeEntity?
) {
    var salaryType by remember { mutableStateOf(initialEmployee?.salaryType ?: SalaryType.MONTHLY) }
    var baseSalaryInput by remember { mutableStateOf((initialEmployee?.baseSalary ?: 35000.0).toInt().toString()) }
    var standardDays by remember { mutableIntStateOf(settings.monthlyStandardWorkDays) }
    var dailyHours by remember {
        mutableDoubleStateOf(
            TimeUtils.calculateDailyStandardHours(
                settings.shiftStartTime,
                settings.shiftEndTime,
                settings.lunchBreakMinutes
            )
        )
    }
    var workedDays by remember { mutableIntStateOf(24) }
    var overtimeHours by remember { mutableDoubleStateOf(12.0) }
    var lateMinutes by remember { mutableIntStateOf(45) }
    var earlyMinutes by remember { mutableIntStateOf(0) }
    var absentDays by remember { mutableIntStateOf(1) }
    var unpaidLeaveDays by remember { mutableIntStateOf(1) }
    var advancesInput by remember { mutableStateOf("0") }
    var bonusesInput by remember { mutableStateOf("2500") }
    var overtimeMultiplier by remember { mutableDoubleStateOf(settings.overtimeMultiplier) }

    val baseSalary = baseSalaryInput.toDoubleOrNull() ?: 0.0
    val advances = advancesInput.toDoubleOrNull() ?: 0.0
    val bonuses = bonusesInput.toDoubleOrNull() ?: 0.0

    val simResult = remember(
        baseSalary, salaryType, standardDays, dailyHours, workedDays,
        overtimeHours, lateMinutes, earlyMinutes, absentDays, unpaidLeaveDays,
        advances, bonuses, overtimeMultiplier
    ) {
        PayrollCalculator.simulate(
            baseSalary = baseSalary,
            salaryType = salaryType,
            standardDays = standardDays,
            dailyHours = dailyHours,
            workedDays = workedDays,
            overtimeHours = overtimeHours,
            lateMinutes = lateMinutes,
            earlyMinutes = earlyMinutes,
            absentDays = absentDays,
            unpaidLeaveDays = unpaidLeaveDays,
            paidLeaveDays = 0,
            advances = advances,
            bonuses = bonuses,
            penalties = 0.0,
            deductLate = true,
            deductEarly = true,
            overtimeMultiplier = overtimeMultiplier
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Result Summary Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = PrimarySleek)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        "Simülasyon net maaş",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        TimeUtils.formatCurrency(simResult.netPayableSalary),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Saat başı ${TimeUtils.formatCurrency(simResult.hourlyRate)}",
                        "${String.format(Locale.US, "%.1f", simResult.actualWorkedHours)} saat çalışma"
                    ).forEach { info ->
                        Text(
                            info,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Contract & Base Pay Controls
        Text("Sözleşme & Taban Ücret", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SalaryType.values().forEach { type ->
                FilterChip(
                    selected = salaryType == type,
                    onClick = { salaryType = type },
                    label = { Text(type.title.substringBefore(" "), maxLines = 1, softWrap = false, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryContainerSleek,
                        selectedLabelColor = PrimarySleek
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = baseSalaryInput,
            onValueChange = { baseSalaryInput = it },
            label = { Text("Taban Ücret (₺)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Work Days & Hours Sliders
        Text("Fiili Çalışma & Puantaj Parametreleri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        SimulatorSliderItem(
            title = "Çalışılan Gün",
            valueText = "$workedDays gün",
            value = workedDays.toFloat(),
            range = 0f..31f,
            onValueChange = { workedDays = it.toInt() }
        )

        SimulatorSliderItem(
            title = "Fazla Mesai Saati",
            valueText = "${String.format(Locale.US, "%.1f", overtimeHours)} saat (+${TimeUtils.formatCurrency(simResult.overtimeEarnings)})",
            value = overtimeHours.toFloat(),
            range = 0f..60f,
            onValueChange = { overtimeHours = it.toDouble() }
        )

        SimulatorSliderItem(
            title = "Geç Kalma Süresi",
            valueText = "$lateMinutes dakika (-${TimeUtils.formatCurrency(simResult.lateArrivalDeduction)})",
            value = lateMinutes.toFloat(),
            range = 0f..300f,
            onValueChange = { lateMinutes = it.toInt() }
        )

        SimulatorSliderItem(
            title = "Devamsızlık (İzinsiz)",
            valueText = "$absentDays gün (-${TimeUtils.formatCurrency(simResult.absenteeismDeduction)})",
            value = absentDays.toFloat(),
            range = 0f..15f,
            onValueChange = { absentDays = it.toInt() }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Advances & Bonuses
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = advancesInput,
                onValueChange = { advancesInput = it },
                label = { Text("Avans (₺)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small
            )

            OutlinedTextField(
                value = bonusesInput,
                onValueChange = { bonusesInput = it },
                label = { Text("Prim / İkramiye (₺)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small
            )
        }
    }
}

@Composable
private fun SimulatorSliderItem(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
            Text(valueText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = PrimarySleek,
                activeTrackColor = PrimarySleek
            )
        )
    }
}

@Composable
private fun BatchPayrollOverviewTab(
    summaries: List<MonthlyEmployeeSummary>,
    settings: CompanySettingsEntity,
    selectedYearMonth: String
) {
    val context = LocalContext.current

    val totalBase = summaries.sumOf { it.salaryCalculation.baseSalary }
    val totalNet = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalDeductions = summaries.sumOf { it.salaryCalculation.totalDeductions }
    val totalOvertime = summaries.sumOf { it.salaryCalculation.overtimeEarnings }
    val totalHoursWorked = summaries.sumOf { it.salaryCalculation.actualTrackedHours }

    fun copyBatchSummaryToClipboard() {
        val text = buildString {
            appendLine("=== ${settings.companyName.uppercase()} - AYLIK BORDRO & PUANTAJ İCMALİ ===")
            appendLine("Dönem: ${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)}")
            appendLine("Personel Sayısı: ${summaries.size}")
            appendLine("Toplam Taban Maaş: ${TimeUtils.formatCurrency(totalBase)}")
            appendLine("Toplam Kesintiler: -${TimeUtils.formatCurrency(totalDeductions)}")
            appendLine("Toplam Mesai Kazancı: +${TimeUtils.formatCurrency(totalOvertime)}")
            appendLine("TOPLAM NET ÖDENECEK: ${TimeUtils.formatCurrency(totalNet)}")
            appendLine("--------------------------------------------------")
            appendLine("Sıra | Personel | Bölüm | Çalışılan Sa | Mesai Sa | Net Maaş")
            summaries.forEachIndexed { i, s ->
                val c = s.salaryCalculation
                appendLine("${i + 1}. ${s.employee.fullName} | ${s.employee.department} | ${String.format(Locale.US, "%.1f", c.actualTrackedHours)} sa | ${String.format(Locale.US, "%.1f", c.overtimeHours)} sa | ${TimeUtils.formatCurrency(c.netPayableSalary)}")
            }
        }

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Toplu Bordro İcmali", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Toplu maaş icmali panoya kopyalandı!", Toast.LENGTH_SHORT).show()
    }

    fun shareBatchSummary() {
        val text = buildString {
            appendLine("📊 ${settings.companyName.uppercase()} - BORDRO İCMALİ")
            appendLine("🗓️ Dönem: ${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)}")
            appendLine("👥 Toplam Personel: ${summaries.size} kişi")
            appendLine("💰 Toplam Net Bütçe: ${TimeUtils.formatCurrency(totalNet)}")
            appendLine("⏱️ Toplam Fiili Çalışma: ${String.format(Locale.US, "%.1f", totalHoursWorked)} saat")
            appendLine("⚡ Toplam Fazla Mesai: +${TimeUtils.formatCurrency(totalOvertime)}")
            appendLine("✂️ Toplam Kesintiler: -${TimeUtils.formatCurrency(totalDeductions)}")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Bordro İcmalini Paylaş"))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Tüm Personellerin Otomatik Maaş Listesi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${summaries.size} Aktif Personel • Toplam Net: ${TimeUtils.formatCurrency(totalNet)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondarySleek
                )
            }

            Row {
                IconButton(onClick = { copyBatchSummaryToClipboard() }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala", tint = PrimarySleek)
                }
                IconButton(onClick = { shareBatchSummary() }) {
                    Icon(Icons.Default.Share, contentDescription = "Paylaş", tint = PrimarySleek)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(summaries) { summary ->
                val calc = summary.salaryCalculation
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, OutlineSleek)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(summary.employee.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${summary.employee.department} • ${summary.daysPresent} gün hazır (${String.format(Locale.US, "%.1f", calc.actualTrackedHours)} sa)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySleek,
                                fontSize = 12.sp
                            )
                            if (calc.overtimeHours > 0) {
                                Text(
                                    "+${String.format(Locale.US, "%.1f", calc.overtimeHours)} sa Mesai (+${TimeUtils.formatCurrency(calc.overtimeEarnings)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalAppColors.current.tertiary,
                                    fontSize = 11.sp
                                )
                            }
                            if (calc.holidayExtraPay > 0) {
                                Text(
                                    "+Resmi Tatil Ek (+${TimeUtils.formatCurrency(calc.holidayExtraPay)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusPresentFg,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                TimeUtils.formatCurrency(calc.netPayableSalary),
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimarySleek,
                                fontSize = 15.sp
                            )
                            Text(
                                "Taban: ${TimeUtils.formatCurrency(calc.baseSalary)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySleek,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
