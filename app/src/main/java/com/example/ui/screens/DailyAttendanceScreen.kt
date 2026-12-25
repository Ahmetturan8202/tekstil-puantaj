package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.DailyAttendanceItem
import com.example.data.model.EmployeeEntity
import com.example.data.model.TextileDepartments
import com.example.ui.components.AppCard
import com.example.ui.components.EarlyLeaveDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.LateArrivalDialog
import com.example.ui.components.LeaveOrSickDialog
import com.example.ui.components.OvertimeDialog
import com.example.ui.theme.CardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentPinkBg
import com.example.ui.theme.AccentPinkFg
import com.example.ui.theme.AccentPurpleBg
import com.example.ui.theme.AccentPurpleFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentBorder
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyBg
import com.example.ui.theme.StatusEarlyBorder
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateBorder
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusLeaveBg
import com.example.ui.theme.StatusLeaveBorder
import com.example.ui.theme.StatusLeaveFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.TimeUtils
import com.example.util.TurkishHolidays
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyAttendanceScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val items by viewModel.dailyAttendanceItems.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val settings by viewModel.companySettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDepartmentFilter.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val isForemanMode by viewModel.isForemanMode.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val undoSnapshot by viewModel.lastAttendanceUndo.collectAsStateWithLifecycle()
    val markingProgress by viewModel.dailyMarkingProgress.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedHoliday = remember(selectedDate) { TurkishHolidays.getHoliday(selectedDate) }

    LaunchedEffect(undoSnapshot?.timestampMs) {
        val snap = undoSnapshot ?: return@LaunchedEffect
        val timeoutJob = launch {
            delay(5000L)
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.dismissUndoSnapshot()
        }
        val result = snackbarHostState.showSnackbar(
            message = "${snap.employeeName} yoklaması güncellendi",
            actionLabel = "Geri Al",
            duration = SnackbarDuration.Indefinite
        )
        timeoutJob.cancel()
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoLastAttendanceChange()
        } else {
            viewModel.dismissUndoSnapshot()
        }
    }

    var lateDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }
    var earlyDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }
    var leaveDialogEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var overtimeDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }

    val departments = remember(items) {
        val dynamicDepts = items.map { it.employee.department }.filter { it.isNotBlank() }.distinct()
        val baseDepts = TextileDepartments.ALL
        val combined = (baseDepts + dynamicDepts).distinct()
        listOf("Tümü") + combined
    }

    val statusFilterOptions = listOf(
        "Tümü", "Henüz işaretlenmedi", "İstisnalar", "Gelmedi", "Geç", "Erken", "İzin/Rapor", "Geldi"
    )

    val (markedCount, totalActiveCount) = markingProgress
    val progressFraction = if (totalActiveCount > 0) {
        (markedCount.toFloat() / totalActiveCount.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (totalActiveCount > 0) {
                Surface(
                    color = LocalAppColors.current.surfaceContainerHigh,
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attendance_progress_bar")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$markedCount / $totalActiveCount personel işaretlendi",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.textPrimary
                            )
                            Text(
                                text = "%${(progressFraction * 100).toInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(PillShape),
                            color = LocalAppColors.current.tertiary,
                            trackColor = LocalAppColors.current.surfaceContainer
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .testTag("daily_attendance_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Usta Paneli Üst Bilgi Kartı (Kaydırılabilir Header Item)
        if (isForemanMode) {
            item(key = "foreman_header_card") {
                Surface(
                    color = PrimaryContainerSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("foreman_top_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PrimarySleek,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Engineering,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "👨‍🔧 Atölye Ustası Girişi",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnPrimaryContainerSleek,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = PrimarySleek
                                    ) {
                                        Text(
                                            text = "Sadece Yoklama",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${userAccount?.displayName ?: "Yetkili Usta"} (${userAccount?.email ?: ""})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = TextSecondarySleek,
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
                                onClick = { viewModel.openPortalSelection() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimarySleek),
                                border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("foreman_portal_btn")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Portal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { viewModel.logout() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("foreman_logout_btn")
                            ) {
                                Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Çıkış", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Sleek Top Date Navigation Bar
        item(key = "top_date_bar") {
            Surface(
                color = PrimaryContainerSleek,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.goToPreviousDay() }) {
                            Icon(
                                Icons.Default.ArrowBackIosNew,
                                contentDescription = "Önceki Gün",
                                tint = OnPrimaryContainerSleek,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    viewModel.setSelectedDate(TimeUtils.getTodayDateString())
                                },
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = TimeUtils.formatDateToDisplay(selectedDate),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnPrimaryContainerSleek,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedDate == TimeUtils.getTodayDateString()) "Bugün (Canlı Yoklama)" else "Geçmiş / Planlanan Gün",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimarySleek
                            )
                        }

                        IconButton(onClick = { viewModel.goToNextDay() }) {
                            Icon(
                                Icons.Default.ArrowForwardIos,
                                contentDescription = "Sonraki Gün",
                                tint = OnPrimaryContainerSleek,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (selectedHoliday != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = LocalAppColors.current.accentAmber.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, LocalAppColors.current.accentAmber),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("official_holiday_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Celebration,
                                    contentDescription = "Resmi Tatil",
                                    tint = LocalAppColors.current.accentAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (selectedHoliday.isHalfDay) {
                                            "Resmi Tatil (Arife Yarım Gün): ${selectedHoliday.name}"
                                        } else {
                                            "Resmi Tatil: ${selectedHoliday.name}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LocalAppColors.current.textPrimary
                                    )
                                    Text(
                                        text = "Çalışmayan personel ücretli izinli sayılır; çalışanlara İş Kanunu md.47 kapsamında +${if (selectedHoliday.isHalfDay) "0.5" else "1"} günlük ek ücret uygulanır.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = LocalAppColors.current.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter & Batch Action Section
        item(key = "search_and_filters") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    // Auto-Present Information Pill / Banner
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = StatusPresentBg,
                        border = BorderStroke(1.dp, StatusPresentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StatusPresentFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Otomatik Yoklama Aktif: Tüm personel 'Geldi' kabul edilir. Sadece devamsız, geç kalan veya erken çıkanları işaretleyiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StatusPresentFg,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Personel veya bölüm ara...", style = MaterialTheme.typography.bodyMedium, color = TextSecondarySleek) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextPrimarySleek) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Temizle", tint = TextPrimarySleek)
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Department filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        departments.forEach { dept ->
                            val isSelected = (selectedDept == dept) || (dept == "Tümü" && (selectedDept == null || selectedDept == "Tümü"))
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setDepartmentFilter(if (dept == "Tümü") null else dept) },
                                label = { Text(dept, style = MaterialTheme.typography.labelSmall, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold) },
                                shape = MaterialTheme.shapes.extraSmall,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimarySleek,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceVariantSleek,
                                    labelColor = TextPrimarySleek
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = OutlineSleek
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Status Filter Chips (Tümü, Henüz işaretlenmedi, İstisnalar, Gelmedi, Geç, Erken, İzin/Rapor, Geldi)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        statusFilterOptions.forEach { statusOpt ->
                            val isSelected = statusFilter == statusOpt
                            val chipBg = when {
                                isSelected && statusOpt == "Henüz işaretlenmedi" -> AccentAmber
                                isSelected && statusOpt == "İstisnalar" -> StatusAbsentFg
                                isSelected && statusOpt == "Gelmedi" -> StatusAbsentFg
                                isSelected && statusOpt == "Geç" -> StatusLateFg
                                isSelected && statusOpt == "Erken" -> StatusEarlyFg
                                isSelected && statusOpt == "İzin/Rapor" -> StatusLeaveFg
                                isSelected -> PrimarySleek
                                else -> SurfaceVariantSleek
                            }

                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = chipBg,
                                border = BorderStroke(1.dp, if (isSelected) chipBg else OutlineSleek),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { viewModel.setStatusFilter(statusOpt) }
                                    .testTag("status_filter_$statusOpt")
                            ) {
                                Text(
                                    text = statusOpt,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextPrimarySleek
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Fast Batch Action & Status Counter Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${items.size} Personel Listeleniyor",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )

                        Button(
                            onClick = { viewModel.markAllPresent() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("mark_all_present_btn")
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tümünü Geldi Sıfırla", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.completeDailyAttendanceAndNotify(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalAppColors.current.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = PillShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("complete_and_notify_patron_btn")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yoklamayı Bitir & Patron'a Bildir (FCM)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item(key = "divider") {
            HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Employee Attendance Cards List or Empty State
        if (items.isEmpty()) {
            item(key = "attendance_empty_state") {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    val isUnmarkedFilter = statusFilter == "Henüz işaretlenmedi"
                    EmptyState(
                        icon = if (isUnmarkedFilter) Icons.Default.CheckCircle else Icons.Default.People,
                        title = if (isUnmarkedFilter) "Tüm personel işaretlendi" else "Henüz personel eklenmedi",
                        description = when {
                            isUnmarkedFilter -> "Seçili gün için işaretlenmemiş personel kalmadı."
                            isForemanMode -> "Yoklama alabilmek için atölye yöneticisinin personel listesini eklemesini bekleyin."
                            else -> "Günlük yoklama alabilmek için ilk personelini ekle."
                        },
                        actionLabel = if (!isForemanMode && !isUnmarkedFilter) "İlk personelini ekle" else null,
                        onActionClick = if (!isForemanMode && !isUnmarkedFilter) {
                            { viewModel.setTab(AppNavTab.EMPLOYEES) }
                        } else null
                    )
                }
            }
        } else {
            items(items, key = { it.employee.id }) { item ->
                val haptic = LocalHapticFeedback.current
                val currentItem by rememberUpdatedState(item)
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        when (value) {
                            SwipeToDismissBoxValue.StartToEnd -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.markPresent(currentItem.employee.id)
                                false
                            }
                            SwipeToDismissBoxValue.EndToStart -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.markAbsent(currentItem.employee.id)
                                false
                            }
                            SwipeToDismissBoxValue.Settled -> false
                        }
                    }
                )

                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val dir = dismissState.dismissDirection
                            val isRight = dir == SwipeToDismissBoxValue.StartToEnd
                            val bg = when (dir) {
                                SwipeToDismissBoxValue.StartToEnd -> StatusPresentBg
                                SwipeToDismissBoxValue.EndToStart -> StatusAbsentBg
                                SwipeToDismissBoxValue.Settled -> Color.Transparent
                            }
                            val fg = if (isRight) StatusPresentFg else StatusAbsentFg
                            Surface(
                                shape = CardShape,
                                color = bg,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    horizontalArrangement = if (isRight) Arrangement.Start else Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (dir != SwipeToDismissBoxValue.Settled) {
                                        Icon(
                                            imageVector = if (isRight) Icons.Default.Check else Icons.Default.Close,
                                            contentDescription = null,
                                            tint = fg
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isRight) "Geldi İşaretle" else "Gelmedi İşaretle",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        EmployeeAttendanceCard(
                            item = item,
                            onMarkPresent = { viewModel.markPresent(item.employee.id) },
                            onMarkAbsent = { viewModel.markAbsent(item.employee.id) },
                            onOpenLateDialog = { lateDialogEmployee = item.employee to item.attendance },
                            onOpenEarlyDialog = { earlyDialogEmployee = item.employee to item.attendance },
                            onOpenLeaveDialog = { leaveDialogEmployee = item.employee },
                            onOpenOvertimeDialog = { overtimeDialogEmployee = item.employee to item.attendance },
                            onClear = { item.attendance?.let { viewModel.clearAttendance(it) } }
                        )
                    }
                }
            }
        }

        item(key = "bottom_complete_card") {
            val appColors = LocalAppColors.current
            AppCard(
                shape = CardShape,
                containerColor = appColors.tertiaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Günün Yoklamasını Tamamla",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = appColors.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Tüm personel girişleri tamamlandığında Patron'a anlık bildirim gönderebilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = appColors.onTertiaryContainer.copy(alpha = 0.85f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.completeDailyAttendanceAndNotify(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = appColors.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = PillShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bottom_complete_and_notify_patron_btn")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yoklamayı Bitir & Patron'a Bildir", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    }

    // Dialogs
    lateDialogEmployee?.let { (emp, att) ->
        LateArrivalDialog(
            employee = emp,
            settings = settings,
            currentAttendance = att,
            onDismiss = { lateDialogEmployee = null },
            onConfirm = { arrivalTime, note, otMins ->
                viewModel.markLateArrival(emp.id, arrivalTime, note, otMins)
                lateDialogEmployee = null
            }
        )
    }

    earlyDialogEmployee?.let { (emp, att) ->
        EarlyLeaveDialog(
            employee = emp,
            settings = settings,
            currentAttendance = att,
            onDismiss = { earlyDialogEmployee = null },
            onConfirm = { departureTime, note ->
                viewModel.markEarlyLeave(emp.id, departureTime, note, att?.arrivalTime)
                earlyDialogEmployee = null
            }
        )
    }

    leaveDialogEmployee?.let { emp ->
        LeaveOrSickDialog(
            employee = emp,
            onDismiss = { leaveDialogEmployee = null },
            onConfirm = { status, note ->
                viewModel.markCustomAttendance(
                    employeeId = emp.id,
                    status = status,
                    arrivalTime = null,
                    departureTime = null,
                    overtimeMinutes = 0,
                    note = note
                )
                leaveDialogEmployee = null
            }
        )
    }

    overtimeDialogEmployee?.let { (emp, att) ->
        OvertimeDialog(
            employee = emp,
            currentAttendance = att,
            onDismiss = { overtimeDialogEmployee = null },
            onConfirm = { hours, note ->
                val currentStatus = att?.status ?: AttendanceStatus.PRESENT
                val arrival = att?.arrivalTime ?: settings.shiftStartTime
                val departure = att?.departureTime ?: settings.shiftEndTime
                viewModel.markCustomAttendance(
                    employeeId = emp.id,
                    status = currentStatus,
                    arrivalTime = arrival,
                    departureTime = departure,
                    overtimeMinutes = (hours * 60).toInt(),
                    note = note ?: att?.note
                )
                overtimeDialogEmployee = null
            }
        )
    }
}

@Composable
fun EmployeeAttendanceCard(
    item: DailyAttendanceItem,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit,
    onOpenLateDialog: () -> Unit,
    onOpenEarlyDialog: () -> Unit,
    onOpenLeaveDialog: () -> Unit,
    onOpenOvertimeDialog: () -> Unit,
    onClear: () -> Unit
) {
    val emp = item.employee
    val att = item.attendance

    val appColors = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val cardBgColor = when (att?.status) {
        AttendanceStatus.PRESENT -> appColors.surfaceContainerLow
        AttendanceStatus.ABSENT -> appColors.statusAbsentBg.copy(alpha = 0.35f)
        else -> appColors.surfaceContainerLow
    }

    AppCard(
        shape = CardShape,
        containerColor = cardBgColor,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("employee_card_${emp.id}")
    ) {
        Column {
            // Employee Header & Current Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainerSleek),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emp.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryContainerSleek
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = emp.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "${emp.department} • ${emp.roleTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                // Status Badge or Unmarked Indicator
                if (att != null) {
                    StatusBadge(att)
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = SurfaceVariantSleek,
                        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Bekliyor",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondarySleek
                        )
                    }
                }
            }

            // Attendance details / note if present
            if (att != null) {
                Spacer(modifier = Modifier.height(8.dp))
                AttendanceDetailSnippet(att)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row (Geldi, Gelmedi, Geç Kaldı, Erken Çıktı, İzin, Mesai)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Geldi Button
                val isPresentActive = att?.status == AttendanceStatus.PRESENT
                ActionButton(
                    label = "Geldi",
                    icon = Icons.Default.Check,
                    isActive = isPresentActive,
                    activeColor = StatusPresentFg,
                    activeBg = StatusPresentBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMarkPresent()
                    },
                    modifier = Modifier.weight(1f)
                )

                // Gelmedi Button
                val isAbsentActive = att?.status == AttendanceStatus.ABSENT
                ActionButton(
                    label = "Gelmedi",
                    icon = Icons.Default.Close,
                    isActive = isAbsentActive,
                    activeColor = StatusAbsentFg,
                    activeBg = StatusAbsentBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMarkAbsent()
                    },
                    modifier = Modifier.weight(1f)
                )

                // Geç Kaldı Button
                val isLateActive = att?.status == AttendanceStatus.LATE || att?.status == AttendanceStatus.LATE_AND_EARLY
                ActionButton(
                    label = "Geç",
                    icon = Icons.Default.AccessTime,
                    isActive = isLateActive,
                    activeColor = StatusLateFg,
                    activeBg = StatusLateBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenLateDialog()
                    },
                    modifier = Modifier.weight(0.9f)
                )

                // Erken Çıktı Button
                val isEarlyActive = att?.status == AttendanceStatus.EARLY_LEAVE || att?.status == AttendanceStatus.LATE_AND_EARLY
                ActionButton(
                    label = "Erken",
                    icon = Icons.Default.ExitToApp,
                    isActive = isEarlyActive,
                    activeColor = StatusEarlyFg,
                    activeBg = StatusEarlyBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenEarlyDialog()
                    },
                    modifier = Modifier.weight(0.9f)
                )

                // İzin / Rapor Button
                val isLeaveActive = att?.status in listOf(AttendanceStatus.LEAVE_PAID, AttendanceStatus.LEAVE_UNPAID, AttendanceStatus.SICK_REPORT)
                ActionButton(
                    label = "İzin",
                    icon = Icons.Default.EditNote,
                    isActive = isLeaveActive,
                    activeColor = StatusLeaveFg,
                    activeBg = StatusLeaveBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenLeaveDialog()
                    },
                    modifier = Modifier.weight(0.85f)
                )

                // Fazla Mesai Button
                val hasOvertime = (att?.overtimeMinutes ?: 0) > 0
                ActionButton(
                    label = "Mesai",
                    icon = Icons.Default.Bolt,
                    isActive = hasOvertime,
                    activeColor = AccentPinkFg,
                    activeBg = AccentPinkBg,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenOvertimeDialog()
                    },
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(att: AttendanceEntity) {
    val (bgColor, fgColor, text) = when {
        !att.isExplicitlyMarked -> Triple(SurfaceVariantSleek, TextSecondarySleek, "İŞARETLENMEDİ")
        else -> when (att.status) {
            AttendanceStatus.PRESENT -> Triple(StatusPresentBg, StatusPresentFg, "GELDİ")
            AttendanceStatus.ABSENT -> Triple(StatusAbsentBg, StatusAbsentFg, "GELMEDİ")
            AttendanceStatus.LATE -> Triple(StatusLateBg, StatusLateFg, "GEÇ GELDİ (+${att.lateMinutes} dk)")
            AttendanceStatus.EARLY_LEAVE -> Triple(StatusEarlyBg, StatusEarlyFg, "ERKEN ÇIKTI (-${att.earlyMinutes} dk)")
            AttendanceStatus.LATE_AND_EARLY -> Triple(StatusLateBg, StatusLateFg, "GEÇ & ERKEN")
            AttendanceStatus.LEAVE_PAID -> Triple(StatusLeaveBg, StatusLeaveFg, "ÜCRETLİ İZİN")
            AttendanceStatus.LEAVE_UNPAID -> Triple(StatusAbsentBg, StatusAbsentFg, "ÜCRETSİZ İZİN")
            AttendanceStatus.SICK_REPORT -> Triple(StatusLeaveBg, StatusLeaveFg, "RAPORLU")
        }
    }

    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fgColor
        )
    }
}

@Composable
private fun AttendanceDetailSnippet(att: AttendanceEntity) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = SurfaceVariantSleek,
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!att.arrivalTime.isNullOrBlank()) {
                        Text("Giriş: ${att.arrivalTime}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                    }
                    if (!att.departureTime.isNullOrBlank()) {
                        Text("Çıkış: ${att.departureTime}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                    }
                    if (att.overtimeMinutes > 0) {
                        Text("⚡ Mesai: +${TimeUtils.formatMinutesToHours(att.overtimeMinutes)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimarySleek)
                    }
                }
                if (!att.note.isNullOrBlank()) {
                    Text("Not: ${att.note}", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (isActive) activeBg else appColors.surfaceContainerHigh,
        border = if (isActive) BorderStroke(1.5.dp, activeColor) else null,
        modifier = modifier.height(52.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isActive) activeColor else appColors.textSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) activeColor else appColors.textSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
