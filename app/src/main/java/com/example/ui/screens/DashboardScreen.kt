package com.example.ui.screens

import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Call
import com.example.ui.components.CommunicationShortcuts
import android.app.Activity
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmployeeEntity
import com.example.ui.components.AppCard
import com.example.ui.components.HeroSurface
import com.example.ui.components.InitialAvatar
import com.example.ui.theme.PillShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.sp
import com.example.ui.components.DayOfWeekAbsenteeismChart
import com.example.ui.components.DepartmentAttendanceBar
import com.example.ui.components.EmptyState
import com.example.ui.components.HeaderIconButton
import com.example.ui.components.KeyValueRow
import com.example.ui.components.KpiTile
import com.example.ui.components.MonthlyAttendanceTrendChart
import com.example.ui.components.NotificationCenterDialog
import com.example.ui.components.ReferralDialog
import com.example.ui.components.SalaryPaymentStatusCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerCardSkeleton
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardShape
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.NumberFormatUtils
import com.example.util.TimeUtils
import java.util.Calendar
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val settings by viewModel.companySettings.collectAsStateWithLifecycle()
    val batchesWithProgress by viewModel.batchesWithProgress.collectAsStateWithLifecycle()
    val financialSummary by viewModel.monthlyFinancialSummary.collectAsStateWithLifecycle()
    val referralProfile by viewModel.referralProfile.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val patronNotifications by viewModel.patronNotifications.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isCheckingUser by viewModel.isCheckingUserInFirestore.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncingAllData.collectAsStateWithLifecycle()
    val dailyProgress by viewModel.dailyMarkingProgress.collectAsStateWithLifecycle()
    val monthlySummaries by viewModel.monthlySummaries.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val abonelikDurumu by viewModel.abonelikDurumu.collectAsStateWithLifecycle()
    val isLoadingData = isCheckingUser || isSyncing
    var showReferralDialog by remember { mutableStateOf(false) }
    var showNotificationCenter by remember { mutableStateOf(false) }
    var showStats by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val absentToday by viewModel.absentOnSelectedDate.collectAsStateWithLifecycle()
    var showMachines by remember { mutableStateOf(false) }
    var showLogbook by remember { mutableStateOf(false) }
    var showPieceCost by remember { mutableStateOf(false) }
    var showJobMarket by remember { mutableStateOf(false) }
    // Firmanın onayladığı ilanlar Fason listesine kendiliğinden eklenir
    com.example.ui.components.AcceptedJobsImporter { r ->
        val today = java.time.LocalDate.now().toString()
        viewModel.addOrUpdateBatch(
            com.example.data.model.JobBatchEntity(
                batchCode = "ILN-" + r.listingId.take(5).uppercase(),
                clientName = r.firmName,
                itemName = r.listingTitle,
                targetQuantity = r.quantity,
                unitPrice = r.offerPrice,
                startDate = today,
                deadlineDate = r.deadline.ifBlank { today },
                note = "İş ilanları üzerinden alındı"
            )
        )
    }
    var toolsVersion by remember { mutableStateOf(0) }
    val monthLabel = remember(selectedYearMonth) {
        runCatching {
            java.time.YearMonth.parse(selectedYearMonth)
                .format(java.time.format.DateTimeFormatter.ofPattern("LLLL", Locale("tr", "TR")))
                .replaceFirstChar { it.titlecase(Locale("tr", "TR")) }
        }.getOrDefault("Bu ay")
    }

    // Personel uyarıları: üst üste gelmeyenler ve yaklaşan iş yıldönümleri (izin hakkı)
    val peopleAlerts by androidx.compose.runtime.produceState<List<com.example.ui.components.WorkforceAlert>>(emptyList(), dailyProgress, selectedDate) {
        value = runCatching {
            com.example.ui.components.buildWorkforceAlerts(
                employees = viewModel.loadActiveEmployees(),
                loadAttendance = { from, to -> viewModel.loadAttendanceBetween(from, to) },
                audience = com.example.ui.components.AlertAudience.PATRON
            )
        }.getOrDefault(emptyList())
    }

    val now = System.currentTimeMillis()
    val isSubscriptionActive = isPremiumUser || (abonelikDurumu == "Premium") || (userAccount?.isSubscriptionValid(now) == true)

    val c = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val trLocale = remember { Locale("tr", "TR") }
    val greetingText = remember {
        val hour = Calendar.getInstance(trLocale).get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Günaydın"
            in 12..17 -> "İyi günler"
            else -> "İyi akşamlar"
        }
    }
    val operatorFirstName = remember(userAccount) {
        val raw = userAccount?.displayName?.trim().orEmpty()
        if (raw.isNotBlank()) raw.substringBefore(" ") else "Patron"
    }
    val isToday = selectedDate == TimeUtils.getTodayDateString()
    fun go(tab: AppNavTab) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.setTab(tab)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------------------------------------------------------------- Başlık
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, start = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialAvatar(name = userAccount?.displayName?.ifBlank { operatorFirstName } ?: operatorFirstName, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = greetingText + " · " + remember {
                            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("d MMMM EEEE", trLocale))
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = operatorFirstName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HeaderIconButton(
                    icon = Icons.Default.Notifications,
                    contentDescription = if (unreadNotificationCount > 0) "Bildirim Merkezi, $unreadNotificationCount okunmamış" else "Bildirim Merkezi",
                    badge = unreadNotificationCount > 0,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showNotificationCenter = true
                    },
                    label = "Bildirim",
                    modifier = Modifier.testTag("dashboard_notification_bell_btn")
                )
            }
        }

        // ---------------------------------------------------------------- Bugün kartı (tarih + yoklama ilerlemesi)
        item(key = "today_hero") {
            val (markedToday, totalActive) = dailyProgress
            val progress = if (totalActive > 0) markedToday.toFloat() / totalActive else 0f
            HeroSurface(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                // Üst satır: firma + tarih kapsülü
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        settings.companyName,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onHeroMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(shape = PillShape, color = Color.White.copy(alpha = 0.16f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 2.dp)) {
                            IconButton(onClick = { viewModel.goToPreviousDay() }, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Önceki Gün", tint = c.onHeroSurface, modifier = Modifier.size(20.dp))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    TimeUtils.formatDateToDisplay(selectedDate).substringBeforeLast(","),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.onHeroSurface,
                                    maxLines = 1
                                )
                                Text(
                                    if (isToday) "Bugün" else "Seçili gün",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onHeroMuted
                                )
                            }
                            IconButton(onClick = { viewModel.goToNextDay() }, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Sonraki Gün", tint = c.onHeroSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                if (!isToday) {
                    TextButton(
                        onClick = { viewModel.setSelectedDate(TimeUtils.getTodayDateString()) },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Bugüne dön", color = c.energy, style = MaterialTheme.typography.labelLarge) }
                }

                Spacer(Modifier.height(18.dp))
                Text(if (isToday) "Bugün işe gelen" else "O gün işe gelen", style = MaterialTheme.typography.titleSmall, color = c.onHeroMuted)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${stats.presentCount}",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp, lineHeight = 66.sp),
                        color = c.onHeroSurface
                    )
                    Text(
                        " / ${stats.totalEmployees}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.onHeroMuted,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(shape = PillShape, color = c.energy, modifier = Modifier.padding(bottom = 12.dp)) {
                        Text(
                            "%${stats.attendanceRate.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = c.onEnergy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(PillShape),
                    color = c.energy,
                    trackColor = Color.White.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (totalActive == 0) "Henüz aktif personel yok"
                    else if (markedToday >= totalActive) "Yoklama tamamlandı"
                    else "İşaretlenen $markedToday / $totalActive · ${totalActive - markedToday} kişi henüz işaretlenmedi (şimdilik \"geldi\" sayılıyor)",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onHeroMuted
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { go(AppNavTab.DAILY_ATTENDANCE) },
                    colors = ButtonDefaults.buttonColors(containerColor = c.energy, contentColor = c.onEnergy),
                    shape = PillShape,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("start_attendance_btn")
                ) {
                    Icon(Icons.Default.AssignmentTurnedIn, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (markedToday >= totalActive && totalActive > 0) "Yoklamayı düzenle" else "Yoklama al", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeroChip("Mesai ${settings.shiftStartTime}–${settings.shiftEndTime}")
                    HeroChip("Öğle arası ${settings.lunchBreakMinutes} dk")
                }
                if (totalActive > 0) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            val dateText = TimeUtils.formatDateToDisplay(selectedDate).substringBeforeLast(",")
                            val text = buildString {
                                append("${settings.companyName} - $dateText yoklama\n")
                                append("Gelen: ${stats.presentCount} / ${stats.totalEmployees} kişi\n")
                                if (stats.lateCount > 0) append("Geç kalan: ${stats.lateCount} kişi\n")
                                if (stats.onLeaveCount > 0) append("İzinli: ${stats.onLeaveCount} kişi\n")
                                if (absentToday.isNotEmpty()) append("Gelmeyenler: ${absentToday.joinToString(", ") { it.fullName }}\n")
                            }
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, text.trim())
                            }
                            runCatching { context.startActivity(android.content.Intent.createChooser(send, "Özeti paylaş")) }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("dashboard_share_summary_btn")
                    ) {
                        Icon(Icons.Default.Share, null, tint = c.onHeroSurface, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Günün özetini paylaş (WhatsApp vb.)", color = c.onHeroSurface, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ---------------------------------------------------------------- Ne yapmak istiyorsunuz?
        item(key = "main_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ne yapmak istiyorsunuz?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.textPrimary, modifier = Modifier.padding(start = 4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigAction("Personel", "İşçi ekle, bilgilerini düzenle", Icons.Default.People, c.infoContainer, c.onInfoContainer, Modifier.weight(1f).testTag("home_action_employees")) { go(AppNavTab.EMPLOYEES) }
                    BigAction("Maaşlar", "Maaşı hesapla, ödendi işaretle", Icons.Default.Payments, c.secondaryContainer, c.onSecondaryContainer, Modifier.weight(1f).testTag("home_action_salary")) { go(AppNavTab.SALARY_REPORT) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigAction("Aylık çizelge", "Kim ayda kaç gün geldi (puantaj)", Icons.Default.CalendarMonth, c.primaryContainer, c.onPrimaryContainer, Modifier.weight(1f).testTag("home_action_puantaj")) { go(AppNavTab.MONTHLY_PUANTAJ) }
                    BigAction("Fason ve gider", "Gelen işler, gelir ve giderler", Icons.Default.Factory, c.tertiaryContainer, c.onTertiaryContainer, Modifier.weight(1f).testTag("home_action_batch")) { go(AppNavTab.BATCH_PRODUCTION) }
                }
                // İş ilanları: firmaların diktirmek istediği işler
                Surface(
                    onClick = { showJobMarket = true },
                    shape = RoundedCornerShape(18.dp),
                    color = c.primaryContainer,
                    modifier = Modifier.fillMaxWidth().testTag("dashboard_job_market_button")
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(c.primary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Storefront, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("İş ilanları", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onPrimaryContainer)
                            Text("Firmaların diktireceği işleri gör, yeni parti al", style = MaterialTheme.typography.bodySmall, color = c.onPrimaryContainer.copy(alpha = 0.8f))
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.onPrimaryContainer)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction("Makine bakımı", Icons.Default.Build, Modifier.weight(1f).testTag("dashboard_machines_button")) { showMachines = true }
                    SmallAction("Atölye defteri", Icons.Default.Book, Modifier.weight(1f).testTag("dashboard_logbook_button")) { showLogbook = true }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction("Ay sonu özetini paylaş", Icons.Default.Share, Modifier.weight(1f).testTag("dashboard_month_summary_button")) {
                        com.example.ui.components.shareText(
                            context,
                            com.example.ui.components.buildMonthEndSummary(settings.companyName, "$monthLabel ${selectedYearMonth.take(4)}", monthlySummaries),
                            "Ay sonu özetini paylaş"
                        )
                    }
                    SmallAction("Parça maliyeti", Icons.Default.Calculate, Modifier.weight(1f).testTag("dashboard_piece_cost_button")) { showPieceCost = true }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction("Nasıl kullanılır?", Icons.Default.HelpOutline, Modifier.weight(1f).testTag("dashboard_tutorial_button")) { viewModel.startOnboardingTutorial() }
                    SmallAction("Ayarlar", Icons.Default.Settings, Modifier.weight(1f).testTag("dashboard_settings_button")) { go(AppNavTab.SETTINGS) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction("Giriş türünü değiştir", Icons.Default.SwapHoriz, Modifier.weight(1f).testTag("dashboard_portal_button")) { viewModel.openPortalSelection() }
                    SmallAction("Davet et, kazan", Icons.Default.CardGiftcard, Modifier.weight(1f).testTag("dashboard_referral_campaign_button")) { showReferralDialog = true }
                }
            }
        }        // ---------------------------------------------------------------- İletişim
        item(key = "communication") {
            CommunicationShortcuts(viewModel = viewModel)
        }
        // ---------------------------------------------------------------- Maaş günü hatırlatması
        item(key = "salary_reminder") {
            val calendar = remember { Calendar.getInstance(trLocale) }
            val currentDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
            val maxDayInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            val isTodaySalaryDay = settings.salaryPaymentReminderEnabled &&
                (currentDayOfMonth == settings.salaryPaymentDay || (settings.salaryPaymentDay > maxDayInMonth && currentDayOfMonth == maxDayInMonth))
            val isTomorrowSalaryDay = settings.salaryPaymentReminderEnabled && !isTodaySalaryDay && (
                (currentDayOfMonth + 1 == settings.salaryPaymentDay) ||
                    (currentDayOfMonth == maxDayInMonth && settings.salaryPaymentDay == 1)
                )
            if (isTodaySalaryDay) {
                AlertCard(
                    icon = Icons.Default.Warning,
                    title = "Bugün maaş ödeme günü",
                    body = "Ayın ${settings.salaryPaymentDay}'i. Hakedişleri kontrol edip ödemeleri tamamlayabilirsiniz.",
                    fg = c.statusAbsentFg,
                    bg = c.statusAbsentBg,
                    primaryLabel = "Maaşları İncele / Öde",
                    onPrimary = { go(AppNavTab.SALARY_REPORT) },
                    secondaryLabel = "Giderler",
                    onSecondary = { go(AppNavTab.BATCH_PRODUCTION) }
                )
            } else if (isTomorrowSalaryDay) {
                AlertCard(
                    icon = Icons.Default.AccessTime,
                    title = "Yarın maaş ödeme günü",
                    body = "Ayın ${settings.salaryPaymentDay}'i ödeme yapılacak. Puantaj ve kesintileri önceden kontrol edin.",
                    fg = c.statusLateFg,
                    bg = c.statusLateBg,
                    primaryLabel = "Puantaj & Bordro Kontrolü",
                    onPrimary = { go(AppNavTab.SALARY_REPORT) }
                )
            }
        }

        if (absentToday.isNotEmpty()) {
            item(key = "absent_today") {
                AbsentTodayCard(absentToday, isToday) { phone ->
                    runCatching {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:$phone")))
                    }
                }
            }
        }

        if (isLoadingData) {
            item(key = "dashboard_loading_shimmer") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerCardSkeleton(height = 96.dp)
                    ShimmerCardSkeleton(height = 120.dp)
                }
            }
        }

        // ---------------------------------------------------------------- Bugün yapılacaklar
        item(key = "dashboard_todo_card") {
            val (markedToday, totalActive) = dailyProgress
            val unmarkedToday = (totalActive - markedToday).coerceAtLeast(0)
            val cal = remember { Calendar.getInstance(trLocale) }
            val currentDay = cal.get(Calendar.DAY_OF_MONTH)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val targetPayDay = settings.salaryPaymentDay.coerceIn(1, maxDay)
            val daysUntilSalary = if (targetPayDay >= currentDay) targetPayDay - currentDay
            else (maxDay - currentDay) + settings.salaryPaymentDay.coerceIn(1, 31)
            val unpaidCount = remember(monthlySummaries) { monthlySummaries.count { !it.isSalaryPaid } }
            val advanceEmpCount = remember(monthlySummaries) { monthlySummaries.count { it.salaryCalculation.advancesDeduction > 0.0 } }
            val totalAdvances = remember(monthlySummaries) { monthlySummaries.sumOf { it.salaryCalculation.advancesDeduction } }
            val dueBatches = remember(batchesWithProgress) {
                val today = java.time.LocalDate.now()
                batchesWithProgress.mapNotNull { bw ->
                    val b = bw.batch
                    if (b.status != "ACTIVE") return@mapNotNull null
                    val produced = bw.outputs.sumOf { it.quantity }
                    if (b.targetQuantity > 0 && produced >= b.targetQuantity) return@mapNotNull null
                    val deadline = runCatching { java.time.LocalDate.parse(b.deadlineDate) }.getOrNull() ?: return@mapNotNull null
                    val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, deadline).toInt()
                    if (daysLeft > 3) null else Triple(b, daysLeft, b.targetQuantity - produced)
                }.sortedBy { it.second }
            }

            val dueMachines = remember(toolsVersion, dailyProgress) { com.example.util.MachineStore.due(context) }

            if (totalActive > 0) {
                AppCard(modifier = Modifier.fillMaxWidth().testTag("dashboard_todo_card"), contentPadding = PaddingValues(0.dp)) {
                    Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Checklist, null, tint = c.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Bugün yapılacaklar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                    }
                    val hasTodo = unmarkedToday > 0 || (settings.salaryPaymentReminderEnabled && daysUntilSalary in 0..3) || unpaidCount > 0 || totalAdvances > 0.0 || dueBatches.isNotEmpty() || peopleAlerts.isNotEmpty() || dueMachines.isNotEmpty()
                    if (!hasTodo) {
                        Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = c.statusPresentFg, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Bekleyen yoklama veya maaş işlemi yok.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    } else {
                        if (unmarkedToday > 0) {
                            TodoRow("$unmarkedToday personelin bugünkü yoklaması işaretlenmedi", "Yoklama", c.statusLateFg) { go(AppNavTab.DAILY_ATTENDANCE) }
                        }
                        if (settings.salaryPaymentReminderEnabled && daysUntilSalary in 0..3) {
                            val msg = if (daysUntilSalary == 0) "Bugün maaş ödeme günü (ayın ${settings.salaryPaymentDay}'i)"
                            else "Maaş gününe $daysUntilSalary gün kaldı (ayın ${settings.salaryPaymentDay}'i)"
                            TodoRow(msg, "Bordro", c.statusAbsentFg) { go(AppNavTab.SALARY_REPORT) }
                        }
                        dueBatches.take(3).forEach { (b, daysLeft, remaining) ->
                            val who = listOf(b.clientName, b.itemName).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { b.batchCode }
                            val left = if (b.targetQuantity > 0) ", ${String.format(trLocale, "%,d", remaining)} adet kaldı" else ""
                            val msg = when {
                                daysLeft < 0 -> "$who: teslim günü ${-daysLeft} gün geçti$left"
                                daysLeft == 0 -> "$who: teslim günü bugün$left"
                                else -> "$who: teslime $daysLeft gün kaldı$left"
                            }
                            TodoRow(msg, "Fason", if (daysLeft <= 0) c.statusAbsentFg else c.statusLateFg) { go(AppNavTab.BATCH_PRODUCTION) }
                        }
                        dueMachines.take(3).forEach { m ->
                            val left = m.daysLeft() ?: 0
                            val msg = when {
                                left < 0 -> "${m.name}: bakım ${-left} gün gecikti"
                                left == 0 -> "${m.name}: bakım günü bugün"
                                else -> "${m.name}: bakıma $left gün kaldı"
                            }
                            TodoRow(msg, "Makine", if (left <= 0) c.statusAbsentFg else c.statusLateFg) { showMachines = true }
                        }
                        peopleAlerts.take(5).forEach { a ->
                            val (label, color, tab) = when (a.kind) {
                                com.example.ui.components.WorkforceAlertKind.ABSENCE -> Triple("Personel", c.statusAbsentFg, AppNavTab.EMPLOYEES)
                                com.example.ui.components.WorkforceAlertKind.LEAVE -> Triple("Personel", c.statusLeaveFg, AppNavTab.EMPLOYEES)
                                com.example.ui.components.WorkforceAlertKind.HOLIDAY -> Triple("Takvim", c.primary, AppNavTab.MONTHLY_PUANTAJ)
                                com.example.ui.components.WorkforceAlertKind.OVERTIME -> Triple("Personel", if (a.isAbsence) c.statusAbsentFg else c.statusLateFg, AppNavTab.EMPLOYEES)
                                com.example.ui.components.WorkforceAlertKind.REST -> Triple("Yoklama", c.statusLateFg, AppNavTab.DAILY_ATTENDANCE)
                                com.example.ui.components.WorkforceAlertKind.WAGE -> Triple("Zam yap", c.statusAbsentFg, AppNavTab.EMPLOYEES)
                                com.example.ui.components.WorkforceAlertKind.PROBATION -> Triple("Personel", c.statusLateFg, AppNavTab.EMPLOYEES)
                                com.example.ui.components.WorkforceAlertKind.SGK -> Triple("Personel", c.statusAbsentFg, AppNavTab.EMPLOYEES)
                            }
                            TodoRow(a.text, label, color) { go(tab) }
                        }
                        if (unpaidCount > 0) {
                            TodoRow("$unpaidCount personelin bu ayki maaşı ödenmedi", "Ödemeler", c.primary) { go(AppNavTab.SALARY_REPORT) }
                        }
                        if (totalAdvances > 0.0) {
                            TodoRow("Bu ay $advanceEmpCount personele ${NumberFormatUtils.formatCurrency(totalAdvances)} avans verildi", "İncele", c.tertiary) { go(AppNavTab.SALARY_REPORT) }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }

        // ---------------------------------------------------------------- Haftanın dokusu (son 7 gün)
        item(key = "weekly_weave") {
            com.example.ui.components.WeeklyAttendanceCard(
                loadEmployees = { viewModel.loadActiveEmployees() },
                loadAttendance = { from, to -> viewModel.loadAttendanceBetween(from, to) },
                refreshKey = "$selectedDate-$dailyProgress",
                onOpenPuantaj = { go(AppNavTab.MONTHLY_PUANTAJ) }
            )
        }

        // ---------------------------------------------------------------- Ayın yıldızı
        item(key = "star_of_month") {
            com.example.ui.components.StarOfMonthCard(summaries = monthlySummaries, monthLabel = monthLabel)
        }

        if (!isLoadingData && stats.totalEmployees == 0) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Default.People,
                    title = "Atölyeniz hazır",
                    description = "Günlük yoklama ve maaş hesaplamalarını başlatmak için ilk personelini ekle.",
                    actionLabel = "İlk personelini ekle",
                    onActionClick = { go(AppNavTab.EMPLOYEES) }
                )
            }
        }

        // ---------------------------------------------------------------- İstatistikler (açılır bölüm)
        item(key = "stats_toggle") {
            Surface(
                onClick = { showStats = !showStats },
                shape = CardShape,
                color = c.surfaceContainer,
                modifier = Modifier.fillMaxWidth().testTag("dashboard_stats_toggle")
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.BarChart, null, tint = c.onPrimaryContainer, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("İstatistikler", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text("Grafikler, kâr, mesai ve sıralamalar", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Text(if (showStats) "Gizle" else "Göster", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary)
                    Icon(if (showStats) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, tint = c.primary)
                }
            }
        }

        if (showStats) {
        // ---------------------------------------------------------------- KPI ızgarası
        item(key = "kpis") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Günlük durum", subtitle = "${stats.totalEmployees} kayıtlı personel")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        value = stats.presentCount.toString(),
                        label = "Gelen",
                        icon = Icons.Default.CheckCircle,
                        accentColor = c.statusPresentFg,
                        badgeContainerColor = c.statusPresentBg,
                        trendText = "%${stats.attendanceRate.toInt()}",
                        onClick = { go(AppNavTab.DAILY_ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        value = stats.absentCount.toString(),
                        label = "Gelmeyen",
                        icon = Icons.Default.PersonRemove,
                        accentColor = c.statusAbsentFg,
                        badgeContainerColor = c.statusAbsentBg,
                        trendText = if (stats.absentCount > 0) "Dikkat" else "Tam",
                        trendFgColor = if (stats.absentCount > 0) c.statusAbsentFg else c.statusPresentFg,
                        trendBgColor = if (stats.absentCount > 0) c.statusAbsentBg else c.statusPresentBg,
                        onClick = { go(AppNavTab.DAILY_ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        value = stats.lateCount.toString(),
                        label = "Geç kalan",
                        icon = Icons.Default.AccessTime,
                        accentColor = c.statusLateFg,
                        badgeContainerColor = c.statusLateBg,
                        trendText = "${stats.earlyLeaveCount} erken",
                        trendFgColor = c.statusEarlyFg,
                        trendBgColor = c.statusEarlyBg,
                        onClick = { go(AppNavTab.DAILY_ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    val formattedPayroll = remember(stats.salaryOverview.totalNetPayable) {
                        val value = stats.salaryOverview.totalNetPayable
                        if (value >= 1_000_000.0) String.format(trLocale, "%.1fM ₺", value / 1_000_000.0)
                        else String.format(trLocale, "%,.0f ₺", value)
                    }
                    KpiTile(
                        value = formattedPayroll,
                        label = "Bu ay toplam maaş",
                        icon = Icons.Default.TrendingUp,
                        accentColor = c.primary,
                        badgeContainerColor = c.primaryContainer,
                        trendText = "${stats.onLeaveCount} izinli",
                        trendFgColor = c.statusLeaveFg,
                        trendBgColor = c.statusLeaveBg,
                        onClick = { go(AppNavTab.SALARY_REPORT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ---------------------------------------------------------------- Oranlar
        item(key = "rates") {
            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader(title = "Oranlar", subtitle = TimeUtils.formatYearMonthToDisplay(selectedYearMonth))
                Spacer(Modifier.height(12.dp))
                RateBar(
                    label = "Bugünkü katılım",
                    detail = "${stats.presentCount} / ${stats.totalEmployees} personel",
                    percent = stats.attendanceRate,
                    color = if (stats.attendanceRate >= 80f) c.statusPresentFg else c.accentAmber
                )
                Spacer(Modifier.height(12.dp))
                RateBar(
                    label = "Aylık devamsızlık",
                    detail = "Bu ayın iş günleri",
                    percent = stats.monthlyAbsenteeismRate,
                    color = if (stats.monthlyAbsenteeismRate > 15f) c.statusAbsentFg else c.accentAmber
                )
            }
        }

        if (stats.dailyTrends.isNotEmpty()) {
            item(key = "trend") { MonthlyAttendanceTrendChart(trends = stats.dailyTrends, selectedYearMonth = selectedYearMonth) }
        }
        if (stats.dayOfWeekAbsenteeism.isNotEmpty()) {
            item(key = "dow") { DayOfWeekAbsenteeismChart(statsList = stats.dayOfWeekAbsenteeism, peakDayName = stats.peakAbsentDayName) }
        }

        // ---------------------------------------------------------------- Fason & kâr
        item(key = "finance") {
            val isProfitPositive = financialSummary.netProfit >= 0
            AppCard(Modifier.fillMaxWidth(), onClick = { go(AppNavTab.BATCH_PRODUCTION) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Factory, null, tint = c.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Fason üretim & kâr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
                        Text(TimeUtils.formatYearMonthToDisplay(selectedYearMonth), style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Detaylar", tint = c.textSecondary)
                }
                Spacer(Modifier.height(14.dp))
                Text("Aylık net kâr", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Text(
                    String.format(trLocale, "%,.0f ₺", financialSummary.netProfit),
                    style = MaterialTheme.typography.displaySmall,
                    color = if (isProfitPositive) c.statusPresentFg else c.statusAbsentFg,
                    maxLines = 1
                )
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Aylık çıkan adet", "${String.format(trLocale, "%,d", financialSummary.totalPiecesProducedThisMonth)} adet")
                KeyValueRow("Aktif parti", "${batchesWithProgress.count { it.batch.status == "ACTIVE" }} iş emri")
            }
        }

        item(key = "salary_status") { SalaryPaymentStatusCard(salaryOverview = stats.salaryOverview, selectedYearMonth = selectedYearMonth) }

        item(key = "time_analysis") {
            AppCard(Modifier.fillMaxWidth()) {
                SectionHeader(title = "Süre & mesai", subtitle = TimeUtils.formatYearMonthToDisplay(selectedYearMonth))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("Kayıp süre", TimeUtils.formatMinutesToHours(stats.totalMonthlyLateMinutes + stats.totalMonthlyEarlyMinutes), Icons.Default.AccessTime, c.statusLateFg, Modifier.weight(1f))
                    MetricBox("Fazla mesai", TimeUtils.formatMinutesToHours(stats.totalMonthlyOvertimeMinutes), Icons.Default.Bolt, c.primary, Modifier.weight(1f))
                }
            }
        }

        if (stats.departmentAttendanceMap.isNotEmpty()) {
            item(key = "departments") {
                AppCard(Modifier.fillMaxWidth()) {
                    SectionHeader(title = "Bölüm bazlı katılım", subtitle = "Bugün")
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        stats.departmentAttendanceMap.forEach { (dept, rate) -> DepartmentAttendanceBar(department = dept, attendanceRate = rate) }
                    }
                }
            }
        }

        if (stats.topAbsentEmployees.isNotEmpty()) {
            item(key = "top_absent") { RankingCard("En çok devamsızlık", Icons.Default.Warning, c.statusAbsentFg, c.statusAbsentBg, stats.topAbsentEmployees) { "$it gün" } }
        }
        if (stats.topLateEmployees.isNotEmpty()) {
            item(key = "top_late") { RankingCard("En çok geç kalanlar", Icons.Default.MoreTime, c.statusLateFg, c.statusLateBg, stats.topLateEmployees) { "$it kez" } }
        }
        if (stats.topEarlyEmployees.isNotEmpty()) {
            item(key = "top_early") { RankingCard("En çok erken çıkanlar", Icons.Default.PersonRemove, c.statusEarlyFg, c.statusEarlyBg, stats.topEarlyEmployees) { "$it kez" } }
        }
        } // showStats

        // ---------------------------------------------------------------- Davet kampanyası
        item(key = "referral") {
            val reached = referralProfile.isTargetReached()
            AppCard(Modifier.fillMaxWidth(), onClick = { showReferralDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(16.dp)).background(c.statusLeaveBg), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CardGiftcard, null, tint = c.statusLeaveFg, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("10 davet = 3 ay ücretsiz", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
                        Text(
                            if (reached) "3 aylık ücretsiz lisansınız hazır" else "Kodunuz: ${referralProfile.referralCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusPill(
                        label = if (reached && !referralProfile.rewardClaimed) "Ödülü al" else "${referralProfile.invitedCount}/10",
                        fgColor = if (reached) c.statusPresentFg else c.primary,
                        bgColor = if (reached) c.statusPresentBg else c.primaryContainer
                    )
                }
            }
        }

        // ---------------------------------------------------------------- Tam sürüm
        if (!isSubscriptionActive) {
            item(key = "upgrade") {
                AppCard(Modifier.fillMaxWidth().testTag("dashboard_upgrade_subscription_card")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).clip(RoundedCornerShape(16.dp)).background(c.secondaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.WorkspacePremium, null, tint = c.onSecondaryContainer, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Tam sürüme geç", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                            Text("Kesintisiz kullanım, yedekleme ve raporlama", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.executeGooglePlayPurchase(context as? Activity) },
                        colors = ButtonDefaults.buttonColors(containerColor = c.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("dashboard_buy_full_version_btn")
                    ) { Text("Google Play ile satın al", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }

    if (showMachines) {
        com.example.ui.components.MachineMaintenanceDialog(onDismiss = { showMachines = false; toolsVersion++ })
    }
    if (showJobMarket) {
        com.example.ui.components.JobMarketDialog(
            companyName = settings.companyName,
            defaultPhone = "",
            onDismiss = { showJobMarket = false }
        )
    }
    if (showPieceCost) {
        val salaries = monthlySummaries.map { it.employee.baseSalary }.filter { it > 0 }
        com.example.ui.components.PieceCostDialog(
            defaultWorkers = monthlySummaries.size,
            defaultAvgSalary = if (salaries.isEmpty()) 0.0 else salaries.average(),
            onDismiss = { showPieceCost = false }
        )
    }
    if (showLogbook) {
        com.example.ui.components.WorkshopLogbookDialog(onDismiss = { showLogbook = false; toolsVersion++ })
    }
    if (showReferralDialog) {
        ReferralDialog(viewModel = viewModel, onDismiss = { showReferralDialog = false })
    }
    if (showNotificationCenter) {
        NotificationCenterDialog(
            notifications = patronNotifications,
            onMarkRead = { id -> viewModel.markNotificationRead(id) },
            onMarkAllRead = { viewModel.markAllNotificationsRead() },
            onDismiss = { showNotificationCenter = false }
        )
    }
}

@Composable
private fun HeroChip(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = LocalAppColors.current.onHeroSurface,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.clip(PillShape).background(Color.White.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
private fun BigAction(title: String, subtitle: String, icon: ImageVector, bg: Color, fg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalAppColors.current
    // Kadife: renkli kumaş etiketi gibi kart — üstte renkli şerit, köşeli ikon rozeti, tırnaklı başlık
    Surface(
        onClick = onClick,
        shape = CardShape,
        color = c.surfaceContainer,
        border = if (!c.isDark) BorderStroke(1.dp, c.outlineVariant) else null,
        modifier = modifier.defaultMinSize(minHeight = 132.dp)
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(5.dp).background(fg.copy(alpha = 0.85f)))
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp)) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(bg), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
    }
}

@Composable
private fun SmallAction(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = c.surfaceContainer,
        border = if (!c.isDark) BorderStroke(1.dp, c.outlineVariant) else null,
        modifier = modifier.defaultMinSize(minHeight = 52.dp)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = c.onPrimaryContainer, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
        }
    }
}

@Composable
private fun AbsentTodayCard(employees: List<EmployeeEntity>, isToday: Boolean, onCall: (String) -> Unit) {
    val c = LocalAppColors.current
    AppCard(modifier = Modifier.fillMaxWidth().testTag("dashboard_absent_today_card"), contentPadding = PaddingValues(0.dp)) {
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PersonRemove, null, tint = c.statusAbsentFg, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                (if (isToday) "Bugün gelmeyenler" else "O gün gelmeyenler") + " (${employees.size})",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary
            )
        }
        employees.take(8).forEach { emp ->
            Row(
                Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialAvatar(name = emp.fullName, size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(emp.fullName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (emp.department.isNotBlank()) Text(emp.department, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                }
                if (emp.phone.isNotBlank()) {
                    Button(
                        onClick = { onCall(emp.phone) },
                        colors = ButtonDefaults.buttonColors(containerColor = c.statusPresentBg, contentColor = c.statusPresentFg),
                        shape = PillShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Call, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ara", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (employees.size > 8) {
            Text("ve ${employees.size - 8} kişi daha", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, bg: Color, fg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = CardShape,
        color = c.surfaceContainer,
        modifier = modifier.defaultMinSize(minHeight = 92.dp)
    ) {
        Column(
            Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = c.textPrimary, maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
        }
    }
}
@Composable
private fun AlertCard(
    icon: ImageVector,
    title: String,
    body: String,
    fg: Color,
    bg: Color,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Surface(shape = CardShape, color = bg, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
                    Spacer(Modifier.height(2.dp))
                    Text(body, style = MaterialTheme.typography.bodySmall, color = fg)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPrimary,
                    colors = ButtonDefaults.buttonColors(containerColor = fg, contentColor = bg),
                    shape = PillShape,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp)
                ) { Text(primaryLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (secondaryLabel != null && onSecondary != null) {
                    TextButton(onClick = onSecondary, modifier = Modifier.defaultMinSize(minHeight = 44.dp)) {
                        Text(secondaryLabel, color = fg, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoRow(title: String, actionLabel: String, accent: Color, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f).padding(end = 8.dp))
            Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = accent, maxLines = 1)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RateBar(label: String, detail: String, percent: Float, color: Color) {
    val c = LocalAppColors.current
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = c.textPrimary, maxLines = 1)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
            }
            Text("%${percent.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(PillShape),
            color = color,
            trackColor = c.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun MetricBox(title: String, value: String, icon: ImageVector, iconColor: Color, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Surface(shape = RoundedCornerShape(22.dp), color = c.surfaceContainerHigh, modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RankingCard(
    title: String,
    icon: ImageVector,
    fg: Color,
    bg: Color,
    items: List<Pair<EmployeeEntity, Int>>,
    countLabel: (Int) -> String
) {
    val c = LocalAppColors.current
    AppCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, modifier = Modifier.weight(1f))
            Text("Bu ay", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        }
        items.forEachIndexed { index, (emp, count) ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = c.textMuted, modifier = Modifier.width(22.dp))
                Column(Modifier.weight(1f)) {
                    Text(emp.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(emp.department, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1)
                }
                StatusPill(label = countLabel(count), fgColor = fg, bgColor = bg)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
