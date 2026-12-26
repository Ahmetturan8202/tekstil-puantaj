package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.example.data.model.AdjustmentType
import com.example.data.model.MonthlyEmployeeSummary
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmployeeEntity
import com.example.data.model.TextileDepartments
import com.example.ui.components.AddOrEditEmployeeDialog
import com.example.ui.components.AppCard
import com.example.ui.components.AppSearchField
import com.example.ui.components.ChoiceChipRow
import com.example.ui.components.EmptyState
import com.example.ui.components.HeaderIconButton
import com.example.ui.components.InitialAvatar
import com.example.ui.components.ScreenHeader
import com.example.ui.components.SeveranceCalculatorDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalAppColors
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils

@Composable
fun EmployeeManagementScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val allEmployees by viewModel.allEmployees.collectAsStateWithLifecycle()
    val companySettings by viewModel.companySettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDepartmentFilter.collectAsStateWithLifecycle()
    val monthlySummaries by viewModel.monthlySummaries.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val summaryById = remember(monthlySummaries) { monthlySummaries.associateBy { it.employee.id } }
    val c = LocalAppColors.current
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var advanceEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var deletingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var severanceEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var reportEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showBulkRaise by remember { mutableStateOf(false) }
    // Zam kararı patronundur; muhasebeci bu uyarıyı kendi panelindeki "Bordro uyarıları" kartında görür
    val isAccountantMode by viewModel.isAccountantMode.collectAsStateWithLifecycle()
    var showSensitiveInfo by remember { mutableStateOf(false) }

    val departments = remember(allEmployees) {
        val dynamicDepts = allEmployees.map { it.department }.filter { it.isNotBlank() }.distinct()
        listOf("Tümü") + (TextileDepartments.ALL + dynamicDepts).distinct()
    }

    var filteredList = allEmployees
    if (!selectedDept.isNullOrBlank() && selectedDept != "Tümü") {
        filteredList = filteredList.filter { it.department == selectedDept }
    }
    if (searchQuery.isNotBlank()) {
        filteredList = filteredList.filter {
            it.fullName.contains(searchQuery, ignoreCase = true) ||
                it.department.contains(searchQuery, ignoreCase = true) ||
                it.roleTitle.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = c.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(24.dp),
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Personel ekle") },
                modifier = Modifier.testTag("add_employee_fab")
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("employee_management_screen"),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item(key = "header") {
                ScreenHeader(
                    title = "Personel",
            help = "Atölyenizde çalışan herkesin listesi.\n\n• Yeni işçi eklemek için ekle düğmesine basın; adını, maaşını ve telefonunu yazın.\n• Bir kişiye dokunarak bilgilerini düzenleyebilirsiniz.\n• Kartta bu ay kaç gün geldiğini, gelmediğini ve geç kaldığını görürsünüz.\n• Ara ve WhatsApp düğmeleriyle işçiye tek dokunuşla ulaşırsınız.\n• Avans ver düğmesiyle verdiğiniz avans maaştan kendiliğinden düşülür.\n• Karne ve yıllık izin düğmesi; işçinin kaç gün izin hakkı kaldığını, son 12 ayın devam grafiğini ve devam puanını gösterir.\n• Toplu zam düğmesiyle herkese ya da bir bölüme yüzde veya tutar olarak zam yapabilir, asgari ücretin altında kalanları tek dokunuşla asgari ücrete çekebilirsiniz.\n• İşten ayrılan kişiyi silmek yerine pasif yapın; eski kayıtları kaybolmaz.",
                    subtitle = "${allEmployees.count { it.isActive }} aktif · toplam ${allEmployees.size}"
                ) {
                    HeaderIconButton(
                        icon = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSensitiveInfo) "TC ve IBAN bilgilerini gizle" else "TC ve IBAN bilgilerini göster",
                        onClick = { showSensitiveInfo = !showSensitiveInfo },
                        label = if (showSensitiveInfo) "Gizle" else "TC/IBAN",
                            modifier = Modifier.testTag("employee_privacy_toggle")
                    )
                    Spacer(Modifier.width(8.dp))
                    HeaderIconButton(
                        icon = Icons.Default.CloudSync,
                        contentDescription = "Buluta eşitle",
                        onClick = { viewModel.syncAllEmployeesToCloud() },
                        label = "Yedekle",
                            modifier = Modifier.testTag("sync_employees_button")
                    )
                }
            }

            item(key = "search_filter") {
                Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppSearchField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = "İsim, bölüm veya görev ara",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ChoiceChipRow(
                        options = departments,
                        selected = selectedDept ?: "Tümü",
                        onSelect = { dept -> viewModel.setDepartmentFilter(if (dept == "Tümü") null else dept) }
                    )
                }
            }

            if (allEmployees.any { it.isActive } && !isAccountantMode) {
                item(key = "bulk_raise_banner") {
                    val wage = remember { com.example.util.MinimumWage.upcoming() ?: com.example.util.MinimumWage.current() }
                    val belowMin = allEmployees.count {
                        it.isActive && it.salaryType == com.example.data.model.SalaryType.MONTHLY && wage != null && it.baseSalary < wage.net
                    }
                    Surface(
                        onClick = { showBulkRaise = true },
                        shape = RoundedCornerShape(18.dp),
                        color = if (belowMin > 0) c.statusLateFg.copy(alpha = 0.10f) else c.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("bulk_raise_banner")
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.TrendingUp, null,
                                tint = if (belowMin > 0) c.statusLateFg else c.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Toplu zam", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                Text(
                                    if (belowMin > 0 && wage != null)
                                        "$belowMin kişinin maaşı ${wage.year} asgari ücretinin (net ${TimeUtils.formatCurrency(wage.net)}) altında"
                                    else "Herkese ya da bir bölüme aynı anda zam yapın",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (belowMin > 0) c.statusLateFg else c.textSecondary
                                )
                            }
                            Text("Aç", style = MaterialTheme.typography.labelLarge, color = c.primary)
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item(key = "empty_employees") {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                        EmptyState(
                            icon = Icons.Default.People,
                            title = if (searchQuery.isNotBlank()) "Arama sonucu bulunamadı" else "Henüz personel eklenmedi",
                            description = if (searchQuery.isNotBlank()) "Farklı bir isim veya bölüm filtresi deneyin."
                            else "Yoklama ve maaş takibine başlamak için ilk personelinizi ekleyin.",
                            actionLabel = if (searchQuery.isBlank()) "İlk personelini ekle" else null,
                            onActionClick = if (searchQuery.isBlank()) { { showAddDialog = true } } else null,
                            modifier = Modifier.testTag("employees_empty_state")
                        )
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { employee ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        EmployeeItemCard(
                            employee = employee,
                            showSensitiveInfo = showSensitiveInfo,
                            onEdit = { editingEmployee = employee },
                            onDelete = { deletingEmployee = employee },
                            onCalculateSeverance = { severanceEmployee = employee },
                            monthSummary = summaryById[employee.id],
                            monthTitle = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
                            onCall = { openDialer(context, employee.phone) },
                            onWhatsApp = { openWhatsApp(context, employee.phone) },
                            onGiveAdvance = { advanceEmployee = employee },
                            onOpenReport = { reportEmployee = employee }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddOrEditEmployeeDialog(
            employee = null,
            departments = departments.filter { it != "Tümü" },
            onDismiss = { showAddDialog = false },
            onSave = { emp ->
                viewModel.saveEmployee(emp)
                showAddDialog = false
            }
        )
    }
    editingEmployee?.let { emp ->
        AddOrEditEmployeeDialog(
            employee = emp,
            departments = departments.filter { it != "Tümü" },
            onDismiss = { editingEmployee = null },
            onSave = { updatedEmp ->
                viewModel.saveEmployee(updatedEmp)
                editingEmployee = null
            }
        )
    }
    advanceEmployee?.let { emp ->
        QuickAdvanceDialog(
            employee = emp,
            monthLabel = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
            onDismiss = { advanceEmployee = null },
            onSave = { amount, note ->
                viewModel.addAdjustment(emp.id, AdjustmentType.ADVANCE, amount, note)
                advanceEmployee = null
            }
        )
    }
    severanceEmployee?.let { emp ->
        SeveranceCalculatorDialog(employee = emp, settings = companySettings, onDismiss = { severanceEmployee = null })
    }
    if (showBulkRaise) {
        com.example.ui.components.BulkRaiseDialog(
            employees = allEmployees,
            onDismiss = { showBulkRaise = false },
            onApply = { updates, summary ->
                viewModel.applyBulkRaise(updates, summary) { n ->
                    android.widget.Toast.makeText(context, "$n kişinin maaşı güncellendi", android.widget.Toast.LENGTH_LONG).show()
                }
                showBulkRaise = false
            }
        )
    }
    reportEmployee?.let { emp ->
        com.example.ui.components.EmployeeReportDialog(
            employee = emp,
            loadAttendance = { from, to -> viewModel.loadEmployeeAttendanceBetween(emp.id, from, to) },
            onDismiss = { reportEmployee = null }
        )
    }
    deletingEmployee?.let { emp ->
        AlertDialog(
            onDismissRequest = { deletingEmployee = null },
            title = { Text("Personeli sil") },
            text = { Text("${emp.fullName} sistemden silinecek. Geçmiş yoklama ve maaş kayıtları etkilenebilir. Emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEmployee(emp)
                        deletingEmployee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { deletingEmployee = null }) { Text("İptal") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmployeeItemCard(
    employee: EmployeeEntity,
    showSensitiveInfo: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCalculateSeverance: () -> Unit = {},
    monthSummary: MonthlyEmployeeSummary? = null,
    monthTitle: String = "Bu ay",
    onCall: () -> Unit = {},
    onWhatsApp: () -> Unit = {},
    onGiveAdvance: () -> Unit = {},
    onOpenReport: () -> Unit = {}
) {
    val c = LocalAppColors.current
    AppCard(
        modifier = Modifier.fillMaxWidth().testTag("employee_card_${employee.id}"),
        contentPadding = PaddingValues(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            InitialAvatar(name = employee.fullName, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        employee.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (employee.isActive) c.textPrimary else c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!employee.isActive) {
                        Spacer(Modifier.width(6.dp))
                        StatusPill(label = "Pasif", fgColor = c.textSecondary, bgColor = c.surfaceContainer)
                    }
                }
                Text(
                    "${employee.department} · ${employee.roleTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${employee.salaryType.title} · ${TimeUtils.formatCurrency(employee.baseSalary)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.primary
                )
                val tenure = remember(employee.startDate, employee.sgkEntryDate) {
                    formatTenure(employee.startDate.ifBlank { employee.sgkEntryDate })
                }
                if (tenure != null) {
                    Text(
                        tenure,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (employee.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Default.Phone, null, modifier = Modifier.size(13.dp), tint = c.textSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text(employee.phone, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (employee.nationalId.isNotBlank() || employee.iban.isNotBlank() || employee.sgkJobCode.isNotBlank()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (employee.nationalId.isNotBlank()) {
                            StatusPill(label = "TC ${PrivacyMaskUtils.maskTcKimlik(employee.nationalId, showSensitiveInfo)}", fgColor = c.textSecondary, bgColor = c.surfaceContainer)
                        }
                        if (employee.sgkJobCode.isNotBlank()) {
                            StatusPill(label = "SGK ${employee.sgkJobCode}", fgColor = c.textSecondary, bgColor = c.surfaceContainer)
                        }
                    }
                    if (employee.iban.isNotBlank()) {
                        Text(
                            "IBAN ${PrivacyMaskUtils.maskIban(employee.iban, showSensitiveInfo)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WarningAmber, null, tint = c.statusLateFg, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Özlük / banka bilgisi girilmedi", style = MaterialTheme.typography.labelSmall, color = c.statusLateFg)
                    }
                }
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_employee_${employee.id}")) {
                    Icon(Icons.Default.Edit, "${employee.fullName} düzenle", tint = c.textPrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_employee_${employee.id}")) {
                    Icon(Icons.Default.Delete, "${employee.fullName} sil", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
        }
        if (monthSummary != null && employee.isActive) {
            val advanceTotal = monthSummary.adjustments
                .filter { it.type == AdjustmentType.ADVANCE }
                .sumOf { it.amount }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = c.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().padding(end = 10.dp)
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(monthTitle, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        MonthStat("${monthSummary.daysPresent}", "gün geldi", c.statusPresentFg, Modifier.weight(1f))
                        MonthStat("${monthSummary.daysAbsent}", "gün gelmedi", c.statusAbsentFg, Modifier.weight(1f))
                        MonthStat("${monthSummary.daysLate}", "kez geç", c.statusLateFg, Modifier.weight(1f))
                    }
                    if (advanceTotal > 0) {
                        Text(
                            "Verilen avans: ${TimeUtils.formatCurrency(advanceTotal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CardQuickAction(Icons.Default.Assessment, "Karne ve yıllık izin", Modifier.fillMaxWidth().testTag("report_employee_${employee.id}"), onOpenReport)
            if (employee.phone.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardQuickAction(Icons.Default.Call, "Ara", Modifier.weight(1f).testTag("call_employee_${employee.id}"), onCall)
                    CardQuickAction(Icons.Default.Sms, "WhatsApp", Modifier.weight(1f).testTag("whatsapp_employee_${employee.id}"), onWhatsApp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (employee.isActive) {
                    CardQuickAction(Icons.Default.Payments, "Avans ver", Modifier.weight(1f).testTag("advance_employee_${employee.id}"), onGiveAdvance)
                }
                CardQuickAction(Icons.Default.AccountBalanceWallet, "Tazminat", Modifier.weight(1f).testTag("severance_calc_button_${employee.id}"), onCalculateSeverance)
            }
        }
    }
}

@Composable
private fun MonthStat(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1)
    }
}

@Composable
private fun CardQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = c.primary.copy(alpha = 0.10f),
        modifier = modifier.defaultMinSize(minHeight = 44.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, modifier = Modifier.size(16.dp), tint = c.primary)
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAdvanceDialog(
    employee: EmployeeEntity,
    monthLabel: String,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.replace(".", "").replace(",", ".").toDoubleOrNull()
    val valid = amount != null && amount > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${employee.fullName} - avans ver") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Verdiğiniz avans $monthLabel maaşından kendiliğinden düşülür.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { v -> amountText = v.filter { it.isDigit() || it == ',' || it == '.' }.take(10) },
                    label = { Text("Tutar (₺)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("quick_advance_amount")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(80) },
                    label = { Text("Not (isteğe bağlı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { amount?.let { onSave(it, note.trim()) } }, enabled = valid) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

private fun formatTenure(dateText: String): String? {
    if (dateText.isBlank()) return null
    val start = runCatching { LocalDate.parse(dateText.trim()) }.getOrNull()
        ?: runCatching { LocalDate.parse(dateText.trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy")) }.getOrNull()
        ?: return null
    val p = Period.between(start, LocalDate.now())
    if (p.isNegative) return null
    return when {
        p.years > 0 && p.months > 0 -> "${p.years} yıl ${p.months} aydır çalışıyor"
        p.years > 0 -> "${p.years} yıldır çalışıyor"
        p.months > 0 -> "${p.months} aydır çalışıyor"
        else -> "Bu ay işe başladı"
    }
}

private fun phoneDigitsForWhatsApp(phone: String): String {
    val d = phone.filter { it.isDigit() }
    return when {
        d.startsWith("90") && d.length == 12 -> d
        d.startsWith("0") && d.length == 11 -> "9$d"
        d.length == 10 -> "90$d"
        else -> d
    }
}

private fun openDialer(context: Context, phone: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}")))
    }
}

private fun openWhatsApp(context: Context, phone: String) {
    val ok = runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${phoneDigitsForWhatsApp(phone)}")))
    }.isSuccess
    if (!ok) Toast.makeText(context, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
}
