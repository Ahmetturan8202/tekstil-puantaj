package com.example.ui.screens

import com.example.ui.components.CommunicationShortcuts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.ui.components.AppSearchField
import com.example.ui.components.ChoiceChipRow
import com.example.ui.components.EarlyLeaveDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.InfoStrip
import com.example.ui.components.InitialAvatar
import com.example.ui.components.LateArrivalDialog
import com.example.ui.components.LeaveOrSickDialog
import com.example.ui.components.OvertimeDialog
import com.example.ui.components.PeriodSwitcher
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardShape
import com.example.ui.theme.LocalAppColors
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
    val c = LocalAppColors.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val selectedHoliday = remember(selectedDate) { TurkishHolidays.getHoliday(selectedDate) }
    val isToday = selectedDate == TimeUtils.getTodayDateString()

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
        if (result == SnackbarResult.ActionPerformed) viewModel.undoLastAttendanceChange() else viewModel.dismissUndoSnapshot()
    }

    var lateDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }
    var earlyDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }
    var leaveDialogEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var overtimeDialogEmployee by remember { mutableStateOf<Pair<EmployeeEntity, AttendanceEntity?>?>(null) }

    val departments = remember(items) {
        val dynamicDepts = items.map { it.employee.department }.filter { it.isNotBlank() }.distinct()
        listOf("Tümü") + (TextileDepartments.ALL + dynamicDepts).distinct()
    }
    val statusFilterOptions = listOf("Tümü", "Henüz işaretlenmedi", "İstisnalar", "Gelmedi", "Geç", "Erken", "İzin/Rapor", "Geldi")

    val (markedCount, totalActiveCount) = markingProgress
    val progressFraction = if (totalActiveCount > 0) (markedCount.toFloat() / totalActiveCount).coerceIn(0f, 1f) else 0f

    val completeAttendance: () -> Unit = {
        viewModel.completeDailyAttendanceAndNotify(context) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Yoklama tamamlandı olarak kaydedildi ($markedCount/$totalActiveCount işaretli)",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (totalActiveCount > 0) {
                // Tek yerde: ilerleme + bitir butonu
                Surface(
                    color = c.surfaceContainerHigh,
                    shape = RoundedCornerShape(30.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).testTag("attendance_progress_bar")
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    "$markedCount / $totalActiveCount işaretlendi",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.textPrimary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = c.primary,
                                    trackColor = c.surfaceContainerHigh,
                                    strokeCap = StrokeCap.Round,
                                    gapSize = 0.dp,
                                    drawStopIndicator = {}
                                )
                            }
                            Button(
                                onClick = completeAttendance,
                                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 52.dp).testTag("complete_and_notify_patron_btn")
                            ) {
                                Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Yoklamayı Bitir", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("daily_attendance_screen"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (isForemanMode) {
                item(key = "foreman_header_card") {
                    Surface(
                        color = Color.Transparent,
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.heroSurface, c.heroSurfaceEnd)), CardShape)
                            .testTag("foreman_top_bar")
                    ) {
                        Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Engineering, null, tint = c.onHeroSurface, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Usta girişi · sadece yoklama", style = MaterialTheme.typography.labelLarge, color = c.onHeroSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    userAccount?.displayName ?: "Yetkili usta",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onHeroSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(onClick = { viewModel.openPortalSelection() }, modifier = Modifier.testTag("foreman_portal_btn")) {
                                Icon(Icons.Default.SwapHoriz, null, modifier = Modifier.size(16.dp), tint = c.onHeroSurface)
                                Spacer(Modifier.width(4.dp))
                                Text("Portal", color = c.onHeroSurface)
                            }
                            TextButton(onClick = { viewModel.logout() }, modifier = Modifier.testTag("foreman_logout_btn")) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, modifier = Modifier.size(16.dp), tint = c.energy)
                                Spacer(Modifier.width(4.dp))
                                Text("Çıkış", color = c.energy)
                            }
                        }
                    }
                }
            }

            if (isForemanMode) {
                item(key = "foreman_communication") {
                    CommunicationShortcuts(viewModel = viewModel, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                }
                item(key = "foreman_alerts") {
                    com.example.ui.components.WorkforceAlertsCard(
                        title = "Dikkat edilecekler",
                        audience = com.example.ui.components.AlertAudience.USTA,
                        loadEmployees = { viewModel.loadActiveEmployees() },
                        loadAttendance = { f, t -> viewModel.loadAttendanceBetween(f, t) },
                        refreshKey = "$selectedDate-$markingProgress",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            item(key = "header") {
                ScreenHeader(title = "Yoklama", subtitle = settings.companyName, help = "Burada her gün kimin işe geldiğini işaretlersiniz.\n\n• Herkes geldiyse \"Tümünü Geldi yap\" düğmesine basın.\n• Gelmeyen, geç kalan veya izinli olan kişinin kartına dokunup durumunu seçin.\n• \"Dünkü gibi doldur\" son yoklamayı bugüne taşır: izinli, raporlu ve gelmeyenler aynen kalır, diğerleri Geldi olur.\n• Bitince \"Yoklamayı Bitir\" deyin.\n\nBu bilgiler maaş hesabında otomatik kullanılır.")
            }

            item(key = "top_date_bar") {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PeriodSwitcher(
                        label = TimeUtils.formatDateToDisplay(selectedDate),
                        caption = if (isToday) "Bugün · canlı yoklama" else "Bugüne dönmek için dokun",
                        onPrevious = { viewModel.goToPreviousDay() },
                        onNext = { viewModel.goToNextDay() },
                        onLabelClick = { viewModel.setSelectedDate(TimeUtils.getTodayDateString()) },
                        previousDescription = "Önceki Gün",
                        nextDescription = "Sonraki Gün"
                    )
                    if (selectedHoliday != null) {
                        InfoStrip(
                            text = (if (selectedHoliday.isHalfDay) "Resmi tatil (arife, yarım gün): " else "Resmi tatil: ") + selectedHoliday.name +
                                ". Çalışanlara İş K. md.47 gereği +${if (selectedHoliday.isHalfDay) "0,5" else "1"} gün ek ücret uygulanır.",
                            icon = Icons.Default.Celebration,
                            fg = c.statusLateFg,
                            bg = c.statusLateBg,
                            modifier = Modifier.testTag("official_holiday_banner")
                        )
                    }
                    InfoStrip(
                        text = "İşaretlenmeyen personel varsayılan olarak \"Geldi\" sayılır. Sadece istisnaları işaretleyin.",
                        icon = Icons.Default.Info,
                        fg = c.onInfoContainer,
                        bg = c.infoContainer
                    )
                    AppSearchField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = "Personel veya bölüm ara"
                    )
                }
            }

            item(key = "search_and_filters") {
                Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChipRow(
                        options = departments,
                        selected = selectedDept ?: "Tümü",
                        onSelect = { dept -> viewModel.setDepartmentFilter(if (dept == "Tümü") null else dept) }
                    )
                    ChoiceChipRow(
                        options = statusFilterOptions,
                        selected = statusFilter,
                        onSelect = { viewModel.setStatusFilter(it) },
                        testTagPrefix = "status_filter_"
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${items.size} personel",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.markAllPresent() }, modifier = Modifier.testTag("mark_all_present_btn")) {
                            Icon(Icons.Default.DoneAll, null, modifier = Modifier.size(16.dp), tint = c.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Tümünü Geldi yap", color = c.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    val fillContext = LocalContext.current
                    Surface(
                        onClick = {
                            viewModel.fillLikePreviousDay { copied, fromDate ->
                                val msg = when {
                                    fromDate == null -> "Son 7 günde alınmış yoklama bulunamadı"
                                    copied == 0 -> "Herkes zaten işaretli, değişiklik yapılmadı"
                                    else -> "$copied kişi ${TimeUtils.formatDateToShortDisplay(fromDate)} gününe göre işaretlendi"
                                }
                                android.widget.Toast.makeText(fillContext, msg, android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = c.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("fill_like_previous_day_btn")
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, null, modifier = Modifier.size(18.dp), tint = c.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Dünkü gibi doldur", color = c.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("İzinli, raporlu ve gelmeyenler aynen taşınır; diğerleri Geldi olur", color = c.textSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item(key = "attendance_empty_state") {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        val isUnmarkedFilter = statusFilter == "Henüz işaretlenmedi"
                        EmptyState(
                            icon = if (isUnmarkedFilter) Icons.Default.CheckCircle else Icons.Default.People,
                            title = if (isUnmarkedFilter) "Tüm personel işaretlendi" else "Listede personel yok",
                            description = when {
                                isUnmarkedFilter -> "Seçili gün için işaretlenmemiş personel kalmadı."
                                isForemanMode -> "Yoklama alabilmek için atölye yöneticisinin personel listesini eklemesini bekleyin."
                                else -> "Filtreleri temizleyin veya ilk personelinizi ekleyin."
                            },
                            actionLabel = if (!isForemanMode && !isUnmarkedFilter) "Personel ekle" else null,
                            onActionClick = if (!isForemanMode && !isUnmarkedFilter) { { viewModel.setTab(AppNavTab.EMPLOYEES) } } else null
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
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                val dir = dismissState.dismissDirection
                                val isRight = dir == SwipeToDismissBoxValue.StartToEnd
                                val bg = when (dir) {
                                    SwipeToDismissBoxValue.StartToEnd -> c.statusPresentBg
                                    SwipeToDismissBoxValue.EndToStart -> c.statusAbsentBg
                                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                                }
                                val fg = if (isRight) c.statusPresentFg else c.statusAbsentFg
                                Surface(shape = CardShape, color = bg, modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        Modifier.fillMaxSize().padding(horizontal = 20.dp),
                                        horizontalArrangement = if (isRight) Arrangement.Start else Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (dir != SwipeToDismissBoxValue.Settled) {
                                            Icon(if (isRight) Icons.Default.Check else Icons.Default.Close, null, tint = fg)
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (isRight) "Geldi" else "Gelmedi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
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
                item(key = "swipe_hint") {
                    Text(
                        "İpucu: kartı sağa kaydır = Geldi, sola kaydır = Gelmedi",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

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
    val c = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    fun tap(action: () -> Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        action()
    }

    AppCard(
        containerColor = if (att != null && att.status == AttendanceStatus.ABSENT && att.isExplicitlyMarked) c.statusAbsentBg.copy(alpha = 0.55f) else c.surfaceContainer,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
        modifier = Modifier.fillMaxWidth().testTag("employee_card_${emp.id}")
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            InitialAvatar(name = emp.fullName, size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(emp.fullName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${emp.department} · ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            StatusBadge(att)
        }

        if (att != null && att.isExplicitlyMarked) {
            AttendanceDetailSnippet(att)
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val marked = att?.isExplicitlyMarked == true
            ActionButton("Geldi", Icons.Default.Check, marked && att?.status == AttendanceStatus.PRESENT, c.statusPresentFg, c.statusPresentBg, { tap(onMarkPresent) }, Modifier.weight(1f))
            ActionButton("Gelmedi", Icons.Default.Close, marked && att?.status == AttendanceStatus.ABSENT, c.statusAbsentFg, c.statusAbsentBg, { tap(onMarkAbsent) }, Modifier.weight(1f))
            ActionButton("Geç", Icons.Default.AccessTime, att?.status == AttendanceStatus.LATE || att?.status == AttendanceStatus.LATE_AND_EARLY, c.statusLateFg, c.statusLateBg, { tap(onOpenLateDialog) }, Modifier.weight(1f))
            ActionButton("Erken", Icons.AutoMirrored.Filled.ExitToApp, att?.status == AttendanceStatus.EARLY_LEAVE || att?.status == AttendanceStatus.LATE_AND_EARLY, c.statusEarlyFg, c.statusEarlyBg, { tap(onOpenEarlyDialog) }, Modifier.weight(1f))
            ActionButton("İzin", Icons.Default.EditNote, att?.status in listOf(AttendanceStatus.LEAVE_PAID, AttendanceStatus.LEAVE_UNPAID, AttendanceStatus.SICK_REPORT), c.statusLeaveFg, c.statusLeaveBg, { tap(onOpenLeaveDialog) }, Modifier.weight(1f))
            ActionButton("Mesai", Icons.Default.Bolt, (att?.overtimeMinutes ?: 0) > 0, c.statusOvertimeFg, c.statusOvertimeBg, { tap(onOpenOvertimeDialog) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatusBadge(att: AttendanceEntity?) {
    val c = LocalAppColors.current
    // İşaretlenmemiş kayıt "varsayılan geldi" olarak gösterilir; böylece bilgi şeridiyle çelişmez
    val (bg, fg, text) = when {
        att == null || !att.isExplicitlyMarked -> Triple(c.surfaceContainer, c.textSecondary, "Varsayılan: geldi")
        else -> when (att.status) {
            AttendanceStatus.PRESENT -> Triple(c.statusPresentBg, c.statusPresentFg, "Geldi")
            AttendanceStatus.ABSENT -> Triple(c.statusAbsentBg, c.statusAbsentFg, "Gelmedi")
            AttendanceStatus.LATE -> Triple(c.statusLateBg, c.statusLateFg, "Geç +${att.lateMinutes} dk")
            AttendanceStatus.EARLY_LEAVE -> Triple(c.statusEarlyBg, c.statusEarlyFg, "Erken −${att.earlyMinutes} dk")
            AttendanceStatus.LATE_AND_EARLY -> Triple(c.statusLateBg, c.statusLateFg, "Geç & erken")
            AttendanceStatus.LEAVE_PAID -> Triple(c.statusLeaveBg, c.statusLeaveFg, "Ücretli izin")
            AttendanceStatus.LEAVE_UNPAID -> Triple(c.statusAbsentBg, c.statusAbsentFg, "Ücretsiz izin")
            AttendanceStatus.SICK_REPORT -> Triple(c.statusLeaveBg, c.statusLeaveFg, "Raporlu")
        }
    }
    StatusPill(label = text, fgColor = fg, bgColor = bg)
}

@Composable
private fun AttendanceDetailSnippet(att: AttendanceEntity) {
    val c = LocalAppColors.current
    val parts = buildList {
        if (!att.arrivalTime.isNullOrBlank()) add("Giriş ${att.arrivalTime}")
        if (!att.departureTime.isNullOrBlank()) add("Çıkış ${att.departureTime}")
        if (att.overtimeMinutes > 0) add("Mesai +${TimeUtils.formatMinutesToHours(att.overtimeMinutes)}")
    }
    if (parts.isEmpty() && att.note.isNullOrBlank()) return
    Column(Modifier.fillMaxWidth().padding(start = 52.dp, top = 6.dp)) {
        if (parts.isNotEmpty()) {
            Text(parts.joinToString("  ·  "), style = MaterialTheme.typography.labelMedium, color = c.textPrimary)
        }
        if (!att.note.isNullOrBlank()) {
            Text("Not: ${att.note}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isActive) activeColor else c.surfaceContainerHigh,
        modifier = modifier.height(60.dp)
    ) {
        Column(
            Modifier.padding(vertical = 6.dp, horizontal = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (isActive) activeBg else c.textSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(3.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp,
                letterSpacing = 0.sp,
                color = if (isActive) activeBg else c.textSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
