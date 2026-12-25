package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.WorkshopEntity
import com.example.ui.components.SalaryReportExportDialog
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMutedSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.AccountingExportHelper
import com.example.util.BiometricLockHelper
import com.example.util.NumberFormatUtils
import com.example.util.PrivacyMaskUtils
import com.example.util.TimeUtils
import java.util.Locale

@Composable
fun AccountantPortalScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userAccount by viewModel.userAccount.collectAsState()
    val clientWorkshops by viewModel.accountantWorkshops.collectAsState()
    val selectedWorkshop by viewModel.selectedWorkshopForAccountant.collectAsState()
    val companySettings by viewModel.companySettings.collectAsState()
    val activeEmployees by viewModel.activeEmployees.collectAsState()
    val monthlySummaries by viewModel.monthlySummaries.collectAsState()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsState()
    val appLockEnabled by viewModel.appLockEnabled.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedSectionTab by remember { mutableIntStateOf(0) }
    var showSalaryReportExportDialog by remember { mutableStateOf(false) }
    var showSensitiveInfo by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedWorkshop != null) {
        viewModel.selectWorkshopForAccountant(null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // VIEW TOGGLE: If No Workshop Selected -> SHOW WORKSHOP LIST (MÜŞTERİLERİM)
        // If Workshop Selected -> SHOW DETAILED ACCOUNTING MODULES
        if (selectedWorkshop == null) {
            AccountantWorkshopListView(
                userAccount = userAccount,
                workshops = clientWorkshops,
                searchQuery = searchQuery,
                appLockEnabled = appLockEnabled,
                onToggleAppLock = { enabled ->
                    if (enabled && !BiometricLockHelper.canAuthenticate(context)) {
                        Toast.makeText(
                            context,
                            "Cihazda parmak izi, yüz tanıma veya ekran kilidi tanımlı değil.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        viewModel.setAppLockEnabled(enabled)
                    }
                },
                onSearchChange = { searchQuery = it },
                onSelectWorkshop = { workshop ->
                    viewModel.selectWorkshopForAccountant(workshop)
                },
                onOpenPortal = { viewModel.openPortalSelection() },
                onLogout = { viewModel.logout() }
            )
        } else {
            // Aktif Seçili Atölye Bilgisi ve Değiştirme Butonu (Kompakt Üst Bar)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusPresentFg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(LocalAppColors.current.tertiary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = selectedWorkshop?.workshopName ?: "",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Patron: ${selectedWorkshop?.ownerName ?: "-"}",
                                fontSize = 11.sp,
                                color = LocalAppColors.current.statusPresentBorder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.selectWorkshopForAccountant(null) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Atölye Değiştir", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            selectedWorkshop?.let { workshop ->
                AccountantWorkshopDetailView(
                    workshop = workshop,
                    viewModel = viewModel,
                    activeEmployees = activeEmployees,
                    monthlySummaries = monthlySummaries,
                    selectedYearMonth = selectedYearMonth,
                    selectedTab = selectedSectionTab,
                    showSensitiveInfo = showSensitiveInfo,
                    onToggleSensitiveInfo = { showSensitiveInfo = !showSensitiveInfo },
                    onTabSelect = { selectedSectionTab = it },
                    onExportExcel = {
                        showSalaryReportExportDialog = true
                    }
                )
            }
        }
    }

    val workshopForExport = selectedWorkshop
    if (showSalaryReportExportDialog && workshopForExport != null) {
        val workshopSettings = companySettings.copy(
            companyName = workshopForExport.workshopName
        )
        SalaryReportExportDialog(
            settings = workshopSettings,
            yearMonth = selectedYearMonth,
            summaries = monthlySummaries,
            onDismiss = { showSalaryReportExportDialog = false }
        )
    }
}

// -------------------------------------------------------------
// 1. MÜŞTERİ ATÖLYELER LİSTESİ (MULTI-TENANT LIST)
// -------------------------------------------------------------
@Composable
private fun AccountantWorkshopListView(
    userAccount: com.example.data.model.UserAccountEntity?,
    workshops: List<WorkshopEntity>,
    searchQuery: String,
    appLockEnabled: Boolean,
    onToggleAppLock: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectWorkshop: (WorkshopEntity) -> Unit,
    onOpenPortal: () -> Unit,
    onLogout: () -> Unit
) {
    val filtered = remember(workshops, searchQuery) {
        if (searchQuery.isBlank()) workshops
        else workshops.filter {
            it.workshopName.contains(searchQuery, ignoreCase = true) ||
            it.ownerName.contains(searchQuery, ignoreCase = true) ||
            it.cityDistrict.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // TOP HEADER: Mali Müşavir Portal Bilgisi (Kaydırılabilir Header Item)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accountant_top_bar"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusPresentFg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(LocalAppColors.current.tertiary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "💼 Mali Müşavir Portalı",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = LocalAppColors.current.statusPresentFg
                                    ) {
                                        Text(
                                            text = "SMMM Yetkisi",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocalAppColors.current.statusPresentBg,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${userAccount?.displayName ?: "Mali Müşavir"} (${userAccount?.email ?: ""})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = LocalAppColors.current.statusPresentBorder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onOpenPortal,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalAppColors.current.statusPresentBorder),
                                border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("accountant_portal_btn")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "Portal", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Portal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = onLogout,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalAppColors.current.statusAbsentBorder),
                                border = BorderStroke(1.dp, LocalAppColors.current.statusAbsentBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("accountant_logout_btn")
                            ) {
                                Icon(Icons.Default.ExitToApp, contentDescription = "Çıkış Yap", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Çıkış", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        item(key = "accountant_security_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accountant_security_card"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, LocalAppColors.current.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = LocalAppColors.current.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Uygulama kilidi (parmak izi / yüz / cihaz PIN'i)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = "Güvenlik • KVKK koruması",
                                fontSize = 11.sp,
                                color = TextSecondarySleek
                            )
                        }
                    }
                    Switch(
                        checked = appLockEnabled,
                        onCheckedChange = onToggleAppLock,
                        modifier = Modifier.testTag("accountant_app_lock_switch")
                    )
                }
            }
        }
        item {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accountant_search_workshop"),
                placeholder = { Text("Atölye adı, patron adı veya il/ilçe ara...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Müşteri Tekstil Atölyelerim (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )
                Text(
                    text = "Yetkilendirilmiş Müşteriler",
                    fontSize = 12.sp,
                    color = TextSecondarySleek
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Business,
                            contentDescription = null,
                            tint = TextMutedSleek,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Yetkili Atölye Bulunamadı",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "Patronlar 'Ayarlar -> Mali Müşavir' sekmesinden sizin e-posta adresinizi yetkilendirdiklerinde burada görünecektir.",
                            fontSize = 12.sp,
                            color = TextSecondarySleek,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { workshop ->
                WorkshopClientCard(
                    workshop = workshop,
                    onClick = { onSelectWorkshop(workshop) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun WorkshopClientCard(
    workshop: WorkshopEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("workshop_client_${workshop.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, LocalAppColors.current.tertiary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(LocalAppColors.current.tertiary.copy(alpha = 0.12f), MaterialTheme.shapes.small),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Business,
                            contentDescription = null,
                            tint = LocalAppColors.current.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = workshop.workshopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondarySleek, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Patron: ${workshop.ownerName}",
                                fontSize = 12.sp,
                                color = TextSecondarySleek
                            )
                        }
                    }
                }

                // License Badge
                val isPaid = workshop.licenseStatus.contains("PAID", ignoreCase = true)
                Box(
                    modifier = Modifier
                        .background(
                            if (isPaid) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusLateBg,
                            MaterialTheme.shapes.extraSmall
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isPaid) "Aktif Lisans" else "Deneme Sürümü",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) LocalAppColors.current.tertiary else LocalAppColors.current.accentAmber
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Kayıtlı Personel", fontSize = 11.sp, color = TextSecondarySleek)
                    Text("${workshop.registeredStaffCount} Kişi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                }
                Column {
                    Text("Aylık Maaş Yükü", fontSize = 11.sp, color = TextSecondarySleek)
                    Text("₺${NumberFormatUtils.formatCurrency(workshop.monthlyStaffSalaries)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.tertiary)
                }
                Column {
                    Text("Konum", fontSize = 11.sp, color = TextSecondarySleek)
                    Text(workshop.cityDistrict.split("/").firstOrNull()?.trim() ?: "İstanbul", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimarySleek)
                }
            }

            // Action Button
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Default.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Puantaj, SGK ve Maaş İcmalini İncele", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// 2. ATÖLYE DETAY VE MUHASEBE MODÜLLERİ VIEW
// -------------------------------------------------------------
@Composable
private fun AccountantWorkshopDetailView(
    workshop: WorkshopEntity,
    viewModel: AttendanceViewModel,
    activeEmployees: List<com.example.data.model.EmployeeEntity>,
    monthlySummaries: List<com.example.data.model.MonthlyEmployeeSummary>,
    selectedYearMonth: String,
    selectedTab: Int,
    showSensitiveInfo: Boolean,
    onToggleSensitiveInfo: () -> Unit,
    onTabSelect: (Int) -> Unit,
    onExportExcel: () -> Unit
) {
    val tabTitles = listOf("Maaş & Prim İcmali", "SGK Eksik Gün & APHB", "Mali Özet")

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Module Tab Selector
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SurfaceCard,
            contentColor = LocalAppColors.current.tertiary
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onTabSelect(index) },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        // Export & Action Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Dönem: ${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = TextPrimarySleek,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSensitiveInfo,
                        modifier = Modifier.testTag("accountant_privacy_toggle")
                    ) {
                        Icon(
                            imageVector = if (showSensitiveInfo) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showSensitiveInfo) "TC ve IBAN gizle" else "TC ve IBAN göster",
                            tint = TextPrimarySleek
                        )
                    }
                    Button(
                        onClick = onExportExcel,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("report_export_pdf_excel_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rapor Çıktısı Al (PDF/Excel)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

        // TAB CONTENTS
        when (selectedTab) {
            0 -> MonthlyPayrollIcmalTab(activeEmployees, monthlySummaries, showSensitiveInfo)
            1 -> SgkDeclarationSummaryTab(activeEmployees, monthlySummaries, selectedYearMonth, showSensitiveInfo)
            2 -> FinancialOverviewTab(workshop, activeEmployees, monthlySummaries)
        }
    }
}

// -------------------------------------------------------------
// TAB 1: MAAŞ VE PRİM İCMAL TABLOSU
// -------------------------------------------------------------
@Composable
private fun MonthlyPayrollIcmalTab(
    activeEmployees: List<com.example.data.model.EmployeeEntity>,
    monthlySummaries: List<com.example.data.model.MonthlyEmployeeSummary>,
    showSensitiveInfo: Boolean
) {
    val summaryMap = remember(monthlySummaries) {
        monthlySummaries.associateBy { it.employee.id }
    }

    val totalNet = activeEmployees.sumOf { emp -> summaryMap[emp.id]?.salaryCalculation?.netPayableSalary ?: emp.baseSalary }
    val totalOvertime = activeEmployees.sumOf { emp -> summaryMap[emp.id]?.salaryCalculation?.overtimeEarnings ?: 0.0 }
    val totalBonus = activeEmployees.sumOf { emp -> summaryMap[emp.id]?.salaryCalculation?.bonusAdditions ?: 0.0 }
    val totalAdvance = activeEmployees.sumOf { emp -> summaryMap[emp.id]?.salaryCalculation?.advancesDeduction ?: 0.0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary KPI Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusPresentBg),
                border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Toplam Net Maaş", fontSize = 11.sp, color = LocalAppColors.current.statusPresentFg)
                        Text("₺${NumberFormatUtils.formatCurrency(totalNet)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusPresentFg)
                    }
                    Column {
                        Text("Toplam Mesai", fontSize = 11.sp, color = LocalAppColors.current.statusPresentFg)
                        Text("₺${NumberFormatUtils.formatCurrency(totalOvertime)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusPresentFg)
                    }
                    Column {
                        Text("Toplam Avans", fontSize = 11.sp, color = LocalAppColors.current.statusPresentFg)
                        Text("₺${NumberFormatUtils.formatCurrency(totalAdvance)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusAbsentFg)
                    }
                }
            }
        }

        item {
            Text(
                text = "Personel Hakediş Detay Listesi",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimarySleek
            )
        }

        items(activeEmployees, key = { it.id }) { emp ->
            val summary = summaryMap[emp.id]
            val base = emp.baseSalary
            val daysPresent = summary?.daysPresent ?: 24
            val otHours = (summary?.totalOvertimeMinutes ?: 0) / 60.0
            val otPay = summary?.salaryCalculation?.overtimeEarnings ?: 0.0
            val regularWage = summary?.salaryCalculation?.baseSalaryEarned ?: base
            val bonus = summary?.salaryCalculation?.bonusAdditions ?: 0.0
            val advance = summary?.salaryCalculation?.advancesDeduction ?: 0.0
            val penalty = summary?.salaryCalculation?.penaltyDeductions ?: 0.0
            val net = summary?.salaryCalculation?.netPayableSalary ?: base

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = emp.fullName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = "${emp.department} • ${emp.salaryType.title}",
                                fontSize = 11.sp,
                                color = TextSecondarySleek
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₺${NumberFormatUtils.formatCurrency(net)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = LocalAppColors.current.tertiary
                            )
                            Text(
                                text = "Net Ödenecek",
                                fontSize = 10.sp,
                                color = TextSecondarySleek
                            )
                        }
                    }

                    // Özlük ve Banka Bilgi Şeridi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (emp.nationalId.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLeaveBg) {
                                Text(
                                    "TC: ${PrivacyMaskUtils.maskTcKimlik(emp.nationalId, revealed = showSensitiveInfo)}",
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = LocalAppColors.current.statusLeaveFg,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (emp.sgkJobCode.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusPresentBg) {
                                Text("SGK Kod: ${emp.sgkJobCode}", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusPresentFg, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (emp.iban.isNotBlank()) {
                            Text(
                                "IBAN: ${PrivacyMaskUtils.maskIban(emp.iban, revealed = showSensitiveInfo)}",
                                fontSize = 10.sp,
                                color = TextSecondarySleek,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val holidayExtra = summary?.salaryCalculation?.holidayExtraPay ?: 0.0
                    if (holidayExtra > 0.0) {
                        Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.primaryContainer) {
                            Text(
                                text = "Resmi Tatil Ek Ücret (md.47): +₺${NumberFormatUtils.formatCurrency(holidayExtra)}",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.onPrimaryContainer
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))

                    // Ayrıştırılmış Normal Hakediş ve Fazla Mesai Sütunları
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Normal Hak Ediş", fontSize = 10.sp, color = TextSecondarySleek)
                            Text("₺${NumberFormatUtils.formatCurrency(regularWage)} ($daysPresent Gün)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                        }
                        Column {
                            Text("Fazla Mesai", fontSize = 10.sp, color = TextSecondarySleek)
                            Text(
                                text = if (otPay > 0) "+₺${NumberFormatUtils.formatCurrency(otPay)} (${String.format(Locale("tr", "TR"), "%.1f", otHours)}s)" else "0,0 Saat",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (otPay > 0) LocalAppColors.current.tertiary else TextSecondarySleek
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Avans & Kesinti", fontSize = 10.sp, color = TextSecondarySleek)
                            val totalDed = advance + penalty
                            Text(
                                text = if (totalDed > 0) "-₺${NumberFormatUtils.formatCurrency(totalDed)}" else "₺0",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (totalDed > 0) LocalAppColors.current.statusAbsentFg else TextSecondarySleek
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// -------------------------------------------------------------
// TAB 2: SGK EKSİK GÜN VE BİLDİRGE CETVELİ
// -------------------------------------------------------------
@Composable
private fun SgkDeclarationSummaryTab(
    activeEmployees: List<com.example.data.model.EmployeeEntity>,
    monthlySummaries: List<com.example.data.model.MonthlyEmployeeSummary>,
    selectedYearMonth: String,
    showSensitiveInfo: Boolean
) {
    val payrollRecords = remember(monthlySummaries, selectedYearMonth) {
        monthlySummaries.map { s ->
            com.example.util.MonthlyPayrollRecord(
                employeeId = s.employee.id,
                yearMonth = selectedYearMonth,
                daysPresent = s.daysPresent,
                daysAbsent = s.daysAbsent,
                daysLeavePaid = s.daysLeavePaid,
                daysLeaveUnpaid = s.daysLeaveUnpaid,
                daysSickReport = s.daysSickReport,
                netSalary = s.salaryCalculation.netPayableSalary,
                holidayWorkedDays = s.holidayWorkedDays,
                holidayExtraPay = s.salaryCalculation.holidayExtraPay
            )
        }
    }

    val sgkRows = remember(activeEmployees, payrollRecords) {
        AccountingExportHelper.buildSgkDeclarationData(activeEmployees, payrollRecords)
    }

    val totalMissing = sgkRows.sumOf { it.missingDays }
    val totalWork = sgkRows.sumOf { it.totalWorkDays }
    val totalPaidLeave = sgkRows.sumOf { it.daysLeavePaid }
    val totalSick = sgkRows.sumOf { it.daysSickReport }
    val totalUnpaid = sgkRows.sumOf { it.daysLeaveUnpaid }
    val totalAbsent = sgkRows.sumOf { it.daysAbsent }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // SGK Legal & Compliance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusLeaveBg),
                border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = LocalAppColors.current.statusLeaveFg, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SGK Aylık Prim & Hizmet Bildirgesi (APHB) Uyumu",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = LocalAppColors.current.statusLeaveFg
                        )
                    }
                    Text(
                        text = "Toplam $totalWork SGK prim günü ve $totalMissing eksik gün tespit edildi. Yıllık izin, raporlu sağlık izni (Kod 01) ve ücretsiz izinler (Kod 21) resmi mevzuata uygun şekilde ayrı ayrı sınıflandırılmıştır.",
                        fontSize = 11.5.sp,
                        color = LocalAppColors.current.onPrimaryContainer,
                        lineHeight = 16.sp
                    )

                    // 4-Lü SGK İzin/Eksik Gün Dağılım Kartları
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Card(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.extraSmall, colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow)) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Yıllık İzin", fontSize = 9.5.sp, color = TextSecondarySleek)
                                Text("$totalPaidLeave Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.primary)
                            }
                        }
                        Card(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.extraSmall, colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow)) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Rapor (01)", fontSize = 9.5.sp, color = TextSecondarySleek)
                                Text("$totalSick Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.accentAmber)
                            }
                        }
                        Card(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.extraSmall, colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow)) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Ücretsiz (21)", fontSize = 9.5.sp, color = TextSecondarySleek)
                                Text("$totalUnpaid Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusAbsentFg)
                            }
                        }
                        Card(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.extraSmall, colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow)) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Devamsız (03)", fontSize = 9.5.sp, color = TextSecondarySleek)
                                Text("$totalAbsent Gün", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusAbsentFg)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "SGK Eksik Gün Bildirim Listesi & Özlük Detayı",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimarySleek
            )
        }

        items(sgkRows, key = { it.employeeId }) { row ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(
                    1.dp,
                    if (row.missingDays > 0) LocalAppColors.current.accentAmber.copy(alpha = 0.5f) else Color.Transparent
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.employeeName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = "TC: ${PrivacyMaskUtils.maskTcKimlik(row.tcKimlikNo, revealed = showSensitiveInfo)} • ${row.department} ${if (row.sgkJobCode.isNotBlank()) "• Meslek: ${row.sgkJobCode}" else ""}",
                                fontSize = 10.5.sp,
                                color = TextSecondarySleek
                            )
                        }

                        // Status Badge
                        Box(
                            modifier = Modifier
                                .background(
                                    if (row.missingDays == 0) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusLateBg,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (row.missingDays == 0) "30 Gün Tam" else "${row.missingDays} Gün Eksik",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (row.missingDays == 0) LocalAppColors.current.tertiary else LocalAppColors.current.accentAmber
                            )
                        }
                    }

                    // Ayrı Ayrı Eksik Gün Nedenleri
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (row.daysLeavePaid > 0) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLeaveBg) {
                                Text("Yıllık İzin: ${row.daysLeavePaid}g", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusLeaveFg, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (row.daysSickReport > 0) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusLateBg) {
                                Text("Raporlu: ${row.daysSickReport}g (Kod 01)", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusLateFg, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (row.daysLeaveUnpaid > 0) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.statusAbsentBg) {
                                Text("Ücretsiz İzin: ${row.daysLeaveUnpaid}g (Kod 21)", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.statusAbsentFg, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (row.daysAbsent > 0) {
                            Surface(shape = RoundedCornerShape(4.dp), color = LocalAppColors.current.surfaceContainer) {
                                Text("Devamsız: ${row.daysAbsent}g (Kod 03)", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, color = LocalAppColors.current.textSecondary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (row.missingDays > 0) {
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = LocalAppColors.current.accentAmber, modifier = Modifier.size(14.dp))
                            Text(
                                text = "SGK Bildirge Kodu ${row.sgkReasonCode}: ${row.sgkReasonDescription}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LocalAppColors.current.statusLateFg
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// -------------------------------------------------------------
// TAB 3: GENEL MALİ ÖZET TABLOSU
// -------------------------------------------------------------
@Composable
private fun FinancialOverviewTab(
    workshop: WorkshopEntity,
    activeEmployees: List<com.example.data.model.EmployeeEntity>,
    monthlySummaries: List<com.example.data.model.MonthlyEmployeeSummary>
) {
    val totalNetSalaries = activeEmployees.sumOf { emp ->
        monthlySummaries.find { it.employee.id == emp.id }?.salaryCalculation?.netPayableSalary ?: emp.baseSalary
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Atölye Finansal ve İdari Bilgileri",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Firma Ünvanı:", fontSize = 12.sp, color = TextSecondarySleek)
                        Text(workshop.workshopName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Firma Yetkilisi:", fontSize = 12.sp, color = TextSecondarySleek)
                        Text(workshop.ownerName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("İletişim Telefonu:", fontSize = 12.sp, color = TextSecondarySleek)
                        Text(workshop.ownerPhone.ifBlank { "0532 XXX XX XX" }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Adres / Bölge:", fontSize = 12.sp, color = TextSecondarySleek)
                        Text(workshop.cityDistrict, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Toplam Aylık Maaş Yükü:", fontSize = 12.sp, color = TextSecondarySleek)
                        Text("₺${NumberFormatUtils.formatCurrency(totalNetSalaries)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.tertiary)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Muhasebe Programı Entegrasyon Formatları",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                    Text(
                        text = "İndirilen Excel (XLSX/CSV) tablosu aşağıdaki standart muhasebe programlarına doğrudan aktarılabilir:",
                        fontSize = 11.5.sp,
                        color = TextSecondarySleek
                    )

                    val programs = listOf("LUCA Muhasebe", "ZİRVE Yazılım", "MİKRO Yazılım", "LOGO Tiger / GO", "DATAFAS / Datasoft")
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        programs.forEach { prog ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(14.dp))
                                Text(prog, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimarySleek)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
