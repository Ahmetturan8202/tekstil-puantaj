package com.example

import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Payments
import com.example.ui.components.AppUpdateAutoChecker
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UserRole
import com.example.ui.components.AppOnboardingTutorialDialog
import com.example.ui.components.KvkkConsentDialog
import com.example.ui.components.SubscriptionManagementDialog
import com.example.ui.components.SubscriptionTopBanner
import com.example.util.BiometricLockHelper
import com.example.widget.AttendanceGlanceWidget
import com.example.ui.screens.AccountantPortalScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyAttendanceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmployeeManagementScreen
import com.example.ui.screens.MonthlyPuantajScreen
import com.example.ui.screens.OnboardingSetupScreen
import com.example.ui.screens.PortalSelectionScreen
import com.example.ui.screens.ProductionProfitScreen
import com.example.ui.screens.SalaryReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubscriptionPaywallScreen
import com.example.ui.theme.DialogShape
import com.example.ui.theme.FloatingNavShape
import com.example.ui.components.stitchedBorder
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PillShape
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : FragmentActivity() {
    private val pendingOpenTabState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingOpenTabState.value = intent?.getStringExtra(AttendanceGlanceWidget.EXTRA_OPEN_TAB)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        setContent {
            val attendanceViewModel: AttendanceViewModel = viewModel()
            val themeMode by attendanceViewModel.themeMode.collectAsStateWithLifecycle()
            val dynamicColor by attendanceViewModel.dynamicColorEnabled.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { isDarkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { isDarkTheme }
                )
                onDispose {}
            }

            val textScale by attendanceViewModel.textScale.collectAsStateWithLifecycle()
            val baseDensity = androidx.compose.ui.platform.LocalDensity.current
            MyApplicationTheme(
                darkTheme = isDarkTheme,
                dynamicColor = dynamicColor
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                        density = baseDensity.density,
                        fontScale = baseDensity.fontScale * textScale
                    )
                ) {
                    AppRootNavigation(
                        viewModel = attendanceViewModel,
                        pendingOpenTab = pendingOpenTabState.value,
                        onConsumeOpenTab = { pendingOpenTabState.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingOpenTabState.value = intent.getStringExtra(AttendanceGlanceWidget.EXTRA_OPEN_TAB)
    }
}

@Composable
fun AppRootNavigation(
    viewModel: AttendanceViewModel,
    pendingOpenTab: String? = null,
    onConsumeOpenTab: () -> Unit = {}
) {
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val needsOnboarding by viewModel.needsOnboarding.collectAsStateWithLifecycle()
    val isForemanMode by viewModel.isForemanMode.collectAsStateWithLifecycle()
    val isAccountantMode by viewModel.isAccountantMode.collectAsStateWithLifecycle()
    val showPortalSelection by viewModel.showPortalSelection.collectAsStateWithLifecycle()
    val authenticatedGoogleUser by viewModel.authenticatedGoogleUser.collectAsStateWithLifecycle()
    val firebaseSignedIn by viewModel.firebaseSignedIn.collectAsStateWithLifecycle()
    val appLockEnabled by viewModel.appLockEnabled.collectAsStateWithLifecycle()
    val kvkkAccepted by viewModel.kvkkAccepted.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val lifecycleOwner = LocalLifecycleOwner.current

    var lastBackgroundAt by remember { mutableStateOf(0L) }
    var isAppLocked by remember { mutableStateOf(false) }

    // Widget deep-link routing ("DAILY_ATTENDANCE")
    LaunchedEffect(pendingOpenTab, userAccount, isAccountantMode) {
        if (pendingOpenTab == AttendanceGlanceWidget.TAB_DAILY_ATTENDANCE && userAccount != null) {
            if (!isAccountantMode) {
                viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
            }
            onConsumeOpenTab()
        }
    }

    // 30 saniyeden uzun arka plan sonrası Patron ve Muhasebeci için biyometrik kilit
    DisposableEffect(lifecycleOwner, appLockEnabled, userRole, userAccount) {
        val observer = LifecycleEventObserver { _, event ->
            val roleProtected = userRole == UserRole.PATRON || userRole == UserRole.MUHASEBECI
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    lastBackgroundAt = SystemClock.elapsedRealtime()
                }
                Lifecycle.Event.ON_START -> {
                    if (appLockEnabled && userAccount != null && roleProtected && lastBackgroundAt > 0L) {
                        val elapsed = SystemClock.elapsedRealtime() - lastBackgroundAt
                        if (elapsed > BiometricLockHelper.LOCK_TIMEOUT_MS) {
                            isAppLocked = true
                        }
                    }
                    lastBackgroundAt = 0L
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isAppLocked) {
        if (isAppLocked && activity != null && BiometricLockHelper.canAuthenticate(activity)) {
            BiometricLockHelper.authenticate(
                activity = activity,
                onSuccess = { isAppLocked = false },
                onError = { msg ->
                    if (msg.isNotBlank()) {
                        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    // Android 13+ (API 33) POST_NOTIFICATIONS runtime permission
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ -> }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Retrieve and register FCM token only after authentication
    LaunchedEffect(userAccount?.email, authenticatedGoogleUser?.uid) {
        if (userAccount == null && authenticatedGoogleUser == null) return@LaunchedEffect
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    if (!token.isNullOrBlank()) {
                        viewModel.registerFcmToken(token)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    // Firma (mal diktiren) girişi: atölye rollerinden bağımsız, kendi panelini açar
    val firmPrefs = remember { context.getSharedPreferences("firm_portal", android.content.Context.MODE_PRIVATE) }
    var firmPortalOpen by remember { mutableStateOf(firmPrefs.getBoolean("open", false)) }

    Box(modifier = Modifier.fillMaxSize()) {
        val currentAccount = userAccount
        when {
            // Firebase oturumu yoksa bulut verilerine erişilemez: önce Google ile giriş
            !firebaseSignedIn -> {
                AuthScreen(viewModel = viewModel)
            }
            firmPortalOpen -> {
                com.example.ui.components.FirmPortalScreen(onExit = {
                    firmPrefs.edit().putBoolean("open", false).apply()
                    firmPortalOpen = false
                    viewModel.openPortalSelection()
                })
            }
            // Portal Selection Screen (Ana Kapı): Shown after Google Sign-In before redirecting
            showPortalSelection || (authenticatedGoogleUser != null && currentAccount == null && !needsOnboarding) -> {
                PortalSelectionScreen(viewModel = viewModel, onOpenFirmPortal = {
                    firmPrefs.edit().putBoolean("open", true).apply()
                    firmPortalOpen = true
                })
            }
            // User chosen to create new account / onboarding for a specific role
            needsOnboarding -> {
                OnboardingSetupScreen(viewModel = viewModel)
            }
            // User must sign in with Google Account
            currentAccount == null -> {
                AuthScreen(viewModel = viewModel)
            }
            // Step 3: If user is Foreman ('Yetkili Usta'), they NEVER see the paywall screen
            isForemanMode -> {
                TekstilYoklamaApp(
                    viewModel = viewModel,
                    userAccount = currentAccount
                )
            }
            // Step 4: If user is Accountant ('Mali Müşavir'), they NEVER see the paywall screen
            isAccountantMode -> {
                TekstilYoklamaApp(
                    viewModel = viewModel,
                    userAccount = currentAccount
                )
            }
            // Step 5: For Workshop Owner (Patron), if 40-day free trial has expired AND no active subscription -> Show Paywall
            !currentAccount.hasFullAccess() -> {
                SubscriptionPaywallScreen(
                    viewModel = viewModel,
                    userAccount = currentAccount
                )
            }
            // Step 6: Patron has active access (either in 40-day trial or active subscription)
            else -> {
                TekstilYoklamaApp(
                    viewModel = viewModel,
                    userAccount = currentAccount
                )
            }
        }

        if (currentAccount != null && !kvkkAccepted) {
            KvkkConsentDialog(
                onAccept = { viewModel.acceptKvkkConsent() }
            )
        }

        if (isAppLocked) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("biometric_lock_overlay"),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Uygulama Kilitli",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Uygulama Kilitli",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "KVKK kapsamında personel ve özlük verilerini korumak için kimliğinizi doğrulayın.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalAppColors.current.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (activity != null && BiometricLockHelper.canAuthenticate(activity)) {
                                BiometricLockHelper.authenticate(
                                    activity = activity,
                                    onSuccess = { isAppLocked = false },
                                    onError = { msg ->
                                        if (msg.isNotBlank()) {
                                            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            } else {
                                isAppLocked = false
                            }
                        },
                        shape = PillShape,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("unlock_biometric_button")
                    ) {
                        Text(
                            text = "Kilidi Aç",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private data class FloatingNavItem(
    val tab: AppNavTab?,
    val icon: ImageVector,
    val label: String,
    val testTag: String,
    val action: String? = null
)

@Composable
private fun FloatingPillBottomBar(
    items: List<FloatingNavItem>,
    selectedTab: AppNavTab,
    activeContainerColor: Color,
    activeContentColor: Color,
    inactiveContentColor: Color,
    barTestTag: String,
    moreSelected: Boolean = false,
    onAction: (String) -> Unit = {},
    onSelect: (AppNavTab) -> Unit
) {
    val appColors = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    // Alt menu: her sekmenin ikonu ve adi her zaman gorunur.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(barTestTag),
        contentAlignment = Alignment.Center
    ) {
        // Sade: buzlu cam gibi açık hap menü, ince çizgi; seçili sekme mavi
        Surface(
            shape = FloatingNavShape,
            color = if (appColors.isDark) appColors.surfaceContainerHigh.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.96f),
            shadowElevation = 10.dp,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, appColors.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                items.forEach { item ->
                    val isSelected = (item.tab != null && selectedTab == item.tab) || (item.action == "more" && moreSelected)
                    val iconScale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
                        label = "nav_scale"
                    )
                    val indicator by animateColorAsState(
                        targetValue = if (isSelected) appColors.primaryContainer else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_indicator"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) appColors.primary else appColors.textSecondary,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_tint"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(indicator)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (item.action != null) onAction(item.action) else item.tab?.let(onSelect)
                            }
                            .padding(vertical = 6.dp, horizontal = 0.dp)
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(24.dp).graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            // Alt menu yazisi buyuk yazi ayarindan etkilenmez, tasma olmaz
                            fontSize = with(androidx.compose.ui.platform.LocalDensity.current) { 10.dp.toSp() },
                            lineHeight = with(androidx.compose.ui.platform.LocalDensity.current) { 13.dp.toSp() },
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun TekstilYoklamaApp(
    viewModel: AttendanceViewModel,
    userAccount: com.example.data.model.UserAccountEntity? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val appColors = LocalAppColors.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isForemanMode by viewModel.isForemanMode.collectAsStateWithLifecycle()
    val isAccountantMode by viewModel.isAccountantMode.collectAsStateWithLifecycle()
    val showOnboardingTutorial by viewModel.showOnboardingTutorial.collectAsStateWithLifecycle()
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var showJobMarket by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler {
        when {
            !isForemanMode && !isAccountantMode && currentTab != AppNavTab.DASHBOARD -> {
                viewModel.setTab(AppNavTab.DASHBOARD)
            }
            isAccountantMode && currentTab != AppNavTab.ACCOUNTANT_PORTAL -> {
                viewModel.setTab(AppNavTab.ACCOUNTANT_PORTAL)
            }
            else -> {
                showExitConfirmDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.billingManager.billingEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        topBar = {
            if (!isForemanMode && !isAccountantMode) {
                val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()
                val abonelikDurumu by viewModel.abonelikDurumu.collectAsStateWithLifecycle()
                val now = System.currentTimeMillis()
                val isSubValid = isPremiumUser || (abonelikDurumu == "Premium") || (userAccount?.isSubscriptionValid(now) == true)
                if (!isSubValid) {
                    SubscriptionTopBanner(
                        userAccount = userAccount,
                        onOpenDetails = { showSubscriptionDialog = true },
                        onPurchaseClick = {
                            viewModel.executeGooglePlayPurchase(activity)
                        }
                    )
                }
            }
        },
        bottomBar = {
            when {
                isForemanMode -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = FloatingNavShape,
                            color = appColors.surfaceContainerHigh,
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = appColors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Usta girişi: sadece yoklama alabilirsiniz",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = appColors.textSecondary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                isAccountantMode -> {
                    val accountantItems = remember {
                        listOf(
                            FloatingNavItem(
                                tab = AppNavTab.ACCOUNTANT_PORTAL,
                                icon = Icons.Default.Dashboard,
                                label = "Atölyeler",
                                testTag = "accountant_nav_tab_accountant_portal"
                            ),
                            FloatingNavItem(
                                tab = AppNavTab.MONTHLY_PUANTAJ,
                                icon = Icons.Default.DateRange,
                                label = "Puantaj",
                                testTag = "accountant_nav_tab_monthly_puantaj"
                            ),
                            FloatingNavItem(
                                tab = AppNavTab.SALARY_REPORT,
                                icon = Icons.Default.Calculate,
                                label = "Maaş",
                                testTag = "accountant_nav_tab_salary_report"
                            ),
                            FloatingNavItem(
                                tab = AppNavTab.EMPLOYEES,
                                icon = Icons.Default.People,
                                label = "Personel",
                                testTag = "accountant_nav_tab_employees"
                            )
                        )
                    }
                    FloatingPillBottomBar(
                        items = accountantItems,
                        selectedTab = currentTab,
                        activeContainerColor = appColors.tertiaryContainer,
                        activeContentColor = appColors.onTertiaryContainer,
                        inactiveContentColor = appColors.textSecondary,
                        barTestTag = "accountant_bottom_nav_bar",
                        onSelect = { viewModel.setTab(it) }
                    )
                }
                else -> {
                    val patronItems = remember {
                        listOf(
                            FloatingNavItem(AppNavTab.DASHBOARD, Icons.Default.Home, "Ana Sayfa", "nav_tab_dashboard"),
                            FloatingNavItem(AppNavTab.DAILY_ATTENDANCE, Icons.Default.AssignmentTurnedIn, "Yoklama", "nav_tab_daily_attendance"),
                            FloatingNavItem(AppNavTab.BATCH_PRODUCTION, Icons.Default.PrecisionManufacturing, "Fason", "nav_tab_batch_production"),
                            FloatingNavItem(null, Icons.Default.Storefront, "İlanlar", "nav_tab_job_market", action = "market"),
                            FloatingNavItem(null, Icons.Default.MoreHoriz, "Daha fazla", "nav_tab_more", action = "more")
                        )
                    }
                    // Daha fazla menüsünde açılan ekranlar seçiliyken "Daha fazla" sekmesi vurgulanır
                    val moreTabs = remember { setOf(AppNavTab.MONTHLY_PUANTAJ, AppNavTab.SALARY_REPORT, AppNavTab.EMPLOYEES, AppNavTab.SETTINGS) }
                    FloatingPillBottomBar(
                        items = patronItems,
                        selectedTab = currentTab,
                        activeContainerColor = appColors.primaryContainer,
                        activeContentColor = appColors.onPrimaryContainer,
                        inactiveContentColor = appColors.textSecondary,
                        barTestTag = "bottom_nav_bar",
                        moreSelected = currentTab in moreTabs,
                        onAction = { a -> if (a == "market") showJobMarket = true else showMoreMenu = true },
                        onSelect = { viewModel.setTab(it) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (isForemanMode) {
                DailyAttendanceScreen(viewModel = viewModel)
            } else {
                val tabOrder = remember {
                    listOf(
                        AppNavTab.DASHBOARD,
                        AppNavTab.DAILY_ATTENDANCE,
                        AppNavTab.MONTHLY_PUANTAJ,
                        AppNavTab.BATCH_PRODUCTION,
                        AppNavTab.SALARY_REPORT,
                        AppNavTab.EMPLOYEES,
                        AppNavTab.ACCOUNTANT_PORTAL,
                        AppNavTab.SETTINGS,
                        AppNavTab.ADMIN_PANEL
                    )
                }
                // Muhasebeci yalnızca kendi sekmelerini görebilir (patron ana sayfası açılmaz)
                val accountantTabs = remember {
                    setOf(AppNavTab.ACCOUNTANT_PORTAL, AppNavTab.MONTHLY_PUANTAJ, AppNavTab.SALARY_REPORT, AppNavTab.EMPLOYEES, AppNavTab.SETTINGS)
                }
                val safeTab = if (isAccountantMode && currentTab !in accountantTabs) AppNavTab.ACCOUNTANT_PORTAL else currentTab
                AnimatedContent(
                    targetState = safeTab,
                    transitionSpec = {
                        val initialIdx = tabOrder.indexOf(initialState)
                        val targetIdx = tabOrder.indexOf(targetState)
                        val forward = targetIdx >= initialIdx
                        // Sakin geçiş: hafif kayma + solma + çok az büyüme (abartısız)
                        val ease = androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(280, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        val slideIn = slideInHorizontally(
                            animationSpec = ease,
                            initialOffsetX = { fullWidth -> if (forward) fullWidth / 12 else -fullWidth / 12 }
                        ) + fadeIn(animationSpec = androidx.compose.animation.core.tween(240, delayMillis = 40)) +
                            androidx.compose.animation.scaleIn(initialScale = 0.985f, animationSpec = androidx.compose.animation.core.tween(280))
                        val slideOut = slideOutHorizontally(
                            animationSpec = ease,
                            targetOffsetX = { fullWidth -> if (forward) -fullWidth / 16 else fullWidth / 16 }
                        ) + fadeOut(animationSpec = androidx.compose.animation.core.tween(160))
                        slideIn togetherWith slideOut
                    },
                    label = "tab_transition"
                ) { tab ->
                    when (tab) {
                        AppNavTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                        AppNavTab.DAILY_ATTENDANCE -> DailyAttendanceScreen(viewModel = viewModel)
                        AppNavTab.MONTHLY_PUANTAJ -> MonthlyPuantajScreen(viewModel = viewModel)
                        AppNavTab.BATCH_PRODUCTION -> ProductionProfitScreen(viewModel = viewModel)
                        AppNavTab.SALARY_REPORT -> SalaryReportScreen(viewModel = viewModel)
                        AppNavTab.EMPLOYEES -> EmployeeManagementScreen(viewModel = viewModel)
                        AppNavTab.ACCOUNTANT_PORTAL -> AccountantPortalScreen(viewModel = viewModel)
                        AppNavTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
                        AppNavTab.ADMIN_PANEL -> AdminPanelScreen(viewModel = viewModel, onNavigateBack = { viewModel.setTab(AppNavTab.DASHBOARD) })
                    }
                }
            }
        }
    }

    // Yeni surum varsa uygulama icinden guncelleme penceresi
    AppUpdateAutoChecker()

    if (showJobMarket) {
        val companySettings by viewModel.companySettings.collectAsStateWithLifecycle()
        com.example.ui.components.JobMarketDialog(companyName = companySettings.companyName, defaultPhone = "", onDismiss = { showJobMarket = false })
    }
    if (showMoreMenu) {
        com.example.ui.components.MoreMenuSheet(
            onPick = { s ->
                showMoreMenu = false
                when (s) {
                    com.example.ui.components.AppShortcut.ATTENDANCE -> viewModel.setTab(AppNavTab.DAILY_ATTENDANCE)
                    com.example.ui.components.AppShortcut.EMPLOYEES -> viewModel.setTab(AppNavTab.EMPLOYEES)
                    com.example.ui.components.AppShortcut.SALARY -> viewModel.setTab(AppNavTab.SALARY_REPORT)
                    com.example.ui.components.AppShortcut.PUANTAJ -> viewModel.setTab(AppNavTab.MONTHLY_PUANTAJ)
                    com.example.ui.components.AppShortcut.FASON -> viewModel.setTab(AppNavTab.BATCH_PRODUCTION)
                    com.example.ui.components.AppShortcut.SETTINGS -> viewModel.setTab(AppNavTab.SETTINGS)
                    com.example.ui.components.AppShortcut.JOB_MARKET -> showJobMarket = true
                    com.example.ui.components.AppShortcut.TUTORIAL -> viewModel.startOnboardingTutorial()
                    com.example.ui.components.AppShortcut.PORTAL -> viewModel.openPortalSelection()
                    else -> {
                        // Araçlar ana sayfadaki pencerelerde açılır
                        com.example.ui.components.AppActionBus.pending.value = s
                        viewModel.setTab(AppNavTab.DASHBOARD)
                    }
                }
            },
            onDismiss = { showMoreMenu = false }
        )
    }

    if (showSubscriptionDialog) {
        SubscriptionManagementDialog(
            userAccount = userAccount,
            viewModel = viewModel,
            onDismiss = { showSubscriptionDialog = false }
        )
    }

    val showGooglePlayPaymentSheet by viewModel.showGooglePlayPaymentSheet.collectAsStateWithLifecycle()
    if (showGooglePlayPaymentSheet) {
        com.example.ui.components.GooglePlayBillingBottomSheet(viewModel = viewModel)
    }

    if (showOnboardingTutorial) {
        var showStepGuide by remember { mutableStateOf(false) }
        if (!showStepGuide) {
            com.example.ui.components.TutorialVideoDialog(
                onFinished = { viewModel.completeOnboardingTutorial() },
                onOpenGuide = { showStepGuide = true }
            )
        } else {
            AppOnboardingTutorialDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.completeOnboardingTutorial() }
            )
        }
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            containerColor = appColors.surface,
            title = {
                Text(
                    text = "Çıkış",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Uygulamadan çıkmak istediğinize emin misiniz?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        activity?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = PillShape,
                    modifier = Modifier.testTag("app_exit_confirm_btn")
                ) {
                    Text(
                        text = "Çıkış Yap",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitConfirmDialog = false },
                    shape = PillShape,
                    modifier = Modifier.testTag("app_exit_cancel_btn")
                ) {
                    Text(text = "İptal")
                }
            },
            shape = DialogShape,
            modifier = Modifier.testTag("app_exit_confirm_dialog")
        )
    }
}
