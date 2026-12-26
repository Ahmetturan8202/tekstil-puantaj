package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.util.LogbookStore
import com.example.util.MachineStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TR = Locale("tr", "TR")
private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", TR)

/** Tam ekran araç penceresi iskeleti: başlık + kapat + içerik. */
@Composable
private fun ToolScaffold(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val c = LocalAppColors.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = c.background) {
            Column(Modifier.fillMaxSize().imePadding()) {
                Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = c.onPrimaryContainer, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Kapat", tint = c.textPrimary) }
                }
                content()
            }
        }
    }
}

@Composable
private fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit, label: (String) -> String = { it }) {
    val c = LocalAppColors.current
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { opt ->
            val sel = opt == selected
            Surface(onClick = { onSelect(opt) }, shape = PillShape, color = if (sel) c.primary else c.surfaceContainerHigh, modifier = Modifier.height(38.dp)) {
                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(label(opt), style = MaterialTheme.typography.labelLarge, color = if (sel) MaterialTheme.colorScheme.onPrimary else c.textPrimary, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// =============================================================================
// Makine bakım takibi
// =============================================================================

@Composable
fun MachineMaintenanceDialog(onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    var version by remember { mutableStateOf(0) }
    val machines = remember(version) { MachineStore.all(context) }
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<MachineStore.Machine?>(null) }

    ToolScaffold("Makine bakımı", "Hangi makinenin bakımı ne zaman, unutmayın", Icons.Default.Build, onDismiss) {
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f, fill = true),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "add_btn") {
                Button(
                    onClick = { showAdd = true },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("machine_add_btn")
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Makine ekle", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (machines.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Default.Build,
                        title = "Henüz makine yok",
                        description = "Makinelerinizi ekleyin; bakım günü yaklaşınca ana sayfada hatırlatırız. Bakımlı makine daha az arıza, daha az iş kaybı demek."
                    )
                }
            }
            items(machines, key = { it.id }) { m ->
                val left = m.daysLeft()
                val (fg, bg, status) = when {
                    left == null -> Triple(c.textSecondary, c.surfaceContainerHigh, "Tarih yok")
                    left < 0 -> Triple(c.statusAbsentFg, c.statusAbsentBg, "${-left} gün gecikti")
                    left == 0 -> Triple(c.statusAbsentFg, c.statusAbsentBg, "Bakım bugün")
                    left <= 7 -> Triple(c.statusLateFg, c.statusLateBg, "$left gün kaldı")
                    else -> Triple(c.statusPresentFg, c.statusPresentBg, "$left gün kaldı")
                }
                AppCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${m.type} · her ${m.intervalDays} günde bir", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        StatusPill(label = status, fgColor = fg, bgColor = bg)
                    }
                    Spacer(Modifier.height(8.dp))
                    val lastText = runCatching { LocalDate.parse(m.lastMaintenance).format(DateTimeFormatter.ofPattern("d MMM yyyy", TR)) }.getOrDefault(m.lastMaintenance)
                    val nextText = m.nextDue?.format(DateTimeFormatter.ofPattern("d MMM yyyy", TR)) ?: "-"
                    Text("Son bakım: $lastText   ·   Sıradaki: $nextText", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    if (m.note.isNotBlank()) {
                        Text(m.note, style = MaterialTheme.typography.bodySmall, color = c.textPrimary, modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                MachineStore.markDone(context, m.id)
                                version++
                                Toast.makeText(context, "${m.name}: bakım bugün yapıldı olarak kaydedildi", Toast.LENGTH_SHORT).show()
                            },
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(containerColor = c.statusPresentBg, contentColor = c.statusPresentFg),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bakım yapıldı", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        IconButton(onClick = { toDelete = m }) { Icon(Icons.Default.Delete, "Makineyi sil", tint = c.textSecondary) }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddMachineDialog(
            onDismiss = { showAdd = false },
            onSave = { m ->
                MachineStore.upsert(context, m)
                version++
                showAdd = false
            }
        )
    }
    toDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("${m.name} silinsin mi?") },
            text = { Text("Bu makinenin bakım kaydı silinir.") },
            confirmButton = { TextButton(onClick = { MachineStore.delete(context, m.id); version++; toDelete = null }) { Text("Sil", color = c.statusAbsentFg) } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun AddMachineDialog(onDismiss: () -> Unit, onSave: (MachineStore.Machine) -> Unit) {
    val c = LocalAppColors.current
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MachineStore.TYPES.first()) }
    var interval by remember { mutableStateOf(90) }
    var last by remember { mutableStateOf(LocalDate.now().toString()) }
    var note by remember { mutableStateOf("") }
    val lastValid = runCatching { LocalDate.parse(last.trim()) }.isSuccess
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("Makine ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 520.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Makine adı (ör. Overlok 1)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("machine_name_field"))
                Text("Türü", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                ChipRow(MachineStore.TYPES, type, { type = it })
                Text("Bakım aralığı", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                ChipRow(MachineStore.INTERVALS.map { it.toString() }, interval.toString(), { interval = it.toInt() }) { "$it gün" }
                OutlinedTextField(
                    value = last,
                    onValueChange = { last = it },
                    label = { Text("Son bakım tarihi (yyyy-aa-gg)") },
                    isError = !lastValid,
                    supportingText = { if (!lastValid) Text("Örnek: 2026-12-01") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Not (isteğe bağlı)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && lastValid,
                onClick = {
                    onSave(MachineStore.Machine(System.currentTimeMillis(), name.trim(), type, last.trim(), interval, note.trim()))
                }
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

// =============================================================================
// Atölye defteri
// =============================================================================

@Composable
fun WorkshopLogbookDialog(onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    var version by remember { mutableStateOf(0) }
    val entries = remember(version) { LogbookStore.all(context) }
    var category by remember { mutableStateOf(LogbookStore.CATEGORIES.first()) }
    var text by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Tümü") }
    var query by remember { mutableStateOf("") }
    val filtered = entries.filter {
        (filter == "Tümü" || it.category == filter) &&
            (query.isBlank() || it.text.contains(query.trim(), ignoreCase = true))
    }

    ToolScaffold("Atölye defteri", "Arıza, kesinti, sipariş notu... ne olduysa yazın", Icons.Default.Book, onDismiss) {
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f, fill = true),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "composer") {
                AppCard(Modifier.fillMaxWidth()) {
                    Text("Yeni not", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    ChipRow(LogbookStore.CATEGORIES, category, { category = it })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Ör. 2 numaralı overlok iğne kırdı, yenisi takıldı") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("logbook_text_field")
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            LogbookStore.add(context, category, text)
                            text = ""
                            version++
                            Toast.makeText(context, "Deftere yazıldı", Toast.LENGTH_SHORT).show()
                        },
                        enabled = text.isNotBlank(),
                        shape = PillShape,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("logbook_save_btn")
                    ) { Text("Deftere yaz", style = MaterialTheme.typography.labelLarge) }
                }
            }
            if (entries.isNotEmpty()) {
                item(key = "filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppSearchField(value = query, onValueChange = { query = it }, placeholder = "Defterde ara")
                        ChipRow(listOf("Tümü") + LogbookStore.CATEGORIES, filter, { filter = it })
                    }
                }
            }
            if (entries.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Default.Book,
                        title = "Defter boş",
                        description = "Makine arızası, elektrik kesintisi, müşteri isteği gibi olayları buraya yazın. Ay sonunda neden geciktiğini hatırlamak kolaylaşır."
                    )
                }
            }
            val grouped = filtered.groupBy { it.date }
            grouped.forEach { (date, list) ->
                item(key = "h_$date") {
                    val label = runCatching {
                        val d = LocalDate.parse(date)
                        when (d) {
                            LocalDate.now() -> "Bugün"
                            LocalDate.now().minusDays(1) -> "Dün"
                            else -> d.format(DATE_FMT)
                        }
                    }.getOrDefault(date)
                    Text(label, style = MaterialTheme.typography.labelLarge, color = c.primary, modifier = Modifier.padding(top = 6.dp, start = 4.dp))
                }
                items(list, key = { it.id }) { e ->
                    LogRow(e, onDelete = { LogbookStore.delete(context, e.id); version++ })
                }
            }
        }
    }
}

@Composable
private fun LogRow(e: LogbookStore.Entry, onDelete: () -> Unit) {
    val c = LocalAppColors.current
    val accent: Color = when (e.category) {
        "Arıza" -> c.statusAbsentFg
        "Elektrik / su" -> c.statusLateFg
        "Sipariş" -> c.info
        "Kalite" -> c.tertiary
        "İş güvenliği" -> c.statusAbsentFg
        else -> c.primary
    }
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.padding(top = 4.dp).size(width = 4.dp, height = 36.dp).clip(RoundedCornerShape(2.dp)).background(accent))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.category, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                    Spacer(Modifier.width(8.dp))
                    Text(e.time, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
                Spacer(Modifier.height(2.dp))
                Text(e.text, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Notu sil", tint = c.textMuted, modifier = Modifier.size(20.dp)) }
        }
    }
}
