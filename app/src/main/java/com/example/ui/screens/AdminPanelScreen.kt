package com.example.ui.screens

import com.example.ui.components.AdminSupportSection
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.MaterialTheme

import com.example.ui.theme.LocalAppColors

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DiscountType
import com.example.data.model.PromoCodeEntity
import com.example.data.model.PromoUsageType
import com.example.data.model.WorkshopEntity
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class AdminTab(val title: String) {
    WORKSHOPS("Atölyeler & Müşteriler"),
    PROMO_CODES("İndirim Kodu Üreticisi"),
    SUPPORT("Destek & Geri Bildirim")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: AttendanceViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedAdminTab by remember { mutableStateOf(AdminTab.WORKSHOPS) }
    val workshops by viewModel.allWorkshops.collectAsStateWithLifecycle()
    val promoCodes by viewModel.allPromoCodes.collectAsStateWithLifecycle()

    var selectedWorkshopForDetail by remember { mutableStateOf<WorkshopEntity?>(null) }
    var showCreatePromoDialog by remember { mutableStateOf(false) }

    val adc = LocalAppColors.current
    Scaffold(containerColor = adc.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri Dön", tint = adc.textPrimary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Yönetici paneli", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = adc.textPrimary)
                    Text("${workshops.size} atölye · ${promoCodes.size} indirim kodu", style = MaterialTheme.typography.bodySmall, color = adc.textSecondary)
                }
            }
            Spacer(Modifier.height(12.dp))
            // Sekmeler
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = adc.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AdminTab.entries.forEach { tab ->
                        val sel = selectedAdminTab == tab
                        Surface(
                            onClick = { selectedAdminTab = tab },
                            shape = RoundedCornerShape(14.dp),
                            color = if (sel) adc.surface else adc.surfaceContainerLow,
                            border = if (sel) BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent) else null,
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when (tab) {
                                        AdminTab.WORKSHOPS -> Icons.Default.Factory
                                        AdminTab.PROMO_CODES -> Icons.Default.ConfirmationNumber
                                        AdminTab.SUPPORT -> Icons.Default.SupportAgent
                                    },
                                    contentDescription = null,
                                    tint = if (sel) adc.primary else adc.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when (tab) {
                                        AdminTab.WORKSHOPS -> "Atölyeler"
                                        AdminTab.PROMO_CODES -> "Kodlar"
                                        AdminTab.SUPPORT -> "Destek"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) adc.textPrimary else adc.textSecondary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))

            // CONTENT
            when (selectedAdminTab) {
                AdminTab.WORKSHOPS -> {
                    WorkshopsListSection(
                        workshops = workshops,
                        viewModel = viewModel,
                        onWorkshopClick = { selectedWorkshopForDetail = it }
                    )
                }
                AdminTab.PROMO_CODES -> {
                    PromoCodesManagementSection(
                        promoCodes = promoCodes,
                        viewModel = viewModel,
                        onOpenCreateDialog = { showCreatePromoDialog = true }
                    )
                }
                AdminTab.SUPPORT -> {
                    AdminSupportSection()
                }
            }
        }
    }

    // WORKSHOP DETAIL MODAL
    selectedWorkshopForDetail?.let { workshop ->
        WorkshopDetailDialog(
            workshop = workshop,
            viewModel = viewModel,
            onDismiss = { selectedWorkshopForDetail = null }
        )
    }

    // CREATE PROMO CODE MODAL
    if (showCreatePromoDialog) {
        CreatePromoCodeDialog(
            viewModel = viewModel,
            onDismiss = { showCreatePromoDialog = false }
        )
    }
}

/**
 * Workshops & Clients Section
 */
@Composable
private fun WorkshopsListSection(
    workshops: List<WorkshopEntity>,
    viewModel: AttendanceViewModel,
    onWorkshopClick: (WorkshopEntity) -> Unit
) {
    val isSyncingAllData by viewModel.isSyncingAllData.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }

    val filteredWorkshops = remember(workshops, searchQuery, selectedFilter) {
        workshops.filter { w ->
            val matchQuery = searchQuery.isBlank() ||
                    w.workshopName.contains(searchQuery, ignoreCase = true) ||
                    w.ownerName.contains(searchQuery, ignoreCase = true) ||
                    w.cityDistrict.contains(searchQuery, ignoreCase = true) ||
                    w.ownerPhone.contains(searchQuery)

            val matchFilter = when (selectedFilter) {
                "Aktif Lisanslı" -> w.licenseStatus == "ACTIVE_PAID"
                "Deneme Sürümü" -> w.licenseStatus == "ACTIVE_TRIAL"
                "Süresi Dolanlar" -> w.licenseStatus == "EXPIRED" || !w.isLicenseActive()
                else -> true
            }

            matchQuery && matchFilter
        }
    }

    val totalStaff = workshops.sumOf { it.registeredStaffCount }
    val activeCount = workshops.count { it.isLicenseActive() }
    val totalRevenue = workshops.sumOf { it.totalPlatformSpent }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // CLOUD SYNC QUICK ACTION CARD
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusPresentBg),
                border = BorderStroke(1.2.dp, LocalAppColors.current.statusPresentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Firestore Bulut Yedekleme & Senkronizasyon", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = LocalAppColors.current.statusPresentFg)
                        }
                    }
                    Text(
                        "Tüm yerel tabloları (personeller, yoklamalar, avans/kesinti/maaşlar, fason işler ve gelir/giderler) Firebase Firestore'a yedekleyin.",
                        fontSize = 11.5.sp,
                        color = LocalAppColors.current.statusPresentFg
                    )
                    Button(
                        onClick = { viewModel.syncAllDataToCloud() },
                        enabled = !isSyncingAllData,
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_sync_all_data_btn")
                    ) {
                        if (isSyncingAllData) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(syncStatusMessage ?: "Yedekleniyor...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tüm Verileri Buluta Yedekle", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // OVERVIEW STATS CARDS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = "Kayıtlı Atölye",
                    value = "${workshops.size}",
                    subtitle = "$activeCount Aktif Lisans",
                    icon = Icons.Default.Factory,
                    containerColor = LocalAppColors.current.primary,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Platform Geliri",
                    value = "₺${String.format(Locale("tr", "TR"), "%,.0f", totalRevenue)}",
                    subtitle = "$totalStaff Toplam Personel",
                    icon = Icons.Default.Paid,
                    containerColor = LocalAppColors.current.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // SEARCH BAR
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_workshop_search"),
                placeholder = { Text("Atölye adı, yetkili, telefon veya şehir ara...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LocalAppColors.current.textMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LocalAppColors.current.surface,
                    unfocusedContainerColor = LocalAppColors.current.surface
                )
            )
        }

        // FILTER CHIPS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Tümü", "Aktif Lisanslı", "Deneme Sürümü", "Süresi Dolanlar").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LocalAppColors.current.bannerSurface,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // WORKSHOPS LIST
        if (filteredWorkshops.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Kriterlere uygun atölye bulunamadı.",
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        } else {
            items(filteredWorkshops, key = { it.id }) { workshop ->
                WorkshopListItemCard(
                    workshop = workshop,
                    onClick = { onWorkshopClick(workshop) }
                )
            }
        }
    }
}

/**
 * Individual Workshop List Item Card
 */
@Composable
private fun WorkshopListItemCard(
    workshop: WorkshopEntity,
    onClick: () -> Unit
) {
    val now = System.currentTimeMillis()
    val isLicenseActive = workshop.isLicenseActive(now)
    val remainingDays = workshop.getRemainingDays(now)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("workshop_item_${workshop.id}"),
        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = if (isLicenseActive) LocalAppColors.current.primaryContainer else LocalAppColors.current.statusAbsentBg,
                                shape = MaterialTheme.shapes.small
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Factory,
                            contentDescription = null,
                            tint = if (isLicenseActive) LocalAppColors.current.primary else LocalAppColors.current.statusAbsentFg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            workshop.workshopName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${workshop.ownerName} • ${workshop.cityDistrict}",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // License Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        workshop.licenseStatus == "ACTIVE_PAID" -> LocalAppColors.current.statusPresentBg
                        workshop.licenseStatus == "ACTIVE_TRIAL" -> LocalAppColors.current.goldBadgeBg
                        else -> LocalAppColors.current.statusAbsentBg
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            workshop.licenseStatus == "ACTIVE_PAID" -> LocalAppColors.current.statusPresentBorder
                            workshop.licenseStatus == "ACTIVE_TRIAL" -> LocalAppColors.current.accentAmber
                            else -> LocalAppColors.current.statusAbsentBorder
                        }
                    )
                ) {
                    Text(
                        text = when {
                            workshop.licenseStatus == "ACTIVE_PAID" -> "Aktif Lisans ($remainingDays G)"
                            workshop.licenseStatus == "ACTIVE_TRIAL" -> "Deneme ($remainingDays G)"
                            else -> "Süresi Doldu"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            workshop.licenseStatus == "ACTIVE_PAID" -> LocalAppColors.current.statusPresentFg
                            workshop.licenseStatus == "ACTIVE_TRIAL" -> LocalAppColors.current.accentAmber
                            else -> LocalAppColors.current.statusAbsentFg
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // USAGE DURATION & PLATFORM SPENT BANNER
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = LocalAppColors.current.surfaceContainer,
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = LocalAppColors.current.textMuted, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Kullanım: ${workshop.getFormattedUsageDuration()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LocalAppColors.current.textSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Paid, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Harcanan: ₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.totalPlatformSpent)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.statusPresentFg
                        )
                    }
                }
            }

            if (workshop.foremanEmail.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = LocalAppColors.current.statusLeaveBg,
                    border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBg),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = LocalAppColors.current.primary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Yetkili Usta: ${workshop.foremanEmail}",
                            fontSize = 10.5.sp,
                            color = LocalAppColors.current.statusLeaveFg,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = LocalAppColors.current.surfaceContainer
            )

            // FINANCIAL & FASON PREVIEW CHIPS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Net Profit Chip
                val netProfit = workshop.calculateNetProfit()
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (netProfit >= 0) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg,
                    border = BorderStroke(1.dp, if (netProfit >= 0) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusAbsentBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Bu Ay Net Kâr", fontSize = 9.5.sp, color = LocalAppColors.current.textMuted, fontWeight = FontWeight.Medium)
                        Text(
                            "₺${String.format(Locale("tr", "TR"), "%,.0f", netProfit)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (netProfit >= 0) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg
                        )
                    }
                }

                // Salaries Chip
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = LocalAppColors.current.surfaceContainerLow,
                    border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Maaşlar", fontSize = 9.5.sp, color = LocalAppColors.current.textMuted, fontWeight = FontWeight.Medium)
                        Text(
                            "₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyStaffSalaries)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.textPrimary
                        )
                    }
                }

                // Fason Chip
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = LocalAppColors.current.statusPresentBg,
                    border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Fason Parti", fontSize = 9.5.sp, color = LocalAppColors.current.statusPresentFg, fontWeight = FontWeight.Medium)
                        Text(
                            "${workshop.activeFasonJobsCount} Aktif",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.statusPresentFg
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = null,
                        tint = LocalAppColors.current.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${workshop.registeredStaffCount} Personel (${workshop.departmentCount} Bölüm)",
                        fontSize = 12.sp,
                        color = LocalAppColors.current.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = LocalAppColors.current.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Detay & Konum >",
                        fontSize = 12.sp,
                        color = LocalAppColors.current.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Detailed Workshop Sheet / Dialog with Map Location & License Controls
 */
@Composable
private fun WorkshopDetailDialog(
    workshop: WorkshopEntity,
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val now = System.currentTimeMillis()
    val isLicenseActive = workshop.isLicenseActive(now)
    val remainingDays = workshop.getRemainingDays(now)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(32.dp),
            color = LocalAppColors.current.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(LocalAppColors.current.bannerSurface, MaterialTheme.shapes.small),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = LocalAppColors.current.bannerAccent)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                workshop.workshopName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Müşteri ID: #WS-${workshop.id} • ${workshop.cityDistrict}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // LİSANS DURUM KARTI
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLicenseActive) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isLicenseActive) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusAbsentBorder
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (isLicenseActive) Icons.Default.Verified else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (isLicenseActive) LocalAppColors.current.tertiary else LocalAppColors.current.statusAbsentFg,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Aktif Lisans Durumu",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isLicenseActive) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLicenseActive) LocalAppColors.current.tertiary else LocalAppColors.current.statusAbsentFg
                                ) {
                                    Text(
                                        text = if (isLicenseActive) "AKTİF" else "PASİF",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            InfoRow("Paket Türü:", workshop.licensePlanName)
                            InfoRow("Bitiş Tarihi:", workshop.getFormattedExpiryDate())
                            InfoRow(
                                "Kalan Süre:",
                                if (isLicenseActive) "$remainingDays Gün Kaldı" else "Lisans Süresi Doldu"
                            )
                        }
                    }

                    // 0. PLATFORM KULLANIM SÜRESİ VE TOPLAM HARCAMA DETAYI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.QueryStats,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "⏱️ Platform Kullanımı & Harcama Geçmişi",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = LocalAppColors.current.textPrimary
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LocalAppColors.current.primaryContainer,
                                    border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder)
                                ) {
                                    Text(
                                        text = workshop.getFormattedUsageDuration(),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LocalAppColors.current.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Highlight Platform Spent Box
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = LocalAppColors.current.statusPresentBg,
                                border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Bu Platforma Harcanan Toplam Para", fontSize = 11.5.sp, color = LocalAppColors.current.statusPresentFg, fontWeight = FontWeight.Medium)
                                        Text(
                                            "₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.totalPlatformSpent)}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LocalAppColors.current.statusPresentFg
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Ödeme Sayısı", fontSize = 11.sp, color = LocalAppColors.current.statusPresentFg)
                                        Text(
                                            "${workshop.totalPaidTransactionsCount} İşlem",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocalAppColors.current.statusPresentFg
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            InfoRow("Programı Kullanmaya Başlama:", workshop.getFormattedFirstUsageDate())
                            InfoRow("Toplam Kullanım Süresi:", workshop.getFormattedUsageDuration())
                            InfoRow(
                                "Atölye Sahibi / Yetkilisi:",
                                "${workshop.ownerName} (${workshop.ownerEmail})"
                            )
                            InfoRow(
                                "Yetkili Usta (Puantör) E-Postası:",
                                if (workshop.foremanEmail.isNotBlank()) workshop.foremanEmail else "Henüz Atanmadı (Ayarlardan eklenebilir)"
                            )
                        }
                    }

                    // 1. BU AYKİ KAZANÇ & FİNANSAL TABLO (NET KÂR / GELİR / GİDER)
                    val netProfit = workshop.calculateNetProfit()
                    val totalIncome = workshop.monthlyTotalRevenue + workshop.monthlyFasonIncome
                    val totalExpense = workshop.monthlyExpenses + workshop.monthlyStaffSalaries + workshop.monthlyFasonExpense
                    val profitMargin = if (totalIncome > 0) (netProfit / totalIncome) * 100 else 0.0

                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.tertiary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "💰 Bu Ayki Kazanç & Finansal Durum",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = LocalAppColors.current.textPrimary
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (netProfit >= 0) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg,
                                    border = BorderStroke(1.dp, if (netProfit >= 0) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusAbsentBorder)
                                ) {
                                    Text(
                                        text = "%${String.format(Locale("tr", "TR"), "%.1f", profitMargin)} Kârlılık",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (netProfit >= 0) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Highlight Net Profit Box
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (netProfit >= 0) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg,
                                border = BorderStroke(1.dp, if (netProfit >= 0) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusAbsentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Bu Ayki Net Kâr (Kazanç)", fontSize = 11.5.sp, color = LocalAppColors.current.textMuted, fontWeight = FontWeight.Medium)
                                        Text(
                                            "₺${String.format(Locale("tr", "TR"), "%,.0f", netProfit)}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (netProfit >= 0) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Toplam Giriş", fontSize = 11.sp, color = LocalAppColors.current.textMuted)
                                        Text(
                                            "₺${String.format(Locale("tr", "TR"), "%,.0f", totalIncome)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocalAppColors.current.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Detail Rows
                            InfoRow("Atölye Satış & Sipariş Geliri:", "₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyTotalRevenue)}")
                            InfoRow("Fason Üretim / İşleme Geliri:", "+₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyFasonIncome)}")
                            InfoRow("İşletme & Genel Giderler:", "-₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyExpenses)}")
                            InfoRow("Çalışan Maaşları Toplamı:", "-₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyStaffSalaries)}")
                            InfoRow("Dış Fason / Nakış / Baskı Gideri:", "-₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyFasonExpense)}")
                        }
                    }

                    // 2. ÇALIŞAN MAAŞLARI & BORRO DETAYI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "👥 Çalışan Maaşları & Bordro Detayı",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = LocalAppColors.current.textPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            InfoRow("Kayıtlı Personel Sayısı:", "${workshop.registeredStaffCount} Çalışan")
                            InfoRow("Aylık Toplam Maaş Hakedişi:", "₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyStaffSalaries)}")

                            val avgSalary = if (workshop.registeredStaffCount > 0) workshop.monthlyStaffSalaries / workshop.registeredStaffCount else 0.0
                            InfoRow("Personel Başı Ortalama Maaş:", "₺${String.format(Locale("tr", "TR"), "%,.0f", avgSalary)} / Ay")
                            InfoRow("Maaş Ödeme Durumu:", "Düzenli (Her Ayın Belirlenen Gününde)")

                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = LocalAppColors.current.surfaceContainerLow,
                                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 Kesinti ve mesailer dahil ${workshop.registeredStaffCount} personelin bordro dökümü sistemde kayıtlıdır.",
                                    fontSize = 11.5.sp,
                                    color = LocalAppColors.current.textSecondary,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    // 3. FASON TAKİP & DETAY KARTI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.ContentCut,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "🧵 Fason Takip & Dış İşlem Detayı",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = LocalAppColors.current.textPrimary
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LocalAppColors.current.secondaryContainer,
                                    border = BorderStroke(1.dp, LocalAppColors.current.secondaryContainer)
                                ) {
                                    Text(
                                        "${workshop.activeFasonJobsCount} Aktif Parti",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LocalAppColors.current.accentOrange,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            InfoRow("Alınan Fason İş Geliri:", "+₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyFasonIncome)}")
                            InfoRow("Verilen Dış Fason Gideri:", "-₺${String.format(Locale("tr", "TR"), "%,.0f", workshop.monthlyFasonExpense)}")

                            val fasonNet = workshop.monthlyFasonIncome - workshop.monthlyFasonExpense
                            InfoRow("Net Fason Dengesi:", "${if (fasonNet >= 0) "+" else ""}₺${String.format(Locale("tr", "TR"), "%,.0f", fasonNet)}")
                            InfoRow("Fason İşlemler Durumu:", workshop.fasonDetailsSummary)
                        }
                    }

                    // PERSONEL VE ÜRETİM BİLGİSİ
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "👥 Personel & Kapasite",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            InfoRow("Kayıtlı Personel Sayısı:", "${workshop.registeredStaffCount} Personel")
                            InfoRow("Aktif Departman:", "${workshop.departmentCount} Bölüm (Kesim, Dikim, Ütü, Kalite)")
                            InfoRow("Aylık Üretim Hacmi:", "${workshop.monthlyProductionPieces} Adet / Ay")
                            InfoRow("Son Sistem Girişi:", workshop.lastActiveDate)
                        }
                    }

                    // YETKİLİ & İLETİŞİM
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "👤 Yetkili & İletişim Bilgileri",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            InfoRow("Yetkili Adı:", workshop.ownerName)
                            InfoRow("Telefon Numarası:", workshop.ownerPhone)
                            InfoRow("E-Posta Adresi:", workshop.ownerEmail)

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Telefon", workshop.ownerPhone))
                                        Toast.makeText(context, "Telefon kopyalandı: ${workshop.ownerPhone}", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tel Kopyala", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${workshop.ownerPhone.replace(" ", "")}")
                                        }
                                        context.startActivity(intent)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ara", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // ATÖLYENİN DÜKKAN KONUMU VE AÇIK ADRESİ (HARİTA GÖRÜNÜMÜ)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "📍 Atölye Dükkan Konumu & Harita",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = LocalAppColors.current.textPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LocalAppColors.current.primaryContainer
                                ) {
                                    Text(
                                        workshop.cityDistrict,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = LocalAppColors.current.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // STYLIZED MAP CARD VIEW
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(LocalAppColors.current.outlineVariant)
                            ) {
                                // Map grid simulation background
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    repeat(4) {
                                        HorizontalDivider(color = LocalAppColors.current.outline, thickness = 1.dp)
                                    }
                                }

                                // Interactive Pin
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = "Pin",
                                        tint = LocalAppColors.current.statusAbsentFg,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = LocalAppColors.current.textPrimary.copy(alpha = 0.9f)
                                    ) {
                                        Text(
                                            workshop.workshopName,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            maxLines = 1
                                        )
                                    }
                                }

                                // Coordinates chip
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.9f)
                                ) {
                                    Text(
                                        "GPS: ${workshop.latitude}, ${workshop.longitude}",
                                        fontSize = 9.sp,
                                        color = LocalAppColors.current.textSecondary,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "Açık Adres:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                            Text(
                                workshop.fullAddress,
                                fontSize = 13.sp,
                                color = LocalAppColors.current.textPrimary,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Adres", workshop.fullAddress))
                                        Toast.makeText(context, "Adres panoya kopyalandı!", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Adresi Kopyala", fontSize = 11.5.sp)
                                }

                                Button(
                                    onClick = {
                                        val gmmIntentUri = Uri.parse("geo:${workshop.latitude},${workshop.longitude}?q=${Uri.encode(workshop.fullAddress)}")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                        mapIntent.setPackage("com.google.android.apps.maps")
                                        if (mapIntent.resolveActivity(context.packageManager) != null) {
                                            context.startActivity(mapIntent)
                                        } else {
                                            // Fallback browser map
                                            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(workshop.fullAddress)}")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.bannerSurface),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Haritada Aç", fontSize = 11.5.sp)
                                }
                            }
                        }
                    }

                    // YÖNETİCİ HIZLI LİSANS İŞLEMLERİ
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusLeaveBg),
                        border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "⚡ Yönetici Hızlı Lisans İşlemleri",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = LocalAppColors.current.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.extendWorkshopLicense(workshop.id, 30)
                                        Toast.makeText(context, "${workshop.workshopName} atölyesine +30 Gün Hediye Lisans Eklendi!", Toast.LENGTH_SHORT).show()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+30 Gün Ekle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.extendWorkshopLicense(workshop.id, 365)
                                        Toast.makeText(context, "${workshop.workshopName} atölyesine +1 Yıl Lisans Tanımlandı!", Toast.LENGTH_SHORT).show()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+1 Yıl Lisans", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    viewModel.cancelWorkshopLicense(workshop.id)
                                    Toast.makeText(context, "${workshop.workshopName} lisansı donduruldu / iptal edildi.", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalAppColors.current.statusAbsentFg),
                                border = BorderStroke(1.dp, LocalAppColors.current.statusAbsentBorder),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lisansı Dondur / İptal Et", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // BOTTOM CLOSE BUTTON
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.bannerSurface),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .height(48.dp)
                ) {
                    Text("Kapat", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Promo Codes Generator & Management Section
 */
@Composable
private fun PromoCodesManagementSection(
    promoCodes: List<PromoCodeEntity>,
    viewModel: AttendanceViewModel,
    onOpenCreateDialog: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // TOP BANNER & ACTION
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.bannerSurface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = LocalAppColors.current.bannerAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "İndirim & Promosyon Kodları",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Tekstil atölyelerine özel tek kullanımlık veya çoklu indirim kodları tanımlayın. Müşteriler abone olurken anında indirim kazansın.",
                        fontSize = 12.sp,
                        color = LocalAppColors.current.textMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenCreateDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_promo_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Yeni İndirim Kodu Oluştur", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // CODES LIST TITLE
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Oluşturulmuş Kodlar (${promoCodes.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = LocalAppColors.current.textPrimary
                )
            }
        }

        if (promoCodes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Henüz bir indirim kodu oluşturulmadı.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(promoCodes, key = { it.id }) { promo ->
                PromoCodeItemCard(
                    promo = promo,
                    onToggleActive = { viewModel.togglePromoCodeStatus(promo) },
                    onDelete = {
                        viewModel.deletePromoCode(promo)
                        Toast.makeText(context, "'${promo.code}' silindi.", Toast.LENGTH_SHORT).show()
                    },
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Promo", promo.code))
                        Toast.makeText(context, "Kod kopyalandı: ${promo.code}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

/**
 * Single Promo Code Card
 */
@Composable
private fun PromoCodeItemCard(
    promo: PromoCodeEntity,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    val isValid = promo.isValid()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = LocalAppColors.current.textPrimary
                    ) {
                        Text(
                            text = promo.code,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = LocalAppColors.current.bannerAccent,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onCopy) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Kopyala",
                            tint = LocalAppColors.current.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isValid) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg
                ) {
                    Text(
                        text = if (isValid) "AKTİF" else "PASİF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isValid) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "İndirim:",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = promo.getFormattedDiscountLabel(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = LocalAppColors.current.tertiary
                    )
                }

                Column {
                    Text(
                        text = "Kullanım Tipi:",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = if (promo.usageType == PromoUsageType.SINGLE_USE) "1 Kişilik (Tek)" else "Çoklu Kullanım",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalAppColors.current.textPrimary
                    )
                }

                Column {
                    Text(
                        text = "Kullanım Sayısı:",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${promo.usageCount} kez",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalAppColors.current.textPrimary
                    )
                }

                Column {
                    Text(
                        text = "Son Kullanma:",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = promo.expiryDate,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalAppColors.current.textPrimary
                    )
                }
            }

            if (!promo.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Açıklama: ${promo.note}",
                    fontSize = 11.5.sp,
                    color = Color.Gray
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = LocalAppColors.current.surfaceContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = promo.isActive,
                        onCheckedChange = { onToggleActive() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = LocalAppColors.current.tertiary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (promo.isActive) "Kod Aktif" else "Devre Dışı",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (promo.isActive) LocalAppColors.current.tertiary else Color.Gray
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Sil",
                        tint = LocalAppColors.current.statusAbsentFg
                    )
                }
            }
        }
    }
}

/**
 * Create Promo Code Dialog with all required settings
 */
@Composable
private fun CreatePromoCodeDialog(
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var codeName by remember { mutableStateOf("") }
    var usageType by remember { mutableStateOf(PromoUsageType.SINGLE_USE) }
    var discountType by remember { mutableStateOf(DiscountType.PERCENTAGE) }
    var discountValueText by remember { mutableStateOf("50") }
    var expiryDaysAhead by remember { mutableIntStateOf(90) }
    var note by remember { mutableStateOf("") }

    // Helper: generate random promo name
    fun generateRandomCode() {
        val prefixes = listOf("YENIMUSTERI", "TEKSTIL", "ATOLYE", "PATRON", "BAHAR", "KAZANC", "FASON")
        val randomNum = Random.nextInt(10, 99)
        val prefix = prefixes.random()
        val percent = if (discountType == DiscountType.PERCENTAGE) discountValueText else "IND"
        codeName = "$prefix$percent$randomNum".uppercase()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.94f),
            shape = RoundedCornerShape(32.dp),
            color = LocalAppColors.current.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // TITLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(LocalAppColors.current.bannerSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = LocalAppColors.current.bannerAccent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Yeni İndirim Kodu Oluştur", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("Yönetici Promosyon Aracı", fontSize = 11.5.sp, color = Color.Gray)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. KOD ADI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "1. İndirim Kodu Adı",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = codeName,
                                    onValueChange = { codeName = it.uppercase().replace(" ", "") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input"),
                                    placeholder = { Text("YENIMUSTERI50", maxLines = 1, softWrap = false) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    shape = MaterialTheme.shapes.small
                                )

                                OutlinedButton(
                                    onClick = { generateRandomCode() },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Üret", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // 2. KULLANIM TİPİ SEÇİMİ (1 Kişi vs Çoklu)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "2. Kullanım Tipi Seçimi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Text(
                                "Bu kodu sadece 1 kişi mi yoksa birden fazla kişi mi kullanabilsin?",
                                fontSize = 11.5.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UsageTypeOption(
                                    title = "Sadece 1 Kişi",
                                    subtitle = "Tek Kullanımlık (Kullanılınca biter)",
                                    icon = Icons.Default.Person,
                                    isSelected = usageType == PromoUsageType.SINGLE_USE,
                                    modifier = Modifier.weight(1f),
                                    onClick = { usageType = PromoUsageType.SINGLE_USE }
                                )

                                UsageTypeOption(
                                    title = "Birden Fazla Kişi",
                                    subtitle = "Çoklu Kullanım (Genel Kampanya)",
                                    icon = Icons.Default.Groups,
                                    isSelected = usageType == PromoUsageType.MULTI_USE,
                                    modifier = Modifier.weight(1f),
                                    onClick = { usageType = PromoUsageType.MULTI_USE }
                                )
                            }
                        }
                    }

                    // 3. İNDİRİM TÜRÜ VE MİKTARI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "3. İndirim Oranı & Türü",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = discountType == DiscountType.PERCENTAGE,
                                    onClick = {
                                        discountType = DiscountType.PERCENTAGE
                                        discountValueText = "50"
                                    },
                                    label = { Text("Yüzde (%)", maxLines = 1, softWrap = false) },
                                    leadingIcon = { Icon(Icons.Default.Percent, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.weight(1f)
                                )

                                FilterChip(
                                    selected = discountType == DiscountType.FIXED_TL,
                                    onClick = {
                                        discountType = DiscountType.FIXED_TL
                                        discountValueText = "1000"
                                    },
                                    label = { Text("Sabit (TL)", maxLines = 1, softWrap = false) },
                                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = discountValueText,
                                onValueChange = { discountValueText = it.filter { ch -> ch.isDigit() } },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text(if (discountType == DiscountType.PERCENTAGE) "İndirim Yüzdesi (%)" else "İndirim Tutarı (TL)")
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                trailingIcon = {
                                    Text(
                                        if (discountType == DiscountType.PERCENTAGE) "%" else "TL",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Quick Presets
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (discountType == DiscountType.PERCENTAGE) {
                                    listOf("10", "20", "30", "50", "75").forEach { p ->
                                        SuggestionChip(
                                            onClick = { discountValueText = p },
                                            label = { Text("%$p", fontSize = 12.sp, maxLines = 1, softWrap = false) }
                                        )
                                    }
                                } else {
                                    listOf("500", "1000", "2000", "5000").forEach { t ->
                                        SuggestionChip(
                                            onClick = { discountValueText = t },
                                            label = { Text("$t TL", fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. GEÇERLİLİK SÜRESİ (SON KULLANMA TARİHİ)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "4. Geçerlilik Süresi (Son Kullanma)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = LocalAppColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val cal = Calendar.getInstance().apply {
                                add(Calendar.DAY_OF_YEAR, expiryDaysAhead)
                            }
                            val sdf = SimpleDateFormat("dd MMMM yyyy (yyyy-MM-dd)", Locale("tr", "TR"))
                            val formattedExpiry = sdf.format(cal.time)

                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = LocalAppColors.current.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = LocalAppColors.current.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Son Kullanma Tarihi:", fontSize = 11.sp, color = Color.Gray)
                                        Text(formattedExpiry, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = LocalAppColors.current.textPrimary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Pair(30, "+30 Gün"),
                                    Pair(60, "+60 Gün"),
                                    Pair(90, "+90 Gün"),
                                    Pair(180, "+6 Ay"),
                                    Pair(365, "+1 Yıl")
                                ).forEach { (days, label) ->
                                    FilterChip(
                                        selected = expiryDaysAhead == days,
                                        onClick = { expiryDaysAhead = days },
                                        label = { Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                        }
                    }

                    // 5. NOT / AÇIKLAMA (OPSİYONEL)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Not (isteğe bağlı)") },
                        placeholder = { Text("Örn: Merter fuarı ziyaretçilerine özel") },
                        shape = MaterialTheme.shapes.small
                    )
                }

                // SUBMIT BUTTON
                Button(
                    onClick = {
                        val cleanCode = codeName.trim().uppercase()
                        if (cleanCode.isBlank()) {
                            Toast.makeText(context, "Lütfen geçerli bir kod adı girin!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val dValue = discountValueText.toDoubleOrNull() ?: 0.0
                        if (dValue <= 0) {
                            Toast.makeText(context, "Lütfen geçerli bir indirim tutarı girin!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val cal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, expiryDaysAhead)
                        }
                        val expiryTimestamp = cal.timeInMillis
                        val dateSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val expiryDateStr = dateSdf.format(cal.time)

                        viewModel.createPromoCode(
                            code = cleanCode,
                            discountType = discountType,
                            discountValue = dValue,
                            usageType = usageType,
                            expiryDate = expiryDateStr,
                            expiryTimestamp = expiryTimestamp,
                            note = note.takeIf { it.isNotBlank() },
                            onComplete = {
                                Toast.makeText(
                                    context,
                                    "'$cleanCode' indirim kodu başarıyla oluşturuldu ve yayınlandı!",
                                    Toast.LENGTH_LONG
                                ).show()
                                onDismiss()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kodu oluştur", fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun UsageTypeOption(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) LocalAppColors.current.primaryContainer else LocalAppColors.current.surfaceContainerLow
        ),
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) LocalAppColors.current.primary else LocalAppColors.current.outlineVariant
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isSelected) LocalAppColors.current.primary else Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isSelected) LocalAppColors.current.primary else LocalAppColors.current.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                subtitle,
                fontSize = 10.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val sc = LocalAppColors.current
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = sc.surface),
        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = sc.textSecondary, style = MaterialTheme.typography.labelMedium)
                Icon(icon, contentDescription = null, tint = containerColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = sc.textPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, color = sc.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.5.sp, color = Color.Gray)
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.textPrimary)
    }
}
