package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.EmployeeEntity
import com.example.data.model.SalaryType
import com.example.ui.theme.LocalAppColors
import com.example.util.MinimumWage
import com.example.util.TimeUtils
import java.util.Locale
import kotlin.math.ceil

private enum class RaiseMode { PERCENT, AMOUNT }

private data class RaiseRow(val employee: EmployeeEntity, val newSalary: Double, val toppedUp: Boolean)

/**
 * Toplu zam aracı: yüzde veya sabit tutarla zam, bölüm seçimi, yuvarlama,
 * asgari ücrete tamamlama ve uygulamadan önce kişi kişi önizleme.
 */
@Composable
fun BulkRaiseDialog(
    employees: List<EmployeeEntity>,
    onDismiss: () -> Unit,
    onApply: (updates: List<Pair<EmployeeEntity, Double>>, summary: String) -> Unit
) {
    val c = LocalAppColors.current
    val active = remember(employees) { employees.filter { it.isActive } }
    val departments = remember(active) { listOf("Tümü") + active.map { it.department }.filter { it.isNotBlank() }.distinct() }
    val minWage = remember { MinimumWage.upcoming() ?: MinimumWage.current() }
    val minRaisePct = remember(minWage) { minWage?.let { MinimumWage.raisePercent(it.year) } }

    var mode by remember { mutableStateOf(RaiseMode.PERCENT) }
    var valueText by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("Tümü") }
    var rounding by remember { mutableStateOf(0) }
    var topUp by remember { mutableStateOf(true) }
    var excluded by remember { mutableStateOf(setOf<Long>()) }
    var confirm by remember { mutableStateOf(false) }

    val value = valueText.replace(",", ".").toDoubleOrNull() ?: 0.0

    val rows: List<RaiseRow> = active
        .filter { dept == "Tümü" || it.department == dept }
        .map { e ->
            var s = when (mode) {
                RaiseMode.PERCENT -> e.baseSalary * (1 + value / 100.0)
                RaiseMode.AMOUNT -> if (e.salaryType == SalaryType.MONTHLY) e.baseSalary + value else e.baseSalary
            }
            if (rounding > 0 && s != e.baseSalary) s = ceil(s / rounding) * rounding
            var topped = false
            if (topUp && minWage != null && e.salaryType == SalaryType.MONTHLY && s < minWage.net) {
                s = minWage.net
                topped = true
            }
            RaiseRow(e, (s * 100).toLong() / 100.0, topped)
        }
    val changing = rows.filter { it.employee.id !in excluded && it.newSalary != it.employee.baseSalary }
    val monthlyIncrease = changing.filter { it.employee.salaryType == SalaryType.MONTHLY }.sumOf { it.newSalary - it.employee.baseSalary }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = c.surface, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, null, tint = c.primary, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Toplu zam", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text("Önce önizleyin, sonra uygulayın", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("bulk_raise_close")) {
                        Icon(Icons.Default.Close, "Kapat", tint = c.textPrimary)
                    }
                }

                LazyColumn(
                    Modifier.weight(1f).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        if (minWage != null) {
                            Surface(shape = RoundedCornerShape(18.dp), color = c.primary.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("${minWage.year} asgari ücreti", style = MaterialTheme.typography.labelMedium, color = c.primary)
                                    Text(
                                        "Net ${TimeUtils.formatCurrency(minWage.net)} · Brüt ${TimeUtils.formatCurrency(minWage.gross)}",
                                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary
                                    )
                                    if (minRaisePct != null) {
                                        Text(
                                            "Asgari ücret %${String.format(Locale("tr", "TR"), "%.2f", minRaisePct)} arttı.",
                                            style = MaterialTheme.typography.bodySmall, color = c.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("1. Zam nasıl yapılsın?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = mode == RaiseMode.PERCENT, onClick = { mode = RaiseMode.PERCENT }, label = { Text("Yüzde (%)") })
                            FilterChip(selected = mode == RaiseMode.AMOUNT, onClick = { mode = RaiseMode.AMOUNT }, label = { Text("Sabit tutar (₺)") })
                        }
                        OutlinedTextField(
                            value = valueText,
                            onValueChange = { v -> valueText = v.filter { it.isDigit() || it == ',' || it == '.' }.take(9) },
                            label = { Text(if (mode == RaiseMode.PERCENT) "Zam oranı (%)" else "Zam tutarı (₺, aylık)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("bulk_raise_value")
                        )
                        if (mode == RaiseMode.PERCENT) {
                            Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("10", "15", "20", "25").forEach { p ->
                                    FilterChip(selected = valueText == p, onClick = { valueText = p }, label = { Text("%$p") })
                                }
                                if (minRaisePct != null) {
                                    val p = String.format(Locale.US, "%.2f", minRaisePct)
                                    FilterChip(selected = valueText == p, onClick = { valueText = p }, label = { Text("Asgari ücret kadar") })
                                }
                            }
                        } else {
                            Text("Sabit tutar sadece aylık maaşlılara eklenir.", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    item {
                        Text("2. Kimlere?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            departments.forEach { d ->
                                FilterChip(selected = dept == d, onClick = { dept = d }, label = { Text(d) })
                            }
                        }
                    }
                    item {
                        Text("3. Yuvarlama", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "Yok", 10 to "10 ₺", 50 to "50 ₺", 100 to "100 ₺", 500 to "500 ₺").forEach { (r, l) ->
                                FilterChip(selected = rounding == r, onClick = { rounding = r }, label = { Text(l) })
                            }
                        }
                        Text("Yuvarlama hep yukarı yapılır.", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    }
                    if (minWage != null) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Asgari ücrete tamamla", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                    Text(
                                        "Zamdan sonra ${TimeUtils.formatCurrency(minWage.net)} altında kalan aylık maaşları asgari ücrete çeker.",
                                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary
                                    )
                                }
                                Switch(checked = topUp, onCheckedChange = { topUp = it }, modifier = Modifier.testTag("bulk_raise_topup"))
                            }
                        }
                    }
                    item {
                        Text("4. Önizleme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text("Zam yapmak istemediğiniz kişinin işaretini kaldırın.", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    }
                    if (rows.isEmpty()) {
                        item { Text("Bu bölümde aktif işçi yok.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
                    }
                    items(rows, key = { it.employee.id }) { r ->
                        val included = r.employee.id !in excluded
                        val diff = r.newSalary - r.employee.baseSalary
                        Surface(shape = RoundedCornerShape(16.dp), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(horizontal = 6.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = included,
                                    onCheckedChange = { on -> excluded = if (on) excluded - r.employee.id else excluded + r.employee.id },
                                    colors = CheckboxDefaults.colors(checkedColor = c.primary)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(r.employee.fullName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${r.employee.salaryType.title} · ${TimeUtils.formatCurrency(r.employee.baseSalary)}",
                                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1
                                    )
                                    if (r.toppedUp) {
                                        Text("Asgari ücrete tamamlandı", style = MaterialTheme.typography.labelSmall, color = c.statusLateFg)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 8.dp)) {
                                    Text(
                                        TimeUtils.formatCurrency(if (included) r.newSalary else r.employee.baseSalary),
                                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                                        color = if (included && diff > 0) c.statusPresentFg else c.textSecondary
                                    )
                                    if (included && diff != 0.0) {
                                        Text(
                                            (if (diff > 0) "+" else "") + TimeUtils.formatCurrency(diff),
                                            style = MaterialTheme.typography.labelSmall, color = c.statusPresentFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }

                Surface(color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${changing.size} kişinin maaşı değişecek", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
                            Text(
                                "+${TimeUtils.formatCurrency(monthlyIncrease)}/ay",
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.primary
                            )
                        }
                        Button(
                            onClick = { confirm = true },
                            enabled = changing.isNotEmpty(),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp).testTag("bulk_raise_apply")
                        ) { Text("Zammı uygula", fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(36.dp))
                    }
                }
            }
        }
    }

    if (confirm) {
        val desc = buildString {
            append(if (mode == RaiseMode.PERCENT) "%${valueText.ifBlank { "0" }} zam" else "${TimeUtils.formatCurrency(value)} zam")
            if (dept != "Tümü") append(", $dept")
            if (topUp && minWage != null) append(", asgari ücrete tamamlama")
        }
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Zam uygulansın mı?") },
            text = {
                Text("$desc\n\n${changing.size} kişinin taban ücreti değişecek. Aylık maaş giderine toplam +${TimeUtils.formatCurrency(monthlyIncrease)} eklenecek.\n\nDikkat: Maaş ekranı her ayı işçinin güncel ücretiyle hesaplar. Bu ayın maaşlarını eski ücretle ödeyecekseniz zammı maaşları ödedikten sonra, yeni ayın başında uygulayın.")
            },
            confirmButton = {
                Button(onClick = {
                    confirm = false
                    onApply(changing.map { it.employee to it.newSalary }, desc)
                }, modifier = Modifier.testTag("bulk_raise_confirm")) { Text("Evet, uygula") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Vazgeç") } }
        )
    }
}
