package com.example.ui.screens

import com.example.ui.components.AppVersionCard
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CompanySettingsEntity
import com.example.ui.components.ReferralDialog
import com.example.ui.components.SubscriptionManagementDialog
import com.example.ui.screens.GoogleLogoIcon
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeBorder
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import android.os.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.ui.components.AppCard
import com.example.ui.theme.CardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.BackupManager
import com.example.util.BackupPreview
import com.example.util.BiometricLockHelper
import com.example.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val currentSettings by viewModel.companySettings.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val referralProfile by viewModel.referralProfile.collectAsStateWithLifecycle()
    val isSyncingAllData by viewModel.isSyncingAllData.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val dynamicColorEnabled by viewModel.dynamicColorEnabled.collectAsStateWithLifecycle()
    val appLockEnabled by viewModel.appLockEnabled.collectAsStateWithLifecycle()
    val isForeman by viewModel.isForemanMode.collectAsStateWithLifecycle()
    val isAccountant by viewModel.isAccountantMode.collectAsStateWithLifecycle()
    val appColors = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var showReferralDialog by remember { mutableStateOf(false) }
    var showAuditLogDialog by remember { mutableStateOf(false) }
    var isBackingUp by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var pendingRestorePreview by remember { mutableStateOf<BackupPreview?>(null) }

    val restoreDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.inspectBackupFile(context, uri) { result ->
                result.onSuccess { preview ->
                    pendingRestoreUri = uri
                    pendingRestorePreview = preview
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Yedek dosyası okunamadı.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    var companyName by remember(currentSettings) { mutableStateOf(currentSettings.companyName) }
    var shiftStartTime by remember(currentSettings) { mutableStateOf(currentSettings.shiftStartTime) }
    var shiftEndTime by remember(currentSettings) { mutableStateOf(currentSettings.shiftEndTime) }
    var lunchBreakMinutes by remember(currentSettings) { mutableStateOf(currentSettings.lunchBreakMinutes.toString()) }
    var gracePeriodMinutes by remember(currentSettings) { mutableStateOf(currentSettings.gracePeriodMinutes.toString()) }
    var overtimeMultiplier by remember(currentSettings) { mutableStateOf(currentSettings.overtimeMultiplier.toString()) }
    var standardWorkDays by remember(currentSettings) { mutableStateOf(currentSettings.monthlyStandardWorkDays.toString()) }
    var deductLate by remember(currentSettings) { mutableStateOf(currentSettings.deductLateArrivals) }
    var deductEarly by remember(currentSettings) { mutableStateOf(currentSettings.deductEarlyLeaves) }
    var payExtraForHolidayWork by remember(currentSettings) { mutableStateOf(currentSettings.payExtraForHolidayWork) }
    var salaryPaymentDay by remember(currentSettings) { mutableStateOf(currentSettings.salaryPaymentDay.toString()) }
    var salaryReminderEnabled by remember(currentSettings) { mutableStateOf(currentSettings.salaryPaymentReminderEnabled) }

    // Usta (Foreman) Access Control
    var foremanEmail by remember(currentSettings) { mutableStateOf(currentSettings.foremanEmail) }
    var foremanName by remember(currentSettings) { mutableStateOf(currentSettings.foremanName) }
    var foremanPhone by remember(currentSettings) { mutableStateOf(currentSettings.foremanPhone) }
    var foremanAccessEnabled by remember(currentSettings) { mutableStateOf(currentSettings.foremanAccessEnabled) }

    // Muhasebeci (Accountant) Access Control
    var accountantEmail by remember(currentSettings) { mutableStateOf(currentSettings.accountantEmail) }
    var accountantName by remember(currentSettings) { mutableStateOf(currentSettings.accountantName) }
    var accountantPhone by remember(currentSettings) { mutableStateOf(currentSettings.accountantPhone) }
    var accountantAccessEnabled by remember(currentSettings) { mutableStateOf(currentSettings.accountantAccessEnabled) }

    // Selected Days of Week (1=Mon ... 7=Sun)
    var selectedDays by remember(currentSettings) {
        mutableStateOf(currentSettings.getWorkDaysList().toSet())
    }

    val dailyHours = remember(shiftStartTime, shiftEndTime, lunchBreakMinutes) {
        TimeUtils.calculateDailyStandardHours(
            shiftStartTime,
            shiftEndTime,
            lunchBreakMinutes.toIntOrNull() ?: 60
        )
    }

    val daysOfWeek = listOf(
        1 to "Pzt",
        2 to "Sal",
        3 to "Çar",
        4 to "Per",
        5 to "Cum",
        6 to "Cmt",
        7 to "Paz"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen")
    ) {
        // Başlık
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.setTab(if (isAccountant) AppNavTab.ACCOUNTANT_PORTAL else AppNavTab.DASHBOARD) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri Dön (Panel)",
                    tint = appColors.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Ayarlar", style = MaterialTheme.typography.headlineLarge, color = appColors.textPrimary)
                Text(if (isAccountant) "Görünüm, yazı boyutu, güvenlik" else "Görünüm, mesai saatleri, maaş kuralları, yedek", style = MaterialTheme.typography.bodyMedium, color = appColors.textSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Görünüm (Tema Modu & Dinamik Renk)
            AppCard(
                shape = CardShape,
                containerColor = appColors.surfaceContainerLow,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_appearance_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = appColors.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = appColors.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Görünüm",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = appColors.textPrimary
                        )
                        Text(
                            text = "Açık/koyu tema ve yazı boyutu",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_theme_mode_selector")
                ) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size
                            ),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setThemeMode(mode)
                            },
                            selected = themeMode == mode,
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = appColors.primaryContainer,
                                activeContentColor = appColors.onPrimaryContainer,
                                inactiveContainerColor = appColors.surface,
                                inactiveContentColor = appColors.textPrimary
                            ),
                            label = {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Yazi boyutu
                val textScale by viewModel.textScale.collectAsStateWithLifecycle()
                Text(
                    text = "Yazı boyutu",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = appColors.textPrimary
                )
                Text(
                    text = "Yazıları okumakta zorlanıyorsanız büyütün",
                    style = MaterialTheme.typography.bodySmall,
                    color = appColors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val scaleOptions = listOf(1.0f to "Normal", 1.15f to "Büyük", 1.3f to "Çok büyük")
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_text_scale_selector")
                ) {
                    scaleOptions.forEachIndexed { index, (scale, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = scaleOptions.size),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setTextScale(scale)
                            },
                            selected = kotlin.math.abs(textScale - scale) < 0.01f,
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = appColors.primaryContainer,
                                activeContentColor = appColors.onPrimaryContainer,
                                inactiveContainerColor = appColors.surface,
                                inactiveContentColor = appColors.textPrimary
                            ),
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = with(androidx.compose.ui.platform.LocalDensity.current) { 13.dp.toSp() },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = appColors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Dinamik renk (Android 12+)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                                    "Duvar kağıdı renk paletini kullan"
                                else
                                    "Android 12 ve üzeri cihazlarda desteklenir",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = dynamicColorEnabled,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setDynamicColorEnabled(it)
                        },
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        modifier = Modifier.testTag("settings_dynamic_color_switch")
                    )
                }
            }

            // Yoklama hatirlatmasi (gunluk bildirim)
            if (!isAccountant) {
                com.example.ui.components.AttendanceReminderCard()
            }

            // Google Account & Subscription Status Card
            Card(
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            GoogleLogoIcon(modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isAccountant) "Google Hesabı" else "Google Hesabı & Abonelik",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }

                        if (!isAccountant) Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = if (userAccount?.isSubscriptionValid() == true) StatusPresentBg else GoldBadgeBg,
                            border = BorderStroke(1.dp, if (userAccount?.isSubscriptionValid() == true) StatusPresentBorder else GoldBadgeBorder)
                        ) {
                            Text(
                                text = if (userAccount?.isSubscriptionValid() == true) "2.000 TL Lisans" else "40 Gün Deneme",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (userAccount?.isSubscriptionValid() == true) StatusPresentFg else GoldBadgeFg,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = SurfaceVariantSleek,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PrimarySleek,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (userAccount?.displayName?.take(1) ?: "A").uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userAccount?.displayName ?: "Google Kullanıcısı",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = userAccount?.email ?: "Giriş yapılmamış",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondarySleek
                                )
                            }
                        }
                    }

                    if (viewModel.isSuperAdminUser()) {
                        Button(
                            onClick = { viewModel.setTab(AppNavTab.ADMIN_PANEL) },
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.bannerSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("super_admin_panel_button")
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = LocalAppColors.current.bannerAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Yönetici paneli", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Uygulama surumu ve guncelleme kontrolu
                    AppVersionCard()

                    // Interactive Tutorial / Guide Button
                    OutlinedButton(
                        onClick = { viewModel.startOnboardingTutorial() },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_start_tutorial_btn")
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nasıl kullanılır? (adım adım rehber)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = PrimarySleek)
                    }

                    // 📜 İŞLEM GEÇMİŞİ (DENETİM LOGLARI) - Patron veya Muhasebeci için
                    if (!isForeman) {
                        Button(
                            onClick = { showAuditLogDialog = true },
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.bannerSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_audit_logs_btn")
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = LocalAppColors.current.bannerAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("İşlem geçmişi (kim ne değiştirdi)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isAccountant) {
                            Button(
                                onClick = { showSubscriptionDialog = true },
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Abonelik & Lisans", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.logout()
                                Toast.makeText(context, "Çıkış yapıldı.", Toast.LENGTH_SHORT).show()
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = if (isAccountant) Modifier.fillMaxWidth() else Modifier
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Çıkış", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Patron ayarları (muhasebeci göremez)
            if (!isAccountant) {
            // 🎁 REFERRAL (DAVET KODU) KAMPANYA KARTI
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                border = BorderStroke(1.5.dp, LocalAppColors.current.primary.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = LocalAppColors.current.statusLeaveBg,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "10 Davet = 3 Ay Ücretsiz Lisans",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    "Atölye sahiplerini davet edin, 3 ay hediye kazanın",
                                    fontSize = 11.5.sp,
                                    color = TextSecondarySleek
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (referralProfile.isTargetReached()) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusLeaveBg,
                            border = BorderStroke(1.dp, if (referralProfile.isTargetReached()) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusLeaveBorder)
                        ) {
                            Text(
                                text = "${referralProfile.invitedCount} / 10",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (referralProfile.isTargetReached()) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusLeaveFg
                            )
                        }
                    }

                    // Referral Code Box
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = LocalAppColors.current.statusLeaveBg,
                        border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("DAVET KODUNUZ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.textMuted)
                                Text(
                                    text = referralProfile.referralCode,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LocalAppColors.current.onPrimaryContainer,
                                    letterSpacing = 1.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { viewModel.copyReferralCodeToClipboard(context, referralProfile.referralCode) }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Davet kodunu kopyala", tint = LocalAppColors.current.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.shareReferralCode(context, referralProfile.referralCode) }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Davet kodunu paylaş", tint = LocalAppColors.current.tertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Action Button
                    Button(
                        onClick = { showReferralDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_referral_details_button")
                    ) {
                        Icon(Icons.Default.PeopleAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (referralProfile.isTargetReached() && !referralProfile.rewardClaimed) "🎉 3 Aylık Ücretsiz Lisansı Al!"
                            else "Davetleri Görüntüle & Yönet",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Company Info Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Factory, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("İşletme Bilgileri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Firma / Atölye Adı") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("company_name_input")
                    )
                }
            }

            // ☁️ CLOUD SYNC & FIRESTORE TEST CARD
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusPresentBg),
                border = BorderStroke(1.2.dp, LocalAppColors.current.statusPresentBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Otomatik yedekleme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LocalAppColors.current.statusPresentFg)
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = LocalAppColors.current.statusPresentBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = LocalAppColors.current.tertiary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Açık: İnternet olduğunda bilgileriniz kendiliğinden yedeklenir",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LocalAppColors.current.statusPresentFg
                            )
                        }
                    }

                    Text(
                        "Personel, yoklama, maaş, avans, fason, gelir ve gider bilgileriniz internete yedeklenir. Telefonunuz kaybolsa veya değişse bile bilgileriniz kaybolmaz.",
                        fontSize = 12.sp,
                        color = LocalAppColors.current.statusPresentFg,
                        lineHeight = 16.sp
                    )

                    if (isSyncingAllData) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = LocalAppColors.current.statusPresentBg,
                            border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = LocalAppColors.current.tertiary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = syncStatusMessage ?: "Bulut eşitlemesi devam ediyor...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalAppColors.current.statusPresentFg
                                )
                            }
                        }
                    }

                    // 1. Master Bulk Sync: Tüm Verileri Buluta Yedekle
                    Button(
                        onClick = { viewModel.syncAllDataToCloud() },
                        enabled = !isSyncingAllData,
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sync_all_data_to_cloud_btn")
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tüm Verileri Buluta Yedekle", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    // 2. Secondary Quick Sync for Employees only
                    OutlinedButton(
                        onClick = { viewModel.syncAllEmployeesToCloud() },
                        enabled = !isSyncingAllData,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalAppColors.current.statusPresentFg),
                        border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sync_employees_only_btn")
                    ) {
                        Icon(Icons.Default.PeopleAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Yalnızca Personelleri Eşitle", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Work Hours & Shift Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mesai Saatleri & Vardiya", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = shiftStartTime,
                            onValueChange = { shiftStartTime = it },
                            label = { Text("Mesai Başlangıç") },
                            placeholder = { Text("08:30") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("shift_start_input")
                        )

                        OutlinedTextField(
                            value = shiftEndTime,
                            onValueChange = { shiftEndTime = it },
                            label = { Text("Mesai Bitiş") },
                            placeholder = { Text("18:30") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("shift_end_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = lunchBreakMinutes,
                            onValueChange = { lunchBreakMinutes = it },
                            label = { Text("Öğle & Mola (dk)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = gracePeriodMinutes,
                            onValueChange = { gracePeriodMinutes = it },
                            label = { Text("Geç payı (dk)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Daily calculated net hours badge
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = PrimaryContainerSleek,
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Günlük Net Çalışma: ${String.format(java.util.Locale.US, "%.1f", dailyHours)} Saat (Mola düşülmüş)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = OnPrimaryContainerSleek
                            )
                        }
                    }
                }
            }

            // Weekly Work Days Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Haftanın Çalışma Günleri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    // Quick presets (Pzt-Cum vs Pzt-Cmt)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selectedDays == setOf(1, 2, 3, 4, 5)) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (selectedDays == setOf(1, 2, 3, 4, 5)) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { selectedDays = setOf(1, 2, 3, 4, 5) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                Text(
                                    "5 Gün (Pzt - Cum)",
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedDays == setOf(1, 2, 3, 4, 5)) Color.White else TextPrimarySleek
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selectedDays == setOf(1, 2, 3, 4, 5, 6)) PrimarySleek else SurfaceVariantSleek,
                            border = BorderStroke(1.dp, if (selectedDays == setOf(1, 2, 3, 4, 5, 6)) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { selectedDays = setOf(1, 2, 3, 4, 5, 6) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                Text(
                                    "6 Gün (Pzt - Cmt)",
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedDays == setOf(1, 2, 3, 4, 5, 6)) Color.White else TextPrimarySleek
                                )
                            }
                        }
                    }

                    // Individual day selector chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        daysOfWeek.forEach { (dow, name) ->
                            val isSelected = selectedDays.contains(dow)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimarySleek else SurfaceVariantSleek)
                                    .border(1.dp, if (isSelected) PrimarySleek else OutlineSleek, CircleShape)
                                    .clickable {
                                        selectedDays = if (isSelected) {
                                            if (selectedDays.size > 1) selectedDays - dow else selectedDays
                                        } else {
                                            selectedDays + dow
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextSecondarySleek
                                )
                            }
                        }
                    }
                }
            }

            // Salary & Deduction Rules Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Maaş & Kesinti Kuralları", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = standardWorkDays,
                            onValueChange = { standardWorkDays = it },
                            label = { Text("Aylık Standart Gün") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = overtimeMultiplier,
                            onValueChange = { overtimeMultiplier = it },
                            label = { Text("Mesai çarpanı") },
                            placeholder = { Text("1.5") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Geç Kalma Süresi Maaştan Kesilsin", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                            Text("Personelin geç kaldığı dakikalar maaşından otomatik orantılı düşülür", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Switch(
                            checked = deductLate,
                            onCheckedChange = { deductLate = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimarySleek,
                                uncheckedThumbColor = TextSecondarySleek,
                                uncheckedTrackColor = SurfaceVariantSleek
                            )
                        )
                    }

                    HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Erken Çıkış Süresi Maaştan Kesilsin", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                            Text("Personelin erken çıktığı dakikalar maaşından otomatik düşülür", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Switch(
                            checked = deductEarly,
                            onCheckedChange = { deductEarly = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimarySleek,
                                uncheckedThumbColor = TextSecondarySleek,
                                uncheckedTrackColor = SurfaceVariantSleek
                            )
                        )
                    }

                    HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Resmi tatil çalışmasına ek ücret öde", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                            Text("İş Kanunu md.47 gereği resmi tatil çalışmasında +1 günlük ücret eklenir", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Switch(
                            checked = payExtraForHolidayWork,
                            onCheckedChange = { payExtraForHolidayWork = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimarySleek,
                                uncheckedThumbColor = TextSecondarySleek,
                                uncheckedTrackColor = SurfaceVariantSleek
                            ),
                            modifier = Modifier.testTag("holiday_extra_pay_switch")
                        )
                    }
                }
            }

            // Monthly Salary Payment Day & Reminder Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aylık Maaş Ödeme Günü & Bildirim", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }

                    Text(
                        text = "Atölyenizde çalışanların maaş ödemelerinin yapıldığı tarihi belirleyin. Sistem bu tarihten 1 gün önce ('Yarın maaş günü') ve o gün ('Bugün maaş günü') uygulamaya girdiğinizde sizi otomatik uyarır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySleek,
                        lineHeight = 18.sp
                    )

                    OutlinedTextField(
                        value = salaryPaymentDay,
                        onValueChange = { input ->
                            val num = input.filter { it.isDigit() }
                            if (num.isEmpty() || (num.toIntOrNull() in 1..31)) {
                                salaryPaymentDay = num
                            }
                        },
                        label = { Text("Her Ayın Maaş Ödeme Günü (1 - 31)") },
                        placeholder = { Text("5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("salary_payment_day_input")
                    )

                    // Quick Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 5, 10, 15, 25, 30).forEach { day ->
                            val isSel = salaryPaymentDay == day.toString()
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = if (isSel) PrimarySleek else SurfaceVariantSleek,
                                border = BorderStroke(1.dp, if (isSel) PrimarySleek else OutlineSleek.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { salaryPaymentDay = day.toString() }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = "${day}.",
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) Color.White else TextPrimarySleek
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Maaş Hatırlatıcı Bildirimi", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                            Text("1 gün öncesinde ve maaş ödeme gününde ana ekranda uyarı göster", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Switch(
                            checked = salaryReminderEnabled,
                            onCheckedChange = { salaryReminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimarySleek,
                                uncheckedThumbColor = TextSecondarySleek,
                                uncheckedTrackColor = SurfaceVariantSleek
                            )
                        )
                    }
                }
            }

            // 👨‍🔧 ATÖLYE USTASI / PUANTÖR YETKİLENDİRMESİ (SADECE YOKLAMA ERİŞİMİ)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, PrimarySleek.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth().testTag("foreman_settings_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = PrimaryContainerSleek,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Engineering,
                                        contentDescription = null,
                                        tint = PrimarySleek,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Atölye Ustası / Puantör Yetkisi",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    "Kısıtlı Usta Girişi (Sadece Yoklama)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondarySleek
                                )
                            }
                        }

                        Switch(
                            checked = foremanAccessEnabled,
                            onCheckedChange = { foremanAccessEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimarySleek,
                                uncheckedThumbColor = TextSecondarySleek,
                                uncheckedTrackColor = SurfaceVariantSleek
                            ),
                            modifier = Modifier.testTag("foreman_access_switch")
                        )
                    }

                    // Security Explanation Banner
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = LocalAppColors.current.statusLeaveBg,
                        border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = LocalAppColors.current.statusLeaveFg,
                                modifier = Modifier.size(20.dp).padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Usta Kısıtlı Yetkilendirme Kuralı:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = LocalAppColors.current.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Aşağıya gireceğiniz e-posta ile giriş yapıldığında, usta SADECE Günlük Yoklama (Geldi/Gelmeyen/Mesai) ekranına erişebilir. Personel maaşları, fason kârları, dükkan gelir-giderleri ve sistem ayarları ustaya gizlenir.",
                                    fontSize = 11.5.sp,
                                    color = LocalAppColors.current.statusLeaveFg,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Foreman Email Field
                    OutlinedTextField(
                        value = foremanEmail,
                        onValueChange = { foremanEmail = it },
                        label = { Text("Yetkili Usta Google E-Posta Adresi") },
                        placeholder = { Text("ornek: usta.ahmet@gmail.com") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.AlternateEmail,
                                contentDescription = null,
                                tint = if (foremanEmail.isNotBlank()) PrimarySleek else TextSecondarySleek
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("foreman_email_input"),
                        shape = MaterialTheme.shapes.small
                    )

                    // Foreman Name & Phone Row
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = foremanName,
                            onValueChange = { foremanName = it },
                            label = { Text("Usta Adı Soyadı") },
                            placeholder = { Text("Ahmet Usta") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("foreman_name_input"),
                            shape = MaterialTheme.shapes.small
                        )

                        OutlinedTextField(
                            value = foremanPhone,
                            onValueChange = { foremanPhone = it },
                            label = { Text("Usta Telefonu") },
                            placeholder = { Text("05XX XXX XX XX") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("foreman_phone_input"),
                            shape = MaterialTheme.shapes.small
                        )
                    }

                    if (foremanEmail.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = PrimaryContainerSleek.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth().testTag("foreman_info_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimarySleek)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tanımlanan usta, telefonundaki uygulamada bu Google hesabıyla (${foremanEmail.trim()}) giriş yaptığında doğrudan 'Sadece Yoklama' moduna yönlendirilir.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnPrimaryContainerSleek,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 💼 SECTION 5: Mali Müşavir & Muhasebeci Entegrasyonu
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accountant_settings_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantSleek),
                border = BorderStroke(1.dp, if (accountantEmail.isNotBlank()) LocalAppColors.current.tertiary.copy(alpha = 0.5f) else Color.Transparent)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(LocalAppColors.current.tertiary.copy(alpha = 0.12f), MaterialTheme.shapes.small),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Mali Müşavir & Muhasebeci",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = if (accountantAccessEnabled) "Muhasebeci Erişimi Aktif" else "Erişim Kapalı",
                                    fontSize = 11.sp,
                                    color = if (accountantAccessEnabled) LocalAppColors.current.tertiary else TextSecondarySleek
                                )
                            }
                        }

                        Switch(
                            checked = accountantAccessEnabled,
                            onCheckedChange = { accountantAccessEnabled = it },
                            modifier = Modifier.testTag("accountant_access_switch")
                        )
                    }

                    // Explanatory Information Callout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LocalAppColors.current.statusPresentBg, MaterialTheme.shapes.small)
                            .border(1.dp, LocalAppColors.current.statusPresentBorder, MaterialTheme.shapes.small)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = LocalAppColors.current.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Muhasebeci Entegrasyonu Nasıl Çalışır?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = LocalAppColors.current.statusPresentFg
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Muhasebecinizin Gmail adresini buraya kaydedin. Muhasebeciniz uygulamaya 'Muhasebeci Girişi' ile bağlandığında, atölyenizin aylık puantaj cetvellerine, SGK eksik gün raporlarına ve maaş icmallerine anında ulaşıp Excel (Luca/Zirve/Mikro uyumlu) olarak indirebilir.",
                                    fontSize = 11.5.sp,
                                    color = LocalAppColors.current.statusPresentFg,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Accountant Email Field
                    OutlinedTextField(
                        value = accountantEmail,
                        onValueChange = { accountantEmail = it },
                        label = { Text("Mali Müşavir / Muhasebeci Google E-Postası") },
                        placeholder = { Text("ornek: muhasebeci.ahmet@gmail.com") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.AlternateEmail,
                                contentDescription = null,
                                tint = if (accountantEmail.isNotBlank()) LocalAppColors.current.tertiary else TextSecondarySleek
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("accountant_email_input"),
                        shape = MaterialTheme.shapes.small
                    )

                    // Accountant Name & Phone Row
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = accountantName,
                            onValueChange = { accountantName = it },
                            label = { Text("Müşavir / Muhasebeci Adı") },
                            placeholder = { Text("SMMM Mehmet Bey") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("accountant_name_input"),
                            shape = MaterialTheme.shapes.small
                        )

                        OutlinedTextField(
                            value = accountantPhone,
                            onValueChange = { accountantPhone = it },
                            label = { Text("Telefon") },
                            placeholder = { Text("05XX XXX XX XX") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("accountant_phone_input"),
                            shape = MaterialTheme.shapes.small
                        )
                    }

                    if (accountantEmail.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = LocalAppColors.current.statusPresentBg.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, LocalAppColors.current.tertiary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth().testTag("accountant_info_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp), tint = LocalAppColors.current.statusPresentFg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tanımlanan mali müşavir, uygulamada bu Google hesabıyla (${accountantEmail.trim()}) giriş yaptığında doğrudan 'Mali Müşavir Portalı'na yönlendirilir.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalAppColors.current.statusPresentFg,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            } // patron ayarları sonu

            // 🔐 GÜVENLİK (KVKK & Biyometrik Kilit)
            if (!isForeman) {
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.surfaceContainerLow,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_security_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.primaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = appColors.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Güvenlik",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "KVKK kapsamında T.C. Kimlik ve IBAN koruması",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Uygulama kilidi (parmak izi / yüz / cihaz PIN'i)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "Uygulama 30 sn'den uzun arka planda kaldığında tekrar doğrulama ister",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.textSecondary
                            )
                        }
                        Switch(
                            checked = appLockEnabled,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (enabled && !BiometricLockHelper.canAuthenticate(context)) {
                                    Toast.makeText(
                                        context,
                                        "Cihazda parmak izi, yüz tanıma veya PIN/desen kilidi tanımlı değil.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    viewModel.setAppLockEnabled(enabled)
                                }
                            },
                            modifier = Modifier.testTag("settings_app_lock_switch")
                        )
                    }
                }
            }

            if (!isAccountant) {
            // 💾 VERİ (Tam JSON Yedekleme ve Geri Yükleme)
            AppCard(
                shape = CardShape,
                containerColor = appColors.surfaceContainerLow,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_data_backup_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = appColors.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = appColors.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Veri",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = appColors.textPrimary
                        )
                        Text(
                            text = "Bütün bilgilerin yedeğini dosya olarak alın veya geri yükleyin",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isBackingUp) {
                                isBackingUp = true
                                viewModel.exportFullBackup(context) { result ->
                                    isBackingUp = false
                                    result.onSuccess { file ->
                                        BackupManager.shareBackupFile(context, file)
                                    }.onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.message ?: "Yedek oluşturulamadı.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        },
                        enabled = !isBackingUp && !isRestoring,
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_export_backup_btn")
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBackingUp) "Hazırlanıyor..." else "Yedek al",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            restoreDocumentLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        enabled = !isBackingUp && !isRestoring,
                        shape = PillShape,
                        border = BorderStroke(1.dp, appColors.primary),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_restore_backup_btn")
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRestoring) "Yükleniyor..." else "Yedeği yükle",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = appColors.primary,
                            maxLines = 2
                        )
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    val updatedSettings = currentSettings.copy(
                        companyName = companyName.trim().ifBlank { "Tekstil Atölyesi" },
                        workDaysOfWeek = selectedDays.sorted().joinToString(","),
                        shiftStartTime = shiftStartTime.trim().ifBlank { "08:30" },
                        shiftEndTime = shiftEndTime.trim().ifBlank { "18:30" },
                        lunchBreakMinutes = lunchBreakMinutes.toIntOrNull() ?: 60,
                        gracePeriodMinutes = gracePeriodMinutes.toIntOrNull() ?: 5,
                        overtimeMultiplier = overtimeMultiplier.toDoubleOrNull() ?: 1.5,
                        monthlyStandardWorkDays = standardWorkDays.toIntOrNull() ?: 26,
                        deductLateArrivals = deductLate,
                        deductEarlyLeaves = deductEarly,
                        payExtraForHolidayWork = payExtraForHolidayWork,
                        salaryPaymentDay = (salaryPaymentDay.toIntOrNull() ?: 5).coerceIn(1, 31),
                        salaryPaymentReminderEnabled = salaryReminderEnabled,
                        foremanEmail = foremanEmail.trim(),
                        foremanName = foremanName.trim(),
                        foremanPhone = foremanPhone.trim(),
                        foremanAccessEnabled = foremanAccessEnabled,
                        accountantEmail = accountantEmail.trim(),
                        accountantName = accountantName.trim(),
                        accountantPhone = accountantPhone.trim(),
                        accountantAccessEnabled = accountantAccessEnabled
                    )
                    viewModel.saveSettings(updatedSettings)
                    Toast.makeText(context, "Vardiya, çalışma, maaş, usta ve muhasebeci ayarları kaydedildi!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("save_settings_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ayarları Kaydet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            } // yedek + kaydet sonu

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSubscriptionDialog) {
        SubscriptionManagementDialog(
            userAccount = userAccount,
            viewModel = viewModel,
            onDismiss = { showSubscriptionDialog = false }
        )
    }

    if (showReferralDialog) {
        ReferralDialog(
            viewModel = viewModel,
            onDismiss = { showReferralDialog = false }
        )
    }

    if (showAuditLogDialog) {
        AuditLogDialog(
            viewModel = viewModel,
            onDismiss = { showAuditLogDialog = false }
        )
    }

    val preview = pendingRestorePreview
    val restoreUri = pendingRestoreUri
    if (preview != null && restoreUri != null) {
        val nonZeroTables = remember(preview) {
            preview.tableCounts.filterValues { it > 0 }
        }
        AlertDialog(
            onDismissRequest = {
                pendingRestorePreview = null
                pendingRestoreUri = null
            },
            title = {
                Text(
                    text = "Yedekten Geri Yükleme Onayı",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Yedek Tarihi: ${preview.createdAtIso.ifBlank { "-" }}\nSürüm: ${preview.appVersion} • Toplam ${preview.totalRecords} kayıt",
                        style = MaterialTheme.typography.bodySmall,
                        color = appColors.textSecondary
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = appColors.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (nonZeroTables.isEmpty()) {
                                Text("Yedek dosyasında kayıt bulunamadı.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                nonZeroTables.forEach { (table, count) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(table, style = MaterialTheme.typography.labelMedium, color = appColors.textPrimary)
                                        Text("$count kayıt", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = appColors.primary)
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "Onayladığınızda mevcut verilerinizin otomatik yedeği cihaz içine kaydedildikten sonra bu yedek geri yüklenecektir.",
                        style = MaterialTheme.typography.labelSmall,
                        color = appColors.accentAmber
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetUri = restoreUri
                        pendingRestorePreview = null
                        pendingRestoreUri = null
                        isRestoring = true
                        viewModel.confirmRestoreBackup(context, targetUri) { result ->
                            isRestoring = false
                            result.onSuccess {
                                Toast.makeText(context, "Yedek başarıyla geri yüklendi!", Toast.LENGTH_LONG).show()
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "Geri yükleme başarısız oldu.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Geri Yükle")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingRestorePreview = null
                        pendingRestoreUri = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("İptal")
                }
            }
        )
    }
}

