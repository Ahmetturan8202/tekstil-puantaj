package com.example.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.IncomeCategories
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.NumberFormatUtils
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeDialog(
    initialIncome: IncomeEntity? = null,
    batches: List<JobBatchEntity> = emptyList(),
    selectedYearMonth: String,
    onDismiss: () -> Unit,
    onSaveIncome: (
        title: String,
        amount: Double,
        category: String,
        incomeDate: String,
        paymentMethod: String,
        batchId: Long?,
        note: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialIncome?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (initialIncome != null) NumberFormatUtils.formatInteger(initialIncome.amount.toLong()) else ""
        )
    }
    var selectedCategory by remember {
        mutableStateOf(initialIncome?.category ?: IncomeCategories.ALL.first())
    }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    var incomeDate by remember {
        mutableStateOf(initialIncome?.date ?: TimeUtils.getTodayDateString())
    }
    var selectedMethod by remember {
        mutableStateOf(initialIncome?.paymentMethod ?: "Banka / Havale")
    }
    var isMethodDropdownExpanded by remember { mutableStateOf(false) }

    var selectedBatchId by remember { mutableStateOf<Long?>(initialIncome?.batchId) }
    var isBatchDropdownExpanded by remember { mutableStateOf(false) }

    var note by remember { mutableStateOf(initialIncome?.note ?: "") }

    val paymentMethods = listOf("Banka / Havale", "Nakit", "Çek", "Kredi Kartı", "Elden", "Diğer")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_income_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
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
                                    if (initialIncome == null) Icons.Default.TrendingUp else Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = StatusPresentFg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                if (initialIncome == null) "Yeni Gelir Ekle" else "Geliri Düzenle",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                "Tahsilat veya Fabrika Ek Geliri",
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

                // Title / Source
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Gelir Açıklaması / Kaynağı *") },
                    placeholder = { Text("Örn: Kumaş Firesi Satışı, LCW Parti Tahsilatı") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("income_title_input"),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Amount Field with Auto-Dot Visual Transformation
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() }
                    },
                    label = { Text("Gelir Tutarı (₺) *") },
                    placeholder = { Text("Örn: 25.000") },
                    visualTransformation = ThousandsSeparatorVisualTransformation(isDecimal = false),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("income_amount_input"),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = isCategoryDropdownExpanded,
                    onExpandedChange = { isCategoryDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gelir Kategorisi") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryDropdownExpanded) },
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = PrimarySleek) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.small
                    )
                    ExposedDropdownMenu(
                        expanded = isCategoryDropdownExpanded,
                        onDismissRequest = { isCategoryDropdownExpanded = false }
                    ) {
                        IncomeCategories.ALL.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    selectedCategory = cat
                                    isCategoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Date Field
                OutlinedTextField(
                    value = incomeDate,
                    onValueChange = { incomeDate = it },
                    label = { Text("Gelir Tarihi (YYYY-AA-GG)") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek) },
                    modifier = Modifier.fillMaxWidth(),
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
                        label = { Text("Ödeme Şekli / Kanalı") },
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

                // Optional Batch Link
                if (batches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val currentBatch = batches.find { it.id == selectedBatchId }
                    ExposedDropdownMenuBox(
                        expanded = isBatchDropdownExpanded,
                        onExpandedChange = { isBatchDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = currentBatch?.let { "${it.batchCode} - ${it.clientName}" } ?: "İlişkili Fason Parti Yok (Bağımsız Gelir)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("İlişkili Fason Parti (İsteğe Bağlı)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isBatchDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = MaterialTheme.shapes.small
                        )
                        ExposedDropdownMenu(
                            expanded = isBatchDropdownExpanded,
                            onDismissRequest = { isBatchDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Yok (Bağımsız Gelir)") },
                                onClick = {
                                    selectedBatchId = null
                                    isBatchDropdownExpanded = false
                                }
                            )
                            batches.forEach { batch ->
                                DropdownMenuItem(
                                    text = { Text("${batch.batchCode} - ${batch.clientName} (${batch.itemName})") },
                                    onClick = {
                                        selectedBatchId = batch.id
                                        isBatchDropdownExpanded = false
                                        if (title.isBlank()) {
                                            title = "${batch.batchCode} Tahsilatı"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ek Not") },
                    placeholder = { Text("Dekont no, açıklama vb.") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Buttons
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
                            val parsedAmount = NumberFormatUtils.parseFormattedDouble(amountText)
                            if (title.isNotBlank() && parsedAmount > 0.0) {
                                onSaveIncome(
                                    title.trim(),
                                    parsedAmount,
                                    selectedCategory,
                                    incomeDate,
                                    selectedMethod,
                                    selectedBatchId,
                                    note.ifBlank { null }
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .testTag("save_income_button"),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (initialIncome == null) "Geliri kaydet" else "Güncelle", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
