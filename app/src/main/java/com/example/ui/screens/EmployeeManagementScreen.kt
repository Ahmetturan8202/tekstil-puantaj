package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmployeeEntity
import com.example.data.model.TextileDepartments
import com.example.ui.components.AddOrEditEmployeeDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.SeveranceCalculatorDialog
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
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

    var showAddDialog by remember { mutableStateOf(false) }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var deletingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var severanceEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showSensitiveInfo by remember { mutableStateOf(false) }

    val departments = remember(allEmployees) {
        val dynamicDepts = allEmployees.map { it.department }.filter { it.isNotBlank() }.distinct()
        val baseDepts = TextileDepartments.ALL
        val combined = (baseDepts + dynamicDepts).distinct()
        listOf("Tümü") + combined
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryNavy,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_employee_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Yeni Personel Ekle")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("employee_management_screen"),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Header
            item(key = "header") {
                Surface(
                    color = PrimaryNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.People, contentDescription = null, tint = PrimaryContainerSleek, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Personel Yönetimi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${allEmployees.count { it.isActive }} Aktif / Toplam ${allEmployees.size} Personel",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSensitiveInfo = !showSensitiveInfo },
                                modifier = Modifier.testTag("employee_privacy_toggle")
                            ) {
                                Icon(
                                    imageVector = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showSensitiveInfo) "TC ve IBAN bilgilerini gizle" else "TC ve IBAN bilgilerini göster",
                                    tint = Color.White
                                )
                            }

                            Button(
                                onClick = { viewModel.syncAllEmployeesToCloud() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LocalAppColors.current.surface.copy(alpha = 0.18f),
                                    contentColor = Color.White
                                ),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("sync_employees_button")
                            ) {
                                Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Buluta Eşitle", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Search & Department Filter
            item(key = "search_filter") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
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
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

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
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryNavy,
                                        selectedLabelColor = Color.White,
                                        containerColor = SurfaceVariantSleek,
                                        labelColor = TextPrimarySleek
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

            // Employee List or Empty State
            if (filteredList.isEmpty()) {
                item(key = "empty_employees") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {
                        EmptyState(
                            icon = Icons.Default.People,
                            title = if (searchQuery.isNotBlank()) "Arama sonucu bulunamadı" else "Henüz personel eklenmedi",
                            description = if (searchQuery.isNotBlank()) {
                                "Farklı bir isim veya bölüm filtresi deneyin."
                            } else {
                                "Yoklama ve maaş takibine başlamak için ilk personelinizi ekleyin."
                            },
                            actionLabel = if (searchQuery.isBlank()) "İlk personelini ekle" else null,
                            onActionClick = if (searchQuery.isBlank()) {
                                { showAddDialog = true }
                            } else null,
                            modifier = Modifier.testTag("employees_empty_state")
                        )
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { employee ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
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
        SeveranceCalculatorDialog(
            employee = emp,
            settings = companySettings,
            onDismiss = { severanceEmployee = null }
        )
    }

    deletingEmployee?.let { emp ->
        AlertDialog(
            onDismissRequest = { deletingEmployee = null },
            title = { Text("Personeli Sil") },
            text = { Text("${emp.fullName} isimli personeli sistemden silmek istediğinize emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEmployee(emp)
                        deletingEmployee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEmployee = null }) { Text("İptal") }
            }
        )
    }
}

@Composable
fun EmployeeItemCard(
    employee: EmployeeEntity,
    showSensitiveInfo: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCalculateSeverance: () -> Unit = {}
) {
    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("employee_card_${employee.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (employee.isActive) PrimaryNavy.copy(alpha = 0.1f) else Color.LightGray.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = employee.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (employee.isActive) PrimaryNavy else Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                employee.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!employee.isActive) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LocalAppColors.current.surfaceContainer
                                ) {
                                    Text("Pasif", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                        }
                        Text(
                            "${employee.department} • ${employee.roleTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (employee.phone.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(employee.phone, style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
                            }
                        }
                        Text(
                            "${employee.salaryType.title}: ${TimeUtils.formatCurrency(employee.baseSalary)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryNavy
                        )

                        // Özlük & Banka Dosyası Bilgileri (KVKK Maskeli)
                        if (employee.nationalId.isNotBlank() || employee.iban.isNotBlank() || employee.sgkJobCode.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (employee.nationalId.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = LocalAppColors.current.statusLeaveBg
                                    ) {
                                        Text(
                                            "TC: ${PrivacyMaskUtils.maskTcKimlik(employee.nationalId, showSensitiveInfo)}",
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = LocalAppColors.current.statusLeaveFg,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                if (employee.sgkJobCode.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = LocalAppColors.current.statusPresentBg
                                    ) {
                                        Text(
                                            "SGK: ${employee.sgkJobCode}",
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = LocalAppColors.current.statusPresentFg,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            if (employee.iban.isNotBlank()) {
                                Text(
                                    "IBAN: ${PrivacyMaskUtils.maskIban(employee.iban, showSensitiveInfo)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                "⚠️ Özlük/Banka bilgisi girilmedi",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = LocalAppColors.current.accentAmber
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_employee_${employee.id}")) {
                        Icon(Icons.Default.Edit, contentDescription = "${employee.fullName} düzenle", tint = PrimaryNavy, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_employee_${employee.id}")) {
                        Icon(Icons.Default.Delete, contentDescription = "${employee.fullName} sil", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onCalculateSeverance,
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("severance_calc_button_${employee.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = PrimaryNavy
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Tazminat Hesapla",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

