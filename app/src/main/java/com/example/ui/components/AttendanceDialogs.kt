package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdjustmentType
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.EmployeeEntity
import com.example.data.model.SalaryType
import com.example.data.model.TextileDepartments
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyBg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.TimeUtils

@Composable
fun LateArrivalDialog(
    employee: EmployeeEntity,
    settings: CompanySettingsEntity,
    currentAttendance: AttendanceEntity?,
    onDismiss: () -> Unit,
    onConfirm: (arrivalTime: String, note: String?, overtimeMinutes: Int) -> Unit
) {
    var arrivalTime by remember {
        mutableStateOf(currentAttendance?.arrivalTime ?: "09:00")
    }
    var note by remember { mutableStateOf(currentAttendance?.note ?: "") }
    var overtimeText by remember {
        val existingOvertime = currentAttendance?.overtimeMinutes ?: 0
        mutableStateOf(
            if (existingOvertime > 0) (existingOvertime / 60.0).toString() else ""
        )
    }

    val calculatedLateMins = remember(arrivalTime, settings.shiftStartTime) {
        TimeUtils.calculateLateMinutes(settings.shiftStartTime, arrivalTime, settings.gracePeriodMinutes)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("late_arrival_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(StatusLateBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = StatusLateFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Geç Kalma İşaretle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    Text(employee.fullName, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = PrimaryContainerSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Mesai Başlangıcı: ${settings.shiftStartTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnPrimaryContainerSleek,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = arrivalTime,
                    onValueChange = { arrivalTime = it },
                    label = { Text("Geliş Saati (SS:DD)") },
                    placeholder = { Text("09:15") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arrival_time_input"),
                    leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek) }
                )

                // Quick preset time chips
                Text("Hızlı Saat Seçimi:", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("08:45", "09:00", "09:30", "10:00").forEach { preset ->
                        val isSel = arrivalTime == preset
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (isSel) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (isSel) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { arrivalTime = preset }
                        ) {
                            Text(
                                text = preset,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else TextPrimarySleek
                            )
                        }
                    }
                }

                // Calculated late info card
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (calculatedLateMins > 0) StatusLateBg else SurfaceVariantSleek),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, if (calculatedLateMins > 0) StatusLateFg.copy(alpha = 0.3f) else OutlineSleek.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (calculatedLateMins > 0) StatusLateFg else TextSecondarySleek,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (calculatedLateMins > 0)
                                "Hesaplanan Gecikme: ${TimeUtils.formatMinutesToHours(calculatedLateMins)}"
                            else
                                "Gecikme süresi bulunamadı (Zamanında gelmiş)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (calculatedLateMins > 0) StatusLateFg else TextSecondarySleek
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Gecikme Nedeni / Açıklama") },
                    placeholder = { Text("Örn: Servis arızalandı, Trafik, Hastane") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("late_note_input")
                )

                // Quick reason chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Servis Gecikmesi", "Trafik", "Hastane", "İzinli").forEach { reason ->
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = SurfaceVariantSleek,
                            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clickable { note = reason }
                        ) {
                            Text(
                                text = reason,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimarySleek
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val otMins = ((overtimeText.toDoubleOrNull() ?: 0.0) * 60).toInt()
                    onConfirm(arrivalTime, note.ifBlank { null }, otMins)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("confirm_late_btn")
            ) {
                Text("Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = TextSecondarySleek)
            }
        }
    )
}

@Composable
fun EarlyLeaveDialog(
    employee: EmployeeEntity,
    settings: CompanySettingsEntity,
    currentAttendance: AttendanceEntity?,
    onDismiss: () -> Unit,
    onConfirm: (departureTime: String, note: String?) -> Unit
) {
    var departureTime by remember {
        mutableStateOf(currentAttendance?.departureTime ?: "16:30")
    }
    var note by remember { mutableStateOf(currentAttendance?.note ?: "") }

    val calculatedEarlyMins = remember(departureTime, settings.shiftEndTime) {
        TimeUtils.calculateEarlyMinutes(settings.shiftEndTime, departureTime)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("early_leave_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(StatusEarlyBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = StatusEarlyFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Erken Çıkış İşaretle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    Text(employee.fullName, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = PrimaryContainerSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Normal Mesai Bitişi: ${settings.shiftEndTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnPrimaryContainerSleek,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = departureTime,
                    onValueChange = { departureTime = it },
                    label = { Text("Çıkış Saati (SS:DD)") },
                    placeholder = { Text("16:00") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("departure_time_input"),
                    leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek) }
                )

                // Quick preset time chips
                Text("Hızlı Saat Seçimi:", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("14:00", "15:00", "16:00", "17:00").forEach { preset ->
                        val isSel = departureTime == preset
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (isSel) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (isSel) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { departureTime = preset }
                        ) {
                            Text(
                                text = preset,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else TextPrimarySleek
                            )
                        }
                    }
                }

                // Calculated early info card
                Card(
                    colors = CardDefaults.cardColors(containerColor = StatusEarlyBg),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, StatusEarlyFg.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusEarlyFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Erken Çıkış Süresi: ${TimeUtils.formatMinutesToHours(calculatedEarlyMins)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusEarlyFg
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Erken Çıkış Nedeni / Açıklama") },
                    placeholder = { Text("Örn: Özel izin, Hastane") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("early_note_input")
                )

                // Quick reason chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Doktor / Muayene", "Ustabaşı İzni", "Aile Durumu", "Resmi İş").forEach { reason ->
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = SurfaceVariantSleek,
                            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clickable { note = reason }
                        ) {
                            Text(
                                text = reason,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimarySleek
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(departureTime, note.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("confirm_early_btn")
            ) {
                Text("Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = TextSecondarySleek)
            }
        }
    )
}

@Composable
fun LeaveOrSickDialog(
    employee: EmployeeEntity,
    onDismiss: () -> Unit,
    onConfirm: (status: AttendanceStatus, note: String?) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(AttendanceStatus.LEAVE_PAID) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("leave_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("İzin / Rapor Kaydı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(employee.fullName, style = MaterialTheme.typography.titleSmall, color = PrimarySleek, fontWeight = FontWeight.Bold)

                listOf(
                    AttendanceStatus.LEAVE_PAID to "Yıllık İzinli (Ücretli İzin)",
                    AttendanceStatus.SICK_REPORT to "Raporlu (Hastalık / SGK İstirahat)",
                    AttendanceStatus.LEAVE_UNPAID to "Ücretsiz İzinli (Maaştan/Yevmiyeden Kesilir)"
                ).forEach { (status, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = status }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimarySleek)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimarySleek)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("İzin Nedeni / Rapor No") },
                    placeholder = { Text("Örn: Yıllık izin, 2 günlük heyet raporu") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedStatus, note.ifBlank { null }) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = TextSecondarySleek) }
        }
    )
}

@Composable
fun OvertimeDialog(
    employee: EmployeeEntity,
    currentAttendance: AttendanceEntity?,
    onDismiss: () -> Unit,
    onConfirm: (overtimeHours: Double, note: String?) -> Unit
) {
    var hoursText by remember {
        val existingOvertime = currentAttendance?.overtimeMinutes ?: 0
        mutableStateOf(
            if (existingOvertime > 0) (existingOvertime / 60.0).toString() else "2.0"
        )
    }
    var note by remember { mutableStateOf(currentAttendance?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("Fazla Mesai Ekle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(employee.fullName, style = MaterialTheme.typography.titleSmall, color = PrimarySleek, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text("Fazla Mesai (Saat)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("1", "1.5", "2", "2.5", "3", "4").forEach { h ->
                        val isSel = hoursText == h
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (isSel) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (isSel) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { hoursText = h }
                        ) {
                            Text(
                                text = "+$h s",
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else TextPrimarySleek
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Mesai Açıklaması (İsteğe Bağlı)") },
                    placeholder = { Text("Örn: İhracat siparişi yetiştirme") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hours = hoursText.toDoubleOrNull() ?: 0.0
                    onConfirm(hours, note.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = TextSecondarySleek) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditEmployeeDialog(
    employee: EmployeeEntity? = null,
    departments: List<String>,
    onDismiss: () -> Unit,
    onSave: (EmployeeEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(employee?.fullName ?: "") }
    var department by remember { mutableStateOf(employee?.department ?: if (departments.isNotEmpty()) departments.first() else "Dikiş Hattı") }
    var roleTitle by remember { mutableStateOf(employee?.roleTitle ?: "") }
    var phone by remember { mutableStateOf(employee?.phone ?: "") }
    var nationalId by remember { mutableStateOf(employee?.nationalId ?: "") }
    var sgkEntryDate by remember { mutableStateOf(employee?.sgkEntryDate ?: "") }
    var sgkJobCode by remember { mutableStateOf(employee?.sgkJobCode ?: "") }
    var iban by remember { mutableStateOf(employee?.iban ?: "") }
    var startDate by remember { mutableStateOf(employee?.startDate ?: com.example.util.TimeUtils.getTodayDateString()) }
    val defaultSalary = remember {
        val w = com.example.util.MinimumWage.upcoming() ?: com.example.util.MinimumWage.current()
        w?.net ?: 28000.0
    }
    fun salaryToText(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else String.format(java.util.Locale.US, "%.2f", v).replace('.', ',')
    var baseSalaryText by remember { mutableStateOf(salaryToText(employee?.baseSalary ?: defaultSalary)) }
    val startDateValid = startDate.isBlank() || runCatching { java.time.LocalDate.parse(startDate.trim()) }.isSuccess
    var salaryType by remember { mutableStateOf(employee?.salaryType ?: SalaryType.MONTHLY) }
    var isDeptDropdownExpanded by remember { mutableStateOf(false) }

    val availableDepts = remember(departments) {
        val base = TextileDepartments.ALL
        (base + departments.filter { it != "Tümü" }).distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("employee_form_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                if (employee == null) "Yeni Personel Ekle" else "Personeli Düzenle",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimarySleek
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Ad Soyad *") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("employee_name_input")
                )

                // Department Selection
                ExposedDropdownMenuBox(
                    expanded = isDeptDropdownExpanded,
                    onExpandedChange = { isDeptDropdownExpanded = !isDeptDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Departman / Bölüm *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDeptDropdownExpanded) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isDeptDropdownExpanded,
                        onDismissRequest = { isDeptDropdownExpanded = false }
                    ) {
                        availableDepts.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    department = dept
                                    isDeptDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = roleTitle,
                    onValueChange = { roleTitle = it },
                    label = { Text("Görevi / Ünvanı *") },
                    placeholder = { Text("Örn: Düz Makineci, Overlokçu, Paskaracı") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefon Numarası") },
                    placeholder = { Text("05XX XXX XX XX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("İşe başlama tarihi") },
                    placeholder = { Text("YYYY-AA-GG") },
                    isError = !startDateValid,
                    supportingText = {
                        Text(
                            if (!startDateValid) "Tarihi 2026-12-26 gibi yazın"
                            else "Yıllık izin, deneme süresi (2 ay) ve kıdem bu tarihten hesaplanır"
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth().testTag("employee_start_date_input")
                )

                // Özlük & Banka Dosyası (Muhasebe ve SGK İçin)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = OutlineSleek.copy(alpha = 0.3f))
                Text(
                    text = "📋 Resmi Özlük & Banka Dosyası",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimarySleek
                )

                OutlinedTextField(
                    value = nationalId,
                    onValueChange = { if (it.length <= 11) nationalId = it },
                    label = { Text("TC Kimlik No (11 Hane)") },
                    placeholder = { Text("12345678901") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = sgkEntryDate,
                        onValueChange = { sgkEntryDate = it },
                        label = { Text("SGK Giriş Tarihi") },
                        placeholder = { Text("YYYY-AA-GG") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sgkJobCode,
                        onValueChange = { sgkJobCode = it },
                        label = { Text("SGK Meslek Kodu") },
                        placeholder = { Text("Örn: 7531.02") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = iban,
                    onValueChange = { iban = it.uppercase() },
                    label = { Text("Banka IBAN") },
                    placeholder = { Text("TR00 0000 0000 0000 0000 0000 00") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = OutlineSleek.copy(alpha = 0.3f))

                // Salary Type
                Text("Ücret Türü:", style = MaterialTheme.typography.labelMedium, color = TextSecondarySleek)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SalaryType.values().forEach { type ->
                        val selected = salaryType == type
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (selected) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (selected) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { salaryType = type }
                        ) {
                            Text(
                                text = type.title.replace(" Ücret", "").replace(" Sabit", ""),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else TextPrimarySleek
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = baseSalaryText,
                    onValueChange = { baseSalaryText = it },
                    label = {
                        Text(
                            when (salaryType) {
                                SalaryType.MONTHLY -> "Aylık Net Maaş (TL) *"
                                SalaryType.DAILY -> "Günlük Yevmiye (TL) *"
                                SalaryType.HOURLY -> "Saatlik Ücret (TL) *"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = PrimarySleek) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && startDateValid) {
                        val parsedSalary = baseSalaryText.trim().replace(" ", "").let { t ->
                            // "36.521,10" -> 36521.10 ; "36521,10" -> 36521.10 ; "36521.10" -> 36521.10
                            // "36.521" (binlik nokta) -> 36521
                            val normalized = when {
                                t.contains(',') -> t.replace(".", "").replace(',', '.')
                                Regex("^\\d{1,3}(\\.\\d{3})+$").matches(t) -> t.replace(".", "")
                                else -> t
                            }
                            normalized.toDoubleOrNull()
                        }
                        val salary = parsedSalary ?: employee?.baseSalary ?: defaultSalary
                        val entity = (employee ?: EmployeeEntity(
                            fullName = fullName.trim(),
                            department = department,
                            roleTitle = roleTitle.ifBlank { "Tekstil Personeli" },
                            phone = phone.trim(),
                            nationalId = nationalId.trim(),
                            sgkEntryDate = sgkEntryDate.trim(),
                            sgkJobCode = sgkJobCode.trim(),
                            iban = iban.trim(),
                            baseSalary = salary,
                            salaryType = salaryType,
                            startDate = startDate.trim()
                        )).copy(
                            startDate = startDate.trim(),
                            fullName = fullName.trim(),
                            department = department,
                            roleTitle = roleTitle.ifBlank { "Tekstil Personeli" },
                            phone = phone.trim(),
                            nationalId = nationalId.trim(),
                            sgkEntryDate = sgkEntryDate.trim(),
                            sgkJobCode = sgkJobCode.trim(),
                            iban = iban.trim(),
                            baseSalary = salary,
                            salaryType = salaryType
                        )
                        onSave(entity)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_employee_btn")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = TextSecondarySleek) }
        }
    )
}

@Composable
fun AddAdjustmentDialog(
    employee: EmployeeEntity,
    yearMonth: String,
    onDismiss: () -> Unit,
    onSave: (type: AdjustmentType, amount: Double, note: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(AdjustmentType.ADVANCE) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("Avans / Prim / Kesinti Ekle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${employee.fullName} (${TimeUtils.formatYearMonthToDisplay(yearMonth)})", color = PrimarySleek, fontWeight = FontWeight.SemiBold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        AdjustmentType.ADVANCE to "Avans (-)",
                        AdjustmentType.BONUS to "Prim (+)",
                        AdjustmentType.PENALTY to "Ceza (-)"
                    ).forEach { (type, label) ->
                        val selected = selectedType == type
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (selected) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (selected) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedType = type }
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else TextPrimarySleek
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Tutar (TL) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = PrimarySleek) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Açıklama / Sebep") },
                    placeholder = { Text("Örn: Ay ortası avansı, Performans primi") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        onSave(selectedType, amount, note)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = TextSecondarySleek) }
        }
    )
}

