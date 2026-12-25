package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AuditLogEntity
import com.example.ui.components.AppCard
import com.example.ui.components.AppSearchField
import com.example.ui.components.ChoiceChipRow
import com.example.ui.components.EmptyState
import com.example.ui.components.HeaderIconButton
import com.example.ui.components.ScreenHeader
import androidx.compose.foundation.layout.statusBarsPadding
import com.example.ui.theme.BackgroundSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceSleek
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextMutedSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditLogDialog(
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val logs by viewModel.recentAuditLogs.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }

    val filterOptions = listOf("Tümü", "Giderler", "Avans & Maaş", "Yoklama", "Sistem")

    val filteredLogs = remember(logs, searchQuery, selectedFilter) {
        logs.filter { log ->
            val matchesFilter = when (selectedFilter) {
                "Giderler" -> log.targetItem.equals("Gider", ignoreCase = true) || log.actionType.contains("GİDER", ignoreCase = true)
                "Avans & Maaş" -> log.targetItem.equals("Avans", ignoreCase = true) || log.targetItem.equals("Maaş", ignoreCase = true) || log.actionType.contains("AVANS", ignoreCase = true)
                "Yoklama" -> log.targetItem.equals("Yoklama", ignoreCase = true) || log.actionType.contains("YOKLAMA", ignoreCase = true)
                "Sistem" -> log.targetItem.equals("Sistem", ignoreCase = true) || log.actionType.contains("SİSTEM", ignoreCase = true) || log.actionType.contains("GİRİŞ", ignoreCase = true)
                else -> true
            }

            val matchesSearch = searchQuery.isBlank() ||
                    log.description.contains(searchQuery, ignoreCase = true) ||
                    log.userName.contains(searchQuery, ignoreCase = true) ||
                    log.userRole.contains(searchQuery, ignoreCase = true) ||
                    log.formattedDate.contains(searchQuery, ignoreCase = true)

            matchesFilter && matchesSearch
        }
    }

    val c = LocalAppColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().testTag("audit_log_dialog"),
            color = c.background
        ) {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                ScreenHeader(
                    title = "İşlem geçmişi",
                    subtitle = "Gider, avans ve yoklama değişiklikleri · salt okunur"
                ) {
                    HeaderIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Kapat",
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_audit_log_btn")
                    )
                }
                AppSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Personel, gider veya kullanıcı ara",
                    modifier = Modifier.padding(horizontal = 16.dp).testTag("audit_log_search_field")
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChipRow(
                    options = filterOptions,
                    selected = selectedFilter,
                    onSelect = { selectedFilter = it }
                )
                Text(
                    text = "${filteredLogs.size} kayıt",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )

                if (filteredLogs.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f).padding(16.dp)) {
                        EmptyState(
                            icon = Icons.Default.History,
                            title = "Kayıt yok",
                            description = "Seçili filtre veya aramayla eşleşen işlem bulunamadı."
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("audit_logs_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)
                    ) {
                        items(filteredLogs, key = { it.id }) { log ->
                            AuditLogItemCard(log = log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogItemCard(log: AuditLogEntity) {
    val c = LocalAppColors.current
    val (badgeColor, badgeBg, icon) = when {
        log.actionType.contains("GİDER", ignoreCase = true) -> Triple(c.statusAbsentFg, c.statusAbsentBg, Icons.Default.MoneyOff)
        log.actionType.contains("AVANS", ignoreCase = true) || log.actionType.contains("MAAŞ", ignoreCase = true) -> Triple(c.statusPresentFg, c.statusPresentBg, Icons.Default.Payments)
        log.actionType.contains("YOKLAMA", ignoreCase = true) -> Triple(c.info, c.infoContainer, Icons.Default.VerifiedUser)
        else -> Triple(c.statusEarlyFg, c.statusEarlyBg, Icons.Default.Security)
    }

    AppCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Surface(shape = RoundedCornerShape(10.dp), color = badgeBg, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(log.description, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        log.userName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(" · ${log.userRole}", style = MaterialTheme.typography.labelMedium, color = badgeColor, maxLines = 1)
                }
                if (!log.userEmail.isNullOrBlank()) {
                    Text(log.userEmail, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(log.formattedDate, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        }
    }
}