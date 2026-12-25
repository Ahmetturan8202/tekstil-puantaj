package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmployeeEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.TextileDepartments
import com.example.ui.components.AddAdjustmentDialog
import com.example.ui.components.BulkSalaryPaymentDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.PayrollCalculatorDialog
import com.example.ui.components.PuantajExportDialog
import com.example.ui.components.SalaryReportExportDialog
import com.example.ui.components.SalaryPaymentDialog
import com.example.ui.components.SalarySlipDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentPinkBg
import com.example.ui.theme.AccentPinkFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.NumberFormatUtils
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PriceCheck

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
        val baseDepts = TextileDepartments.ALL
        val combined = (baseDepts + dynamicDepts).distinct()
        listOf("Tümü") + combined
    }

    val totalBasePayroll = summaries.sumOf { it.salaryCalculation.baseSalary }
    val totalNetPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalDeductions = summaries.sumOf { it.salaryCalculation.totalDeductions }
    val totalOvertimePay = summaries.sumOf { it.salaryCalculation.overtimeEarnings }
    val totalAdvances = summaries.sumOf { it.salaryCalculation.advancesDeduction }

    val paidCount = summaries.count { it.isSalaryPaid }
    val unpaidCount = summaries.count { !it.isSalaryPaid }
    val totalPaidAmount = summaries.filter { it.isSalaryPaid }.sumOf { it.salaryCalculation.netPayableSalary }
    val totalUnpaidAmount = summaries.filter { !it.isSalaryPaid }.sumOf { it.salaryCalculation.netPayableSalary }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("salary_report_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Sleek Month Selector Header
        item(key = "month_selector") {
            Surface(
                color = PrimaryContainerSleek,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.goToPreviousMonth() }) {
                        Icon(
                            Icons.Default.ArrowBackIosNew,
                            contentDescription = "Önceki Ay",
                            tint = OnPrimaryContainerSleek,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Payment,
                            contentDescription = null,
                            tint = PrimarySleek,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} Maaş Raporu",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnPrimaryContainerSleek
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showSensitiveInfo = !showSensitiveInfo },
                            modifier = Modifier.testTag("salary_privacy_toggle")
                        ) {
                            Icon(
                                imageVector = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showSensitiveInfo) "TC ve IBAN gizle" else "TC ve IBAN göster",
                                tint = OnPrimaryContainerSleek
                            )
                        }
                        IconButton(onClick = { viewModel.goToNextMonth() }) {
                            Icon(
                                Icons.Default.ArrowForwardIos,
                                contentDescription = "Sonraki Ay",
                                tint = OnPrimaryContainerSleek,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Summary Payroll Overview Card
        item(key = "payroll_overview_card") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TOPLAM ÖDENECEK MAAŞ BÜTÇESİ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = NumberFormatUtils.formatCurrency(totalNetPayroll),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimarySleek
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    calculatorSelectedEmployeeId = null
                                    showPayrollCalculatorDialog = true
                                },
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.5.dp, PrimarySleek),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hesaplayıcı", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimarySleek)
                            }

                            Button(
                                onClick = { showExportDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("report_export_pdf_excel_btn")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rapor Çıktısı Al (PDF/Excel)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Salary Payment Status Summary Strip
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = SurfaceVariantSleek,
                        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = StatusPresentBg,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusPresentFg, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Ödenen: $paidCount kişi", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = TextSecondarySleek)
                                        Text(NumberFormatUtils.formatCurrency(totalPaidAmount), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = StatusPresentFg)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = LocalAppColors.current.statusLateBg,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = LocalAppColors.current.accentAmber, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Kalan: $unpaidCount kişi", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = TextSecondarySleek)
                                        Text(NumberFormatUtils.formatCurrency(totalUnpaidAmount), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LocalAppColors.current.accentAmber)
                                    }
                                }
                            }

                            if (unpaidCount > 0) {
                                Button(
                                    onClick = { showBulkPayDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                                    shape = MaterialTheme.shapes.extraSmall,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tümünü Öde", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PayrollMetricBadge(
                            title = "Kesintiler",
                            value = "-${NumberFormatUtils.formatCurrency(totalDeductions)}",
                            icon = Icons.Default.TrendingDown,
                            color = StatusAbsentFg,
                            modifier = Modifier.weight(1f)
                        )
                        PayrollMetricBadge(
                            title = "Fazla Mesai",
                            value = "+${NumberFormatUtils.formatCurrency(totalOvertimePay)}",
                            icon = Icons.Default.TrendingUp,
                            color = PrimarySleek,
                            modifier = Modifier.weight(1f)
                        )
                        PayrollMetricBadge(
                            title = "Avanslar",
                            value = "-${NumberFormatUtils.formatCurrency(totalAdvances)}",
                            icon = Icons.Default.AttachMoney,
                            color = LocalAppColors.current.accentAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item(key = "search_and_filters") {
            // Search & Filter Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Personel veya bölüm ara...", style = MaterialTheme.typography.bodyMedium, color = TextSecondarySleek) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextPrimarySleek) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Temizle", tint = TextPrimarySleek)
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        departments.forEach { dept ->
                            val isSelected = (selectedDept == dept) || (dept == "Tümü" && (selectedDept == null || selectedDept == "Tümü"))
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setDepartmentFilter(if (dept == "Tümü") null else dept) },
                                label = { Text(dept, style = MaterialTheme.typography.labelSmall, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold) },
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimarySleek,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceVariantSleek,
                                    labelColor = TextPrimarySleek
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = OutlineSleek
                                )
                            )
                        }
                    }
                }
            }
        }

        item(key = "divider") {
            HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Salary Cards List
        if (summaries.isEmpty()) {
            item(key = "empty_salary_state") {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    EmptyState(
                        icon = Icons.Default.Payments,
                        title = "Maaş kaydı bulunamadı",
                        description = "Seçili dönem veya arama kriterleri için görüntülenecek personel maaş kaydı bulunmuyor."
                    )
                }
            }
        } else {
            items(summaries, key = { it.employee.id }) { summary ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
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
                viewModel.markAllSalariesPaid(
                    paymentDate = date,
                    paymentMethod = method,
                    onComplete = { showBulkPayDialog = false }
                )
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

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isPaid) StatusPresentFg.copy(alpha = 0.4f) else OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row with Name and Net Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emp.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        Spacer(modifier = Modifier.width(6.dp))
                        if (isPaid) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StatusPresentBg,
                                border = BorderStroke(1.dp, StatusPresentFg.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusPresentFg, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("ÖDENDİ", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = StatusPresentFg)
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LocalAppColors.current.statusLateBg,
                                border = BorderStroke(1.dp, LocalAppColors.current.accentAmber.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = LocalAppColors.current.accentAmber, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("BEKLİYOR", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.accentAmber)
                                }
                            }
                        }
                    }
                    Text("${emp.department} • ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)

                    // Özlük & Banka Bilgisi
                    if (emp.nationalId.isNotBlank() || emp.sgkJobCode.isNotBlank() || emp.iban.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (emp.nationalId.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLeaveBg) {
                                    Text(
                                        "TC: ${PrivacyMaskUtils.maskTcKimlik(emp.nationalId, revealed = showSensitiveInfo)}",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        fontSize = 9.5.sp,
                                        color = LocalAppColors.current.statusLeaveFg,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (emp.sgkJobCode.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusPresentBg) {
                                    Text("SGK: ${emp.sgkJobCode}", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontSize = 9.5.sp, color = LocalAppColors.current.statusPresentFg, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        if (emp.iban.isNotBlank()) {
                            Text(
                                "IBAN: ${PrivacyMaskUtils.maskIban(emp.iban, revealed = showSensitiveInfo)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = TextSecondarySleek,
                                maxLines = 1
                            )
                        }
                    }

                    // SGK Eksik Gün, Resmi Tatil & İzin Dağılımı
                    if (summary.daysLeavePaid > 0 || summary.daysSickReport > 0 || summary.daysLeaveUnpaid > 0 || calc.holidayExtraPay > 0.0) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (calc.holidayExtraPay > 0.0) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.primaryContainer) {
                                    Text(
                                        "Resmi Tatil: +${NumberFormatUtils.formatCurrency(calc.holidayExtraPay)}",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LocalAppColors.current.onPrimaryContainer
                                    )
                                }
                            }
                            if (summary.daysLeavePaid > 0) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLeaveBg) {
                                    Text("Yıllık İzin: ${summary.daysLeavePaid}g", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontSize = 9.5.sp, color = LocalAppColors.current.statusLeaveFg)
                                }
                            }
                            if (summary.daysSickReport > 0) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLateBg) {
                                    Text("Raporlu (01): ${summary.daysSickReport}g", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontSize = 9.5.sp, color = LocalAppColors.current.statusLateFg)
                                }
                            }
                            if (summary.daysLeaveUnpaid > 0) {
                                Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusAbsentBg) {
                                    Text("Ücretsiz (21): ${summary.daysLeaveUnpaid}g", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontSize = 9.5.sp, color = LocalAppColors.current.statusAbsentFg)
                                }
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Ödenecek Net", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                    Text(
                        NumberFormatUtils.formatCurrency(calc.netPayableSalary),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) StatusPresentFg else PrimarySleek
                    )
                }
            }

            // Payment Details snippet if paid
            if (isPaid && paymentRecord != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusPresentBg.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "✓ ${paymentRecord.paymentDate} • ${paymentRecord.paymentMethod} ile ödendi",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = StatusPresentFg,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Giderlere Eklendi",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = StatusPresentFg.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hours & Rate Bar
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = PrimaryContainerSleek.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏱️ ${summary.daysPresent} gün • ${String.format(java.util.Locale("tr", "TR"), "%.1f", calc.actualTrackedHours)} sa Fiili" + if (calc.overtimeHours > 0) " • +${String.format(java.util.Locale("tr", "TR"), "%.1f", calc.overtimeHours)} sa Mesai" else "",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimarySleek
                    )
                    Text(
                        text = "Birim: ${NumberFormatUtils.formatCurrency(calc.hourlyRate)}/sa",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondarySleek
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Breakdown Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Taban", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek)
                        Text(NumberFormatUtils.formatCurrency(calc.baseSalary), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (calc.absenteeismDeduction + calc.lateArrivalDeduction + calc.earlyLeaveDeduction > 0) StatusAbsentBg else SurfaceVariantSleek,
                    border = BorderStroke(1.dp, if (calc.absenteeismDeduction + calc.lateArrivalDeduction + calc.earlyLeaveDeduction > 0) StatusAbsentFg.copy(alpha = 0.2f) else OutlineSleek.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Kesinti", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek)
                        Text(
                            "-${NumberFormatUtils.formatCurrency(calc.absenteeismDeduction + calc.lateArrivalDeduction + calc.earlyLeaveDeduction)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (calc.absenteeismDeduction + calc.lateArrivalDeduction + calc.earlyLeaveDeduction > 0) StatusAbsentFg else TextSecondarySleek
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (calc.overtimeEarnings > 0) AccentPinkBg else SurfaceVariantSleek,
                    border = BorderStroke(1.dp, if (calc.overtimeEarnings > 0) AccentPinkFg.copy(alpha = 0.2f) else OutlineSleek.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mesai", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek)
                        Text(
                            "+${NumberFormatUtils.formatCurrency(calc.overtimeEarnings)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (calc.overtimeEarnings > 0) AccentPinkFg else TextSecondarySleek
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (calc.advancesDeduction > 0) LocalAppColors.current.statusLateBg else SurfaceVariantSleek,
                    border = BorderStroke(1.dp, if (calc.advancesDeduction > 0) LocalAppColors.current.accentAmber.copy(alpha = 0.2f) else OutlineSleek.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Avans", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek)
                        Text(
                            "-${NumberFormatUtils.formatCurrency(calc.advancesDeduction)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (calc.advancesDeduction > 0) LocalAppColors.current.accentAmber else TextSecondarySleek
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Salary Pay / Unpaid Button Row
            if (!isPaid) {
                Button(
                    onClick = onPaySalary,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.PriceCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Maaş Ödemesi Yap (${NumberFormatUtils.formatCurrency(calc.netPayableSalary)})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Secondary Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPaid) {
                    OutlinedButton(
                        onClick = onMarkUnpaid,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, StatusAbsentFg.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "Ödenmedi Yap",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusAbsentFg,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenCalculator,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            "Hesapla",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimarySleek,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                OutlinedButton(
                    onClick = onAddAdjustment,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1.1f)
                        .defaultMinSize(minHeight = 48.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        "Avans/Prim",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimarySleek,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Button(
                    onClick = onOpenSlip,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1.2f)
                        .defaultMinSize(minHeight = 48.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        "Pusula/Detay",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun PayrollMetricBadge(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = SurfaceVariantSleek,
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek, maxLines = 1)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}

