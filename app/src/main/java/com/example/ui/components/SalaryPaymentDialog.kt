package com.example.ui.components

import com.example.ui.theme.LocalAppColors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.MonthlyEmployeeSummary
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.NumberFormatUtils
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TimeUtils

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryPaymentDialog(
    summary: MonthlyEmployeeSummary,
    yearMonth: String,
    onDismiss: () -> Unit,
    onConfirmPay: (amount: Double, paymentDate: String, paymentMethod: String, note: String?) -> Unit
) {
    val emp = summary.employee
    val calc = summary.salaryCalculation

    var amountText by remember {
        mutableStateOf(NumberFormatUtils.formatInteger(calc.netPayableSalary.toLong()))
    }
    var paymentDate by remember { mutableStateOf(TimeUtils.getTodayDateString()) }
    var selectedMethod by remember { mutableStateOf("Banka / Havale") }
    var isMethodDropdownExpanded by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    val paymentMethods = listOf("Banka / Havale", "Nakit", "Elden Ödeme", "Şirket Kartı")
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 480.dp)
                .padding(vertical = 16.dp)
                .testTag("salary_payment_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = StatusPresentBg,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusPresentFg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Maaş Ödemesi Kaydet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                TimeUtils.formatYearMonthToDisplay(yearMonth),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySleek
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextSecondarySleek)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Employee Info Summary Banner
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    emp.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${emp.department} • ${emp.roleTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondarySleek,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Hesaplanan Net", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                                Text(
                                    NumberFormatUtils.formatCurrency(calc.netPayableSalary),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StatusPresentFg
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = PrimarySleek.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(8.dp))

                        // Mini Calculation Breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Taban: ${NumberFormatUtils.formatCurrency(calc.baseSalary)}",
                                fontSize = 11.sp,
                                color = TextSecondarySleek
                            )
                            if (calc.overtimeEarnings > 0) {
                                Text(
                                    "+Mesai: ${NumberFormatUtils.formatCurrency(calc.overtimeEarnings)}",
                                    fontSize = 11.sp,
                                    color = LocalAppColors.current.tertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (calc.advancesDeduction > 0) {
                                Text(
                                    "-Avans: ${NumberFormatUtils.formatCurrency(calc.advancesDeduction)}",
                                    fontSize = 11.sp,
                                    color = LocalAppColors.current.accentAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Amount Field with Auto-Dot Visual Transformation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Ödenen Tutar (₺)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimarySleek
                    )
                    Surface(
                        onClick = {
                            amountText = NumberFormatUtils.formatInteger(calc.netPayableSalary.toLong())
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryContainerSleek,
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.3f))
                    ) {
                        Text(
                            "Net Maaşı Doldur",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        amountText = digits
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_payment_amount_input"),
                    visualTransformation = ThousandsSeparatorVisualTransformation(isDecimal = false),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Tutar giriniz") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Date Field
                Text(
                    "Ödeme Tarihi (YYYY-AA-GG)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = paymentDate,
                    onValueChange = { paymentDate = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_payment_date_input"),
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Method Dropdown
                Text(
                    "Ödeme Şekli",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = isMethodDropdownExpanded,
                    onExpandedChange = { isMethodDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMethod,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMethodDropdownExpanded) },
                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, tint = PrimarySleek) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.small
                    )
                    ExposedDropdownMenu(
                        expanded = isMethodDropdownExpanded,
                        onDismissRequest = { isMethodDropdownExpanded = false }
                    ) {
                        paymentMethods.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method) },
                                onClick = {
                                    selectedMethod = method
                                    isMethodDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Note Field
                Text(
                    "Açıklama / Dekont Notu (İsteğe Bağlı)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("Örn: Ziraat Bankası maaş transferi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Info banner explaining automatic expense creation
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = SurfaceVariantSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "💡 Maaş ödendi olarak kaydedildiğinde tutar otomatik olarak 'Giderler' bölümüne 'Personel Maaşı' olarak yansır.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = TextSecondarySleek
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Actions: Clean side-by-side with appropriate padding
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "İptal",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = {
                            val parsedAmount = NumberFormatUtils.parseFormattedDouble(amountText)
                            if (parsedAmount > 0.0) {
                                onConfirmPay(parsedAmount, paymentDate, selectedMethod, note.ifBlank { null })
                            }
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("salary_payment_confirm_button"),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Ödemeyi Kaydet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkSalaryPaymentDialog(
    summaries: List<MonthlyEmployeeSummary>,
    yearMonth: String,
    onDismiss: () -> Unit,
    onConfirmBulkPay: (paymentDate: String, paymentMethod: String) -> Unit
) {
    val unpaidSummaries = summaries.filter { !it.isSalaryPaid && it.salaryCalculation.netPayableSalary > 0 }
    val totalUnpaidAmount = unpaidSummaries.sumOf { it.salaryCalculation.netPayableSalary }

    var paymentDate by remember { mutableStateOf(TimeUtils.getTodayDateString()) }
    var selectedMethod by remember { mutableStateOf("Banka / Havale") }
    var isMethodDropdownExpanded by remember { mutableStateOf(false) }

    val paymentMethods = listOf("Banka / Havale", "Nakit", "Elden Ödeme", "Şirket Kartı")
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 480.dp)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tüm Maaşları Öde",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek,
                        maxLines = 1,
                        softWrap = false
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextSecondarySleek)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "${unpaidSummaries.size} Personelin Maaşı Ödenecek",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Toplam Tutar: ${NumberFormatUtils.formatCurrency(totalUnpaidAmount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "Ödeme Tarihi (YYYY-AA-GG)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = paymentDate,
                    onValueChange = { paymentDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Ödeme Şekli",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = isMethodDropdownExpanded,
                    onExpandedChange = { isMethodDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMethod,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMethodDropdownExpanded) },
                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, tint = PrimarySleek) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.small
                    )
                    ExposedDropdownMenu(
                        expanded = isMethodDropdownExpanded,
                        onDismissRequest = { isMethodDropdownExpanded = false }
                    ) {
                        paymentMethods.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method) },
                                onClick = {
                                    selectedMethod = method
                                    isMethodDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "İptal",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = { onConfirmBulkPay(paymentDate, selectedMethod) },
                        modifier = Modifier
                            .weight(1.5f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Tümünü Öde",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
