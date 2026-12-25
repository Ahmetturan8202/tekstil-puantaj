package com.example.ui.components

import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.theme.LocalAppColors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PriceCheck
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
import com.example.data.model.JobBatchWithProgress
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiveBatchPaymentDialog(
    batchWithProgress: JobBatchWithProgress,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, paymentDate: String, paymentMethod: String, note: String?) -> Unit
) {
    val batch = batchWithProgress.batch
    val totalBatchValue = batch.targetQuantity * batch.unitPrice
    val totalCollectedSoFar = batchWithProgress.totalCollected
    val remainingBalance = batchWithProgress.remainingToCollect

    var isFullPaymentSelected by remember { mutableStateOf(true) }
    var customAmountText by remember {
        mutableStateOf(NumberFormatUtils.formatInteger(remainingBalance.toLong()))
    }
    var paymentDate by remember { mutableStateOf(TimeUtils.getTodayDateString()) }
    var selectedMethod by remember { mutableStateOf("Banka / Havale") }
    var isMethodDropdownExpanded by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    val paymentMethods = listOf("Banka / Havale", "Nakit", "Çek", "Kredi Kartı", "Elden")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("receive_batch_payment_dialog")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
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
                                    Icons.Default.PriceCheck,
                                    contentDescription = null,
                                    tint = StatusPresentFg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Partiden Ödeme Al",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                "${batch.batchCode} • ${batch.clientName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySleek
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextSecondarySleek)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Batch Financial Status Card
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Parti Tutarı (${batch.targetQuantity} ad x ${NumberFormatUtils.formatCurrency(batch.unitPrice)}):", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                            Text(NumberFormatUtils.formatCurrency(totalBatchValue), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Daha Önce Tahsil Edilen:", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                            Text(NumberFormatUtils.formatCurrency(totalCollectedSoFar), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusPresentFg)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kalan Bakiye:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                            Text(
                                NumberFormatUtils.formatCurrency(remainingBalance),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (remainingBalance > 0.0) LocalAppColors.current.accentAmber else StatusPresentFg
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Amount Mode: Full vs Partial
                Text(
                    "Tahsilat Tutarı Seçimi",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isFullPaymentSelected,
                        onClick = {
                            isFullPaymentSelected = true
                            customAmountText = NumberFormatUtils.formatInteger(remainingBalance.toLong())
                        },
                        label = {
                            Text("Kalanın tamamı", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusPresentFg,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = !isFullPaymentSelected,
                        onClick = {
                            isFullPaymentSelected = false
                        },
                        label = {
                            Text("Farklı tutar", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimarySleek,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Amount Field with Auto-Dot Visual Transformation
                OutlinedTextField(
                    value = customAmountText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        customAmountText = digits
                        isFullPaymentSelected = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_payment_amount_input"),
                    visualTransformation = ThousandsSeparatorVisualTransformation(isDecimal = false),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Tutar giriniz") },
                    label = { Text("Tahsil Edilecek Tutar (₺)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Payment Date
                OutlinedTextField(
                    value = paymentDate,
                    onValueChange = { paymentDate = it },
                    label = { Text("Tahsilat Tarihi") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Payment Method
                ExposedDropdownMenuBox(
                    expanded = isMethodDropdownExpanded,
                    onExpandedChange = { isMethodDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMethod,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tahsilat Yöntemi") },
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

                Spacer(modifier = Modifier.height(10.dp))

                // Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Açıklama (İsteğe Bağlı)") },
                    placeholder = { Text("Örn: 1. Hakediş havalesi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Auto-income notice
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = SurfaceVariantSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "💡 Bu tahsilat otomatik olarak 'Gelirler' bölümüne 'Fason Parti Tahsilatı' olarak kaydedilecektir.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = TextSecondarySleek,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("İptal")
                    }

                    Button(
                        onClick = {
                            val parsedAmount = NumberFormatUtils.parseFormattedDouble(customAmountText)
                            if (parsedAmount > 0.0) {
                                onConfirmPayment(parsedAmount, paymentDate, selectedMethod, note.ifBlank { null })
                            }
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .testTag("batch_payment_confirm_button"),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg)
                    ) {
                        Icon(Icons.Default.PriceCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tahsilatı kaydet", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
