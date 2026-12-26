package com.example.ui.screens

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
    val c = LocalAppColors.current

    var showAddDialog by remember { mutableStateOf(false) }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var deletingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var severanceEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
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
            help = "Atölyenizde çalışan herkesin listesi.\n\n• Yeni işçi eklemek için ekle düğmesine basın; adını, maaşını ve telefonunu yazın.\n• Bir kişiye dokunarak bilgilerini düzenleyebilirsiniz.\n• İşten ayrılan kişiyi silmek yerine pasif yapın; eski kayıtları kaybolmaz.",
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
                            onCalculateSeverance = { severanceEmployee = employee }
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
    severanceEmployee?.let { emp ->
        SeveranceCalculatorDialog(employee = emp, settings = companySettings, onDismiss = { severanceEmployee = null })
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
    onCalculateSeverance: () -> Unit = {}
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
        Spacer(Modifier.height(8.dp))
        Surface(
            onClick = onCalculateSeverance,
            shape = RoundedCornerShape(18.dp),
            color = c.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth().padding(end = 10.dp).defaultMinSize(minHeight = 44.dp).testTag("severance_calc_button_${employee.id}")
        ) {
            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountBalanceWallet, null, modifier = Modifier.size(16.dp), tint = c.primary)
                Spacer(Modifier.width(6.dp))
                Text("Kıdem / ihbar tazminatı hesapla", style = MaterialTheme.typography.labelLarge, color = c.primary, maxLines = 1)
            }
        }
    }
}
