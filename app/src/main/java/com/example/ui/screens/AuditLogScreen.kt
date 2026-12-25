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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("audit_log_dialog"),
            shape = MaterialTheme.shapes.large,
            color = BackgroundSleek,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = PrimaryContainerSleek,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = PrimarySleek,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "İşlem Geçmişi (Denetim Logları)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = "Tüm gider, avans ve yoklama değişiklikleri (Salt Okunur)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySleek
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_audit_log_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = TextMutedSleek,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Arama Kutusu
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Loglarda ara (Personel, gider, kullanıcı...)", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextMutedSleek, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Temizle", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimarySleek,
                        unfocusedBorderColor = OutlineSleek.copy(alpha = 0.5f),
                        focusedContainerColor = SurfaceSleek,
                        unfocusedContainerColor = SurfaceSleek
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audit_log_search_field")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Filtre Sekmeleri
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterOptions) { filter ->
                        val isSelected = selectedFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimarySleek,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceVariantSleek,
                                labelColor = TextPrimarySleek
                            ),
                            shape = MaterialTheme.shapes.extraSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bilgi Satırı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Toplam ${filteredLogs.size} işlem kaydı bulundu",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedSleek
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LocalAppColors.current.statusPresentBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(LocalAppColors.current.tertiary, shape = CircleShape)
                                )
                                Text(
                                    text = "Canlı Flow",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalAppColors.current.statusPresentFg
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LocalAppColors.current.surfaceContainer
                        ) {
                            Text(
                                text = "islem_gecmisi",
                                fontSize = 10.sp,
                                color = LocalAppColors.current.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                // Log Listesi
                if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = TextMutedSleek,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Henüz eşleşen işlem kaydı yok",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMutedSleek
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("audit_logs_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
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
    val (badgeColor, badgeBg, icon) = when {
        log.actionType.contains("GİDER", ignoreCase = true) -> Triple(LocalAppColors.current.statusAbsentFg, LocalAppColors.current.statusAbsentBg, Icons.Default.MoneyOff)
        log.actionType.contains("AVANS", ignoreCase = true) || log.actionType.contains("MAAŞ", ignoreCase = true) -> Triple(LocalAppColors.current.tertiary, LocalAppColors.current.statusPresentBg, Icons.Default.Payments)
        log.actionType.contains("YOKLAMA", ignoreCase = true) -> Triple(LocalAppColors.current.primary, LocalAppColors.current.statusLeaveBg, Icons.Default.VerifiedUser)
        else -> Triple(LocalAppColors.current.statusEarlyFg, LocalAppColors.current.statusEarlyBg, Icons.Default.Security)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Üst Satır: Kullanıcı Adı, Rolü ve Tarih/Saat
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = badgeBg,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = log.userName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = badgeBg,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = log.userRole,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = badgeColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (!log.userEmail.isNullOrBlank()) {
                            Text(
                                text = log.userEmail,
                                fontSize = 11.sp,
                                color = TextMutedSleek,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Tarih ve Saat
                Text(
                    text = log.formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedSleek,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Yapılan İşlem Açıklaması
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = BackgroundSleek,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = log.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimarySleek,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
