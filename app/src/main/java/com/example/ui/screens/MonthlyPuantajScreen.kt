package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttendanceStatus
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.TextileDepartments
import com.example.ui.components.EmptyState
import com.example.ui.components.PuantajExportDialog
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
import com.example.ui.theme.StatusEarlyBg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils
import com.example.util.TurkishHolidays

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

    var selectedSalarySlipSummary by remember { mutableStateOf<MonthlyEmployeeSummary?>(null) }
    var expandedEmployeeId by remember { mutableStateOf<Long?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showSensitiveInfo by remember { mutableStateOf(false) }

    val departments = remember(summaries) {
        val dynamicDepts = summaries.map { it.employee.department }.filter { it.isNotBlank() }.distinct()
        val baseDepts = TextileDepartments.ALL
        val combined = (baseDepts + dynamicDepts).distinct()
        listOf("Tümü") + combined
    }

    fun shareMonthlyPuantaj() {
        val text = buildString {
            appendLine("📋 ${settings.companyName.uppercase()}")
            appendLine("🗓️ AY SONU PUANTAJ VE ÇALIŞMA RAPORU")
            appendLine("Dönem: ${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)}")
            appendLine("==========================================")
            summaries.forEachIndexed { index, s ->
                val emp = s.employee
                appendLine("${index + 1}. ${emp.fullName} (${emp.department})")
                appendLine("   • Çalışılan Gün: ${s.daysPresent} gün")
                if (s.daysAbsent > 0) appendLine("   • Devamsızlık: ${s.daysAbsent} gün")
                if (s.daysLate > 0) appendLine("   • Geç Kalma: ${s.daysLate} gün (${TimeUtils.formatMinutesToHours(s.totalLateMinutes)})")
                if (s.daysEarlyLeave > 0) appendLine("   • Erken Çıkış: ${s.daysEarlyLeave} gün (${TimeUtils.formatMinutesToHours(s.totalEarlyMinutes)})")
                if (s.totalOvertimeMinutes > 0) appendLine("   • Fazla Mesai: ${TimeUtils.formatMinutesToHours(s.totalOvertimeMinutes)}")
                appendLine("   💰 Net Ödenecek Maaş: ${TimeUtils.formatCurrency(s.salaryCalculation.netPayableSalary)}")
                appendLine("------------------------------------------")
            }
            val totalPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
            appendLine("💵 TOPLAM MAAŞ BÜTÇESİ: ${TimeUtils.formatCurrency(totalPayroll)}")
            appendLine("==========================================")
            appendLine("Rapor Tarihi: ${TimeUtils.getTodayDateString()}")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Puantaj Raporunu Paylaş")
        context.startActivity(shareIntent)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("monthly_puantaj_screen"),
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
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = PrimarySleek,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnPrimaryContainerSleek
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showSensitiveInfo = !showSensitiveInfo },
                            modifier = Modifier.testTag("puantaj_privacy_toggle")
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

        // Search & Department Filter & Export Section
        item(key = "search_and_filter_section") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                        )

                        Button(
                            onClick = { showExportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF & E-Posta", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Department filter chips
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

        item(key = "sgk_summary_strip") {
            val totOtHours = summaries.sumOf { it.totalOvertimeMinutes } / 60.0
            val totPaidLeave = summaries.sumOf { it.daysLeavePaid }
            val totSick = summaries.sumOf { it.daysSickReport }
            val totUnpaid = summaries.sumOf { it.daysLeaveUnpaid }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = SurfaceVariantSleek,
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Toplam Mesai", fontSize = 10.sp, color = TextSecondarySleek)
                        Text("${String.format(java.util.Locale.US, "%.1f", totOtHours)} Sa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentPinkFg)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Yıllık İzin", fontSize = 10.sp, color = TextSecondarySleek)
                        Text("$totPaidLeave Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.primary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Rapor (01)", fontSize = 10.sp, color = TextSecondarySleek)
                        Text("$totSick Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.accentAmber)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ücretsiz (21)", fontSize = 10.sp, color = TextSecondarySleek)
                        Text("$totUnpaid Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusAbsentFg)
                    }
                }
            }
        }

        item(key = "divider") {
            HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Puantaj List or Empty State
        if (summaries.isEmpty()) {
            item(key = "empty_puantaj") {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                    EmptyState(
                        icon = Icons.Default.CalendarMonth,
                        title = "Puantaj kaydı bulunamadı",
                        description = "Seçili dönem veya filtre için personel puantaj verisi bulunmuyor.",
                        modifier = Modifier.testTag("puantaj_empty_state")
                    )
                }
            }
        } else {
            items(summaries, key = { it.employee.id }) { summary ->
                val isExpanded = expandedEmployeeId == summary.employee.id
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                    PuantajCard(
                        summary = summary,
                        showSensitiveInfo = showSensitiveInfo,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedEmployeeId = if (isExpanded) null else summary.employee.id
                        },
                        onOpenSalarySlip = {
                            selectedSalarySlipSummary = summary
                        }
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
            onDeleteAdjustment = { adj ->
                viewModel.deleteAdjustment(adj)
            }
        )
    }

    if (showExportDialog) {
        PuantajExportDialog(
            settings = settings,
            yearMonth = selectedYearMonth,
            summaries = summaries,
            userEmail = null,
            authorName = "Ahmet Turan",
            onDismiss = { showExportDialog = false }
        )
    }
}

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

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainerSleek),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emp.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryContainerSleek
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(emp.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        Text("${emp.department} • ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)

                        // Özlük & Banka Bilgisi (KVKK Maskeli)
                        if (emp.nationalId.isNotBlank() || emp.sgkJobCode.isNotBlank() || emp.iban.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (emp.nationalId.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLeaveBg) {
                                        Text(
                                            "TC: ${PrivacyMaskUtils.maskTcKimlik(emp.nationalId, showSensitiveInfo)}",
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
                                    "IBAN: ${PrivacyMaskUtils.maskIban(emp.iban, showSensitiveInfo)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.5.sp,
                                    color = TextSecondarySleek,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = { onToggleExpand() }) {
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Kapat" else "Aç",
                        tint = PrimarySleek
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Fast Grid Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatBadge("Çalışılan", "${summary.daysPresent} Gün", StatusPresentFg, StatusPresentBg, Modifier.weight(1f))
                StatBadge("Devamsız", "${summary.daysAbsent} Gün", if (summary.daysAbsent > 0) StatusAbsentFg else TextSecondarySleek, if (summary.daysAbsent > 0) StatusAbsentBg else SurfaceVariantSleek, Modifier.weight(1f))
                StatBadge("Geç/Erken", TimeUtils.formatMinutesToHours(summary.totalLateMinutes + summary.totalEarlyMinutes), if (summary.totalLateMinutes + summary.totalEarlyMinutes > 0) StatusLateFg else TextSecondarySleek, if (summary.totalLateMinutes + summary.totalEarlyMinutes > 0) StatusLateBg else SurfaceVariantSleek, Modifier.weight(1.1f))
                StatBadge("Mesai", TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes), if (summary.totalOvertimeMinutes > 0) AccentPinkFg else TextSecondarySleek, if (summary.totalOvertimeMinutes > 0) AccentPinkBg else SurfaceVariantSleek, Modifier.weight(1f))
            }

            // SGK Eksik Gün & Resmi Tatil Dağılımı Çubuğu
            if (summary.daysLeavePaid > 0 || summary.daysSickReport > 0 || summary.daysLeaveUnpaid > 0 || calc.holidayExtraPay > 0.0) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (calc.holidayExtraPay > 0.0) {
                        Surface(shape = RoundedCornerShape(6.dp), color = AccentAmber.copy(alpha = 0.16f)) {
                            Text(
                                "Resmi Tatil Ek: +${TimeUtils.formatCurrency(calc.holidayExtraPay)}",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = AccentAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (summary.daysLeavePaid > 0) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LocalAppColors.current.statusLeaveBg) {
                            Text("Ücretli İzin: ${summary.daysLeavePaid} gün", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusLeaveFg, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (summary.daysSickReport > 0) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LocalAppColors.current.statusLateBg) {
                            Text("Raporlu (01): ${summary.daysSickReport} gün", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusLateFg, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (summary.daysLeaveUnpaid > 0) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LocalAppColors.current.statusAbsentBg) {
                            Text("Ücretsiz (21): ${summary.daysLeaveUnpaid} gün", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusAbsentFg, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ayrıştırılmış Normal Hakediş ve Fazla Mesai Satırı
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = SurfaceVariantSleek,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Normal Hak Ediş", fontSize = 10.sp, color = TextSecondarySleek)
                        Text(TimeUtils.formatCurrency(calc.baseSalaryEarned), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Fazla Mesai", fontSize = 10.sp, color = TextSecondarySleek)
                        Text(
                            text = if (calc.overtimeEarnings > 0) "+${TimeUtils.formatCurrency(calc.overtimeEarnings)} (${String.format(java.util.Locale.US, "%.1f", summary.totalOvertimeMinutes / 60.0)}s)" else "0.0 Saat",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (calc.overtimeEarnings > 0) AccentPinkFg else TextSecondarySleek
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Net Maaş", fontSize = 10.sp, color = TextSecondarySleek)
                        Text(
                            TimeUtils.formatCurrency(calc.netPayableSalary),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Salary & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Banka / Ödeme", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                    Text(
                        if (emp.iban.isNotBlank()) "Banka Transferi" else "Elden Nakit",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimarySleek
                    )
                }

                Button(
                    onClick = onOpenSalarySlip,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bordro / Pusula", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Expanded Day-by-Day Calendar
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = OutlineSleek.copy(alpha = 0.4f))
                    Text("Ay İçi Günlük Kayıtlar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    Spacer(modifier = Modifier.height(6.dp))

                    if (summary.attendanceMap.isEmpty()) {
                        Text("Bu ay için henüz yoklama kaydı bulunmuyor.", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            summary.attendanceMap.entries.sortedBy { it.key }.forEach { (date, att) ->
                                val holiday = TurkishHolidays.getHoliday(date)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceVariantSleek, shape = MaterialTheme.shapes.extraSmall)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            TimeUtils.formatDateToShortDisplay(date),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimarySleek
                                        )
                                        if (holiday != null) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = AccentAmber.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = if (holiday.isHalfDay) "Arife" else "Resmi Tatil",
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AccentAmber
                                                )
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            if (holiday != null && att.status == AttendanceStatus.ABSENT) "Resmi Tatil (Ücretli)" else att.status.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                holiday != null && att.status == AttendanceStatus.ABSENT -> PrimarySleek
                                                att.status == AttendanceStatus.PRESENT -> StatusPresentFg
                                                att.status == AttendanceStatus.ABSENT -> StatusAbsentFg
                                                att.status == AttendanceStatus.LATE || att.status == AttendanceStatus.LATE_AND_EARLY -> StatusLateFg
                                                att.status == AttendanceStatus.EARLY_LEAVE -> StatusEarlyFg
                                                else -> PrimarySleek
                                            }
                                        )
                                        if (att.lateMinutes > 0) Text("(+${att.lateMinutes} dk)", style = MaterialTheme.typography.labelSmall, color = StatusLateFg)
                                        if (att.earlyMinutes > 0) Text("(-${att.earlyMinutes} dk)", style = MaterialTheme.typography.labelSmall, color = StatusEarlyFg)
                                        if (att.overtimeMinutes > 0) Text("+${att.overtimeMinutes / 60.0}s mesai", style = MaterialTheme.typography.labelSmall, color = PrimarySleek)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, fgColor: Color, bgColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextSecondarySleek, maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = fgColor, maxLines = 1)
        }
    }
}

