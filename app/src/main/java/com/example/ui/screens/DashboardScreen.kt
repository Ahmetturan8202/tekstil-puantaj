package com.example.ui.screens

import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.ui.components.AppCard
import com.example.ui.components.AttendanceRingGauge
import com.example.ui.components.DayOfWeekAbsenteeismChart
import com.example.ui.components.EmptyState
import com.example.ui.components.KpiTile
import com.example.ui.components.NotificationCenterDialog
import com.example.ui.components.PillButton
import com.example.ui.components.ReferralDialog
import com.example.ui.components.DepartmentAttendanceBar
import com.example.ui.components.MonthlyAttendanceTrendChart
import com.example.ui.components.SalaryPaymentStatusCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerCardSkeleton
import com.example.ui.components.StatusPill
import com.example.ui.components.SummaryStatCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CardShape
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PillShape
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.PrimarySleekDark
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentBorder
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyBg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusLeaveBg
import com.example.ui.theme.StatusLeaveFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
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
    val isLoadingData = isCheckingUser || isSyncing
    var showReferralDialog by remember { mutableStateOf(false) }
    var showNotificationCenter by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val abonelikDurumu by viewModel.abonelikDurumu.collectAsStateWithLifecycle()
    val isSubscriptionActive = isPremiumUser || (abonelikDurumu == "Premium") || (userAccount?.isSubscriptionValid(now) == true)

    val appColors = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val trLocale = remember { Locale("tr", "TR") }
    val greetingText = remember {
        val hour = Calendar.getInstance(Locale("tr", "TR")).get(Calendar.HOUR_OF_DAY)
        when {
            hour in 5..11 -> "Günaydın"
            hour in 12..17 -> "İyi günler"
            else -> "İyi akşamlar"
        }
    }
    val operatorFirstName = remember(userAccount) {
        val raw = userAccount?.displayName?.trim().orEmpty()
        if (raw.isNotBlank()) raw.substringBefore(" ") else "Patron"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 2027 Expressive Greeting Header + Patron Notification Center Bell
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greetingText, $operatorFirstName",
                        style = MaterialTheme.typography.headlineLarge,
                        color = appColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${TimeUtils.formatDateToDisplay(selectedDate)} • ${settings.companyName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = appColors.surfaceContainerLow
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showNotificationCenter = true
                        },
                        modifier = Modifier.testTag("dashboard_notification_bell_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationCount > 0) {
                                    Badge(
                                        containerColor = appColors.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ) {
                                        Text(
                                            text = if (unreadNotificationCount > 99) "99+" else unreadNotificationCount.toString(),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Bildirim Merkezi",
                                tint = appColors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Upgrade to Full Version / Google Play Purchase Banner (When not fully subscribed)
        if (!isSubscriptionActive) {
            item {
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.statusPresentBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_upgrade_subscription_card"),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = appColors.tertiary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Google Play",
                                        tint = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Tam Sürüme Geç (Google Play)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = appColors.statusPresentFg
                                )
                                Text(
                                    text = "Kesintisiz kullanım, sınırsız yedekleme ve raporlama",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = appColors.statusPresentFg.copy(alpha = 0.85f)
                                )
                            }
                        }

                        val context = LocalContext.current
                        Button(
                            onClick = {
                                val activity = context as? Activity
                                viewModel.executeGooglePlayPurchase(activity)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appColors.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            shape = PillShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("dashboard_buy_full_version_btn")
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Satın Al",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Hero Workspace Quick Actions Card
        item {
            AppCard(
                shape = HeroCardShape,
                containerColor = PrimaryContainerSleek,
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = settings.companyName,
                            color = OnPrimaryContainerSleek,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tekstil Yoklama & Puantaj Paneli",
                            color = OnPrimaryContainerSleek.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { viewModel.openPortalSelection() },
                        shape = PillShape,
                        color = appColors.surface,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dashboard_portal_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Rol Değiştir",
                                tint = PrimarySleek,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Portal",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.startOnboardingTutorial() },
                        shape = PillShape,
                        color = appColors.surface,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dashboard_tutorial_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RocketLaunch,
                                contentDescription = "Nasıl Kullanılır?",
                                tint = PrimarySleek,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Rehber",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.setTab(AppNavTab.SETTINGS) },
                        shape = PillShape,
                        color = appColors.surface,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dashboard_settings_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Ayarlar",
                                tint = PrimarySleek,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Ayarlar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShiftInfoBadge("Mesai: ${settings.shiftStartTime}-${settings.shiftEndTime}")
                    ShiftInfoBadge("Mola: ${settings.lunchBreakMinutes} dk")
                    ShiftInfoBadge("Tol.: ${settings.gracePeriodMinutes} dk")
                }
            }
        }

        // 10 KİŞİ DAVET ET = 3 AY BEDAVA KAMPANYA BANNERI
        item {
            AppCard(
                shape = CardShape,
                containerColor = appColors.statusLeaveBg,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "10 Davet = 3 Ay Ücretsiz!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = appColors.statusLeaveFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusPill(
                                    label = "${referralProfile.invitedCount} / 10",
                                    fgColor = if (referralProfile.isTargetReached()) appColors.statusPresentFg else appColors.primary,
                                    bgColor = if (referralProfile.isTargetReached()) appColors.statusPresentBg else appColors.primaryContainer
                                )
                            }
                            Text(
                                if (referralProfile.isTargetReached()) "3 Aylık Ücretsiz Lisansınız Hazır!"
                                else "Kod: ${referralProfile.referralCode} • Meslektaşını davet et kazan",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.statusLeaveFg.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { showReferralDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (referralProfile.isTargetReached() && !referralProfile.rewardClaimed) appColors.tertiary else appColors.primary,
                            contentColor = if (referralProfile.isTargetReached() && !referralProfile.rewardClaimed) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = PillShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("dashboard_referral_campaign_button")
                    ) {
                        Text(
                            text = if (referralProfile.isTargetReached() && !referralProfile.rewardClaimed) "Ödülü Al" else "Davet Et",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Date Bar Navigator
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.goToPreviousDay() }
                    ) {
                        Icon(
                            Icons.Default.ArrowBackIosNew,
                            contentDescription = "Önceki Gün",
                            tint = PrimarySleek,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable {
                                viewModel.setSelectedDate(TimeUtils.getTodayDateString())
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Today,
                                contentDescription = null,
                                tint = PrimarySleek,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = TimeUtils.formatDateToDisplay(selectedDate),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }
                        if (selectedDate == TimeUtils.getTodayDateString()) {
                            Text(
                                text = "BUGÜNÜN YOKLAMASI",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPresentFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.goToNextDay() }
                    ) {
                        Icon(
                            Icons.Default.ArrowForwardIos,
                            contentDescription = "Sonraki Gün",
                            tint = PrimarySleek,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // SALARY PAYMENT REMINDER BANNER (1 GÜN ÖNCEDEN VE O GÜN HATIRLATMA)
        item {
            val calendar = remember { Calendar.getInstance(trLocale) }
            val currentDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
            val maxDayInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            val isTodaySalaryDay = settings.salaryPaymentReminderEnabled && (currentDayOfMonth == settings.salaryPaymentDay || (settings.salaryPaymentDay > maxDayInMonth && currentDayOfMonth == maxDayInMonth))
            val isTomorrowSalaryDay = settings.salaryPaymentReminderEnabled && !isTodaySalaryDay && (
                (currentDayOfMonth + 1 == settings.salaryPaymentDay) ||
                (currentDayOfMonth == maxDayInMonth && settings.salaryPaymentDay == 1)
            )

            if (isTodaySalaryDay) {
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.statusAbsentBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.statusAbsentFg,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BUGÜN MAAŞ ÖDEME GÜNÜ!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = appColors.statusAbsentFg
                            )
                            Text(
                                text = "Ayın ${settings.salaryPaymentDay}'i: Personel maaş hakedişlerini kontrol edip ödemeleri tamamlayabilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.statusAbsentFg.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setTab(AppNavTab.SALARY_REPORT) },
                            colors = ButtonDefaults.buttonColors(containerColor = appColors.statusAbsentFg, contentColor = Color.White),
                            shape = PillShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Maaşları İncele / Öde", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.setTab(AppNavTab.BATCH_PRODUCTION) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = appColors.statusAbsentFg),
                            border = BorderStroke(1.dp, appColors.statusAbsentBorder),
                            shape = PillShape
                        ) {
                            Text("Giderlere Git", fontSize = 12.sp)
                        }
                    }
                }
            } else if (isTomorrowSalaryDay) {
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.statusLateBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.statusLateFg,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YARIN MAAŞ ÖDEME GÜNÜ!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = appColors.statusLateFg
                            )
                            Text(
                                text = "Yarın (Ayın ${settings.salaryPaymentDay}'i) personel maaş ödemesi yapılacaktır. Puantaj ve kesintileri önceden kontrol edebilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.statusLateFg.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.setTab(AppNavTab.SALARY_REPORT) },
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.statusLateFg, contentColor = Color.White),
                        shape = PillShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Puantaj & Bordro Kontrolü Yap", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isLoadingData) {
            item(key = "dashboard_loading_shimmer") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerCardSkeleton(height = 104.dp)
                    ShimmerCardSkeleton(height = 128.dp)
                    ShimmerCardSkeleton(height = 96.dp)
                }
            }
        }

        // BUGÜN YAPILACAKLAR KARTI
        item(key = "dashboard_todo_card") {
            val (markedToday, totalActive) = dailyProgress
            val unmarkedToday = (totalActive - markedToday).coerceAtLeast(0)

            val cal = remember { Calendar.getInstance(trLocale) }
            val currentDay = cal.get(Calendar.DAY_OF_MONTH)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val targetPayDay = settings.salaryPaymentDay.coerceIn(1, maxDay)
            val daysUntilSalary = if (targetPayDay >= currentDay) {
                targetPayDay - currentDay
            } else {
                (maxDay - currentDay) + settings.salaryPaymentDay.coerceIn(1, 31)
            }

            val unpaidCount = remember(monthlySummaries) { monthlySummaries.count { !it.isSalaryPaid } }
            val advanceEmpCount = remember(monthlySummaries) {
                monthlySummaries.count { it.salaryCalculation.advancesDeduction > 0.0 }
            }
            val totalAdvances = remember(monthlySummaries) {
                monthlySummaries.sumOf { it.salaryCalculation.advancesDeduction }
            }

            if (totalActive > 0) {
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.surfaceContainerLow,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_todo_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Checklist,
                                    contentDescription = null,
                                    tint = appColors.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bugün yapılacaklar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "Atölye günlük aksiyon özeti",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val hasTodo = unmarkedToday > 0 || (settings.salaryPaymentReminderEnabled && daysUntilSalary in 0..3) || unpaidCount > 0 || totalAdvances > 0.0
                    if (!hasTodo) {
                        Text(
                            text = "Harika! Bugün için bekleyen yoklama veya maaş işlemi bulunmuyor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusPresentFg,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (unmarkedToday > 0) {
                                DashboardTodoRow(
                                    title = "$unmarkedToday personelin bugünkü yoklaması işaretlenmedi",
                                    actionLabel = "Yoklamaya Git",
                                    accentColor = StatusLateFg,
                                    bgColor = StatusLateBg,
                                    onClick = { viewModel.setTab(AppNavTab.DAILY_ATTENDANCE) }
                                )
                            }
                            if (settings.salaryPaymentReminderEnabled && daysUntilSalary in 0..3) {
                                val msg = if (daysUntilSalary == 0) {
                                    "Bugün maaş ödeme günü (Ayın ${settings.salaryPaymentDay}'i)"
                                } else {
                                    "Maaş gününe $daysUntilSalary gün kaldı (Ayın ${settings.salaryPaymentDay}'i)"
                                }
                                DashboardTodoRow(
                                    title = msg,
                                    actionLabel = "Bordro",
                                    accentColor = StatusAbsentFg,
                                    bgColor = StatusAbsentBg,
                                    onClick = { viewModel.setTab(AppNavTab.SALARY_REPORT) }
                                )
                            }
                            if (unpaidCount > 0) {
                                DashboardTodoRow(
                                    title = "$unpaidCount personelin bu ayki maaşı henüz ödenmedi",
                                    actionLabel = "Ödemeler",
                                    accentColor = appColors.primary,
                                    bgColor = appColors.primaryContainer,
                                    onClick = { viewModel.setTab(AppNavTab.SALARY_REPORT) }
                                )
                            }
                            if (totalAdvances > 0.0) {
                                DashboardTodoRow(
                                    title = "Bu ay $advanceEmpCount personele ${NumberFormatUtils.formatCurrency(totalAdvances)} avans verildi",
                                    actionLabel = "İncele",
                                    accentColor = appColors.tertiary,
                                    bgColor = appColors.statusPresentBg,
                                    onClick = { viewModel.setTab(AppNavTab.SALARY_REPORT) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isLoadingData && stats.totalEmployees == 0) {
            item {
                EmptyState(
                    icon = Icons.Default.People,
                    title = "Atölyeniz hazır!",
                    description = "Günlük yoklama ve maaş hesaplamalarını başlatmak için ilk personelini ekle.",
                    actionLabel = "İlk personelini ekle",
                    onActionClick = { viewModel.setTab(AppNavTab.EMPLOYEES) }
                )
            }
        }

        // 2-Column Bento-Grid KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Günlük Durum Özeti",
                    subtitle = "${stats.totalEmployees} kayıtlı personel"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiTile(
                        value = stats.presentCount.toString(),
                        label = "Bugün Gelen",
                        icon = Icons.Default.CheckCircle,
                        accentColor = StatusPresentFg,
                        badgeContainerColor = StatusPresentBg,
                        trendText = "%${stats.attendanceRate.toInt()}",
                        trendFgColor = StatusPresentFg,
                        trendBgColor = StatusPresentBg,
                        isHeroValue = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        value = stats.absentCount.toString(),
                        label = "Gelmeyen",
                        icon = Icons.Default.PersonRemove,
                        accentColor = StatusAbsentFg,
                        badgeContainerColor = StatusAbsentBg,
                        trendText = if (stats.absentCount > 0) "Dikkat" else "Tam",
                        trendFgColor = if (stats.absentCount > 0) StatusAbsentFg else StatusPresentFg,
                        trendBgColor = if (stats.absentCount > 0) StatusAbsentBg else StatusPresentBg,
                        isHeroValue = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiTile(
                        value = stats.lateCount.toString(),
                        label = "Geç Kalan",
                        icon = Icons.Default.AccessTime,
                        accentColor = StatusLateFg,
                        badgeContainerColor = StatusLateBg,
                        trendText = "${stats.earlyLeaveCount} erken",
                        trendFgColor = StatusEarlyFg,
                        trendBgColor = StatusEarlyBg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    val formattedPayroll = remember(stats.salaryOverview.totalNetPayable) {
                        val value = stats.salaryOverview.totalNetPayable
                        if (value >= 1_000_000.0) {
                            String.format(java.util.Locale("tr", "TR"), "%.1fM ₺", value / 1_000_000.0)
                        } else {
                            String.format(java.util.Locale("tr", "TR"), "%,.0f ₺", value)
                        }
                    }
                    KpiTile(
                        value = formattedPayroll,
                        label = "Bu Ay Toplam Maaş",
                        icon = Icons.Default.TrendingUp,
                        accentColor = appColors.primary,
                        badgeContainerColor = appColors.primaryContainer,
                        trendText = "${stats.onLeaveCount} izinli",
                        trendFgColor = StatusLeaveFg,
                        trendBgColor = StatusLeaveBg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setTab(AppNavTab.SALARY_REPORT)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Action CTA: Go to Yoklama (PillButton)
        item {
            PillButton(
                text = "Günlük Yoklama Al / Düzenle",
                icon = Icons.Default.AssignmentTurnedIn,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_attendance_btn")
            )
        }

        // Gauges & Analytics Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AttendanceRingGauge(
                    percentage = stats.attendanceRate,
                    title = "Katılım Oranı",
                    subtitle = "${stats.presentCount} / ${stats.totalEmployees} Personel",
                    gaugeColor = if (stats.attendanceRate >= 80f) StatusPresentFg else AccentAmber,
                    modifier = Modifier.weight(1f)
                )

                AttendanceRingGauge(
                    percentage = stats.monthlyAbsenteeismRate,
                    title = "Devamsızlık",
                    subtitle = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
                    gaugeColor = if (stats.monthlyAbsenteeismRate > 15f) StatusAbsentFg else AccentAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1. Monthly Daily Attendance & Absenteeism Trend Bar Chart
        if (stats.dailyTrends.isNotEmpty()) {
            item {
                MonthlyAttendanceTrendChart(
                    trends = stats.dailyTrends,
                    selectedYearMonth = selectedYearMonth
                )
            }
        }

        // 2. Day of the Week Absenteeism Analysis
        if (stats.dayOfWeekAbsenteeism.isNotEmpty()) {
            item {
                DayOfWeekAbsenteeismChart(
                    statsList = stats.dayOfWeekAbsenteeism,
                    peakDayName = stats.peakAbsentDayName
                )
            }
        }

        // 3. Fason Üretim & Aylık Net Kâr Kartı
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.setTab(AppNavTab.BATCH_PRODUCTION) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(PrimaryContainerSleek, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Factory,
                                    contentDescription = null,
                                    tint = PrimarySleek,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Fason Üretim & Aylık Net Kâr",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} Dönemi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondarySleek
                                )
                            }
                        }

                        Text(
                            text = "Detaylar >",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Net Profit Box
                        val isProfitPositive = financialSummary.netProfit >= 0
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = if (isProfitPositive) StatusPresentBg else StatusAbsentBg,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (isProfitPositive) StatusPresentBorder else StatusAbsentBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Aylık Net Kâr", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondarySleek)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(java.util.Locale("tr", "TR"), "%,.0f ₺", financialSummary.netProfit),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isProfitPositive) StatusPresentFg else StatusAbsentFg
                                )
                            }
                        }

                        // Production Pieces Box
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = PrimaryContainerSleek.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Aylık Çıkan Adet", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondarySleek)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${String.format(java.util.Locale("tr", "TR"), "%,d", financialSummary.totalPiecesProducedThisMonth)} Adet",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimarySleek
                                )
                            }
                        }

                        // Active Batches
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = SurfaceVariantSleek,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, OutlineVariantSleek)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Aktif Parti", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondarySleek)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${batchesWithProgress.count { it.batch.status == "ACTIVE" }} İş Emri",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimarySleek
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Salary & Payroll Accrual Overview Card
        item {
            SalaryPaymentStatusCard(
                salaryOverview = stats.salaryOverview,
                selectedYearMonth = selectedYearMonth
            )
        }


        // Monthly Lost Time & Overtime Cards
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Aylık Süre & Mesai Analizi (${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            title = "Kayıp Süre (Geç/Erken)",
                            value = TimeUtils.formatMinutesToHours(stats.totalMonthlyLateMinutes + stats.totalMonthlyEarlyMinutes),
                            icon = Icons.Default.AccessTime,
                            iconColor = StatusLateFg,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Toplam Fazla Mesai",
                            value = TimeUtils.formatMinutesToHours(stats.totalMonthlyOvertimeMinutes),
                            icon = Icons.Default.Bolt,
                            iconColor = PrimarySleek,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Department Attendance Analysis
        if (stats.departmentAttendanceMap.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Bölüm Bazlı Bugünkü Katılım",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )

                        stats.departmentAttendanceMap.forEach { (dept, rate) ->
                            DepartmentAttendanceBar(
                                department = dept,
                                attendanceRate = rate
                            )
                        }
                    }
                }
            }
        }

        // Top Absenteeism Alert Card
        if (stats.topAbsentEmployees.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAbsentFg, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "En Çok Devamsızlık Yapanlar (Bu Ay)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }

                        stats.topAbsentEmployees.forEach { (emp, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(emp.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(emp.department, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = StatusAbsentBg,
                                    border = BorderStroke(1.dp, StatusAbsentFg.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = "$count Gün Gelmedi",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusAbsentFg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Late Employees Card
        if (stats.topLateEmployees.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MoreTime, contentDescription = null, tint = StatusLateFg, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "En Çok Geç Kalanlar (Bu Ay)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }

                        stats.topLateEmployees.forEach { (emp, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(emp.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(emp.department, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = StatusLateBg,
                                    border = BorderStroke(1.dp, StatusLateFg.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = "$count Kez Geç Kaldı",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusLateFg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Early Leave Employees Card
        if (stats.topEarlyEmployees.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PersonRemove, contentDescription = null, tint = StatusEarlyFg, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "En Çok Erken Çıkanlar (Bu Ay)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }

                        stats.topEarlyEmployees.forEach { (emp, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(emp.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(emp.department, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = StatusEarlyBg,
                                    border = BorderStroke(1.dp, StatusEarlyFg.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = "$count Kez Erken Çıktı",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusEarlyFg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showReferralDialog) {
        ReferralDialog(
            viewModel = viewModel,
            onDismiss = { showReferralDialog = false }
        )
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
private fun ShiftInfoBadge(text: String) {
    val appColors = LocalAppColors.current
    Surface(
        shape = PillShape,
        color = appColors.surface.copy(alpha = 0.72f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = OnPrimaryContainerSleek,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = SurfaceVariantSleek,
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondarySleek
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )
            }
        }
    }
}

@Composable
private fun DashboardTodoRow(
    title: String,
    actionLabel: String,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = bgColor.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = LocalAppColors.current.textPrimary,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}


