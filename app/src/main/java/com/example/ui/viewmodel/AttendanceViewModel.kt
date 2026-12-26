package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import java.io.File
import java.util.Locale
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.android.billingclient.api.Purchase
import com.example.billing.BillingManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.prepopulateDatabase
import com.example.data.model.AdjustmentType
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchOutputEntity
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.DailyAttendanceItem
import com.example.data.model.DashboardStatistics
import com.example.data.model.EmployeeEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.data.model.JobBatchWithProgress
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.MonthlyFinancialSummary
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.PendingGoogleUser
import com.example.data.model.ProfitComparisonAnalysis
import com.example.data.model.ReferralActionResult
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import com.example.data.model.SalaryAdjustmentEntity
import com.example.data.model.SalaryPaymentRecordEntity
import com.example.data.model.SalaryType
import com.example.data.model.TrendDirection
import com.example.data.model.UserAccountEntity
import com.example.data.repository.AttendanceRepository
import com.example.data.model.UserRole
import com.example.data.model.WorkshopEntity
import com.example.data.model.PatronNotificationItem
import com.example.service.TekstilFirebaseMessagingService
import com.example.util.AccessEvaluation
import com.example.util.AccountingExportHelper
import com.example.util.BackupManager
import com.example.util.BackupPreview
import com.example.util.BiometricLockHelper
import com.example.util.FcmNotificationDispatcher
import com.example.util.PasswordHasher
import com.example.util.TimeUtils
import com.example.util.TrialManager
import com.example.ui.theme.ThemeMode
import com.example.widget.AttendanceWidgetUpdater
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppNavTab(val title: String) {
    DASHBOARD("Özet"),
    DAILY_ATTENDANCE("Yoklama"),
    MONTHLY_PUANTAJ("Puantaj"),
    BATCH_PRODUCTION("Fason & Kâr"),
    SALARY_REPORT("Maaşlar"),
    EMPLOYEES("Personel"),
    SETTINGS("Ayarlar"),
    ADMIN_PANEL("Yönetici"),
    ACCOUNTANT_PORTAL("Müşavir Paneli")
}

data class AttendanceUndoSnapshot(
    val employeeId: Long,
    val employeeName: String,
    val date: String,
    val previousAttendance: AttendanceEntity?,
    val timestampMs: Long = System.currentTimeMillis()
)


class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        const val SUPER_ADMIN_EMAIL = "turanahmet8202@gmail.com"
    }

    private val sharedPrefs = application.getSharedPreferences("tekstil_puantaj_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getDatabase(application)
    private val repository = AttendanceRepository(database)
    val trialManager: TrialManager = repository.trialManager

    // Google Play Billing Manager
    val billingManager = BillingManager(
        context = application,
        scope = viewModelScope,
        onPurchaseSuccess = { purchase, productId ->
            handleGooglePlayPurchaseSuccess(purchase, productId)
        },
        onActiveSubscriptionsResult = { activePurchases ->
            handleActiveSubscriptionsReverified(activePurchases)
        }
    )

    private var userProfileListener: ListenerRegistration? = null
    private var patronNotificationListener: ListenerRegistration? = null
    private val seenNotificationIds = mutableSetOf<String>()
    private var hasReceivedInitialNotifications = false

    private val _patronNotifications = MutableStateFlow<List<PatronNotificationItem>>(emptyList())
    val patronNotifications: StateFlow<List<PatronNotificationItem>> = _patronNotifications.asStateFlow()

    private val _unreadNotificationCount = MutableStateFlow(0)
    val unreadNotificationCount: StateFlow<Int> = _unreadNotificationCount.asStateFlow()

    // Subscription & Premium State
    private val _isPremiumUser = MutableStateFlow(false)
    val isPremiumUser: StateFlow<Boolean> = _isPremiumUser.asStateFlow()

    private val _abonelikDurumu = MutableStateFlow("DENEME")
    val abonelikDurumu: StateFlow<String> = _abonelikDurumu.asStateFlow()

    // Current User Role: PATRON, USTA, MUHASEBECI (declared before init so init can inspect it)
    private val _userRole = MutableStateFlow<UserRole>(
        try {
            UserRole.valueOf(sharedPrefs.getString("saved_user_role", UserRole.PATRON.name) ?: UserRole.PATRON.name)
        } catch (_: Exception) {
            UserRole.PATRON
        }
    )
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    fun setUserRole(role: UserRole) {
        _userRole.value = role
        sharedPrefs.edit().putString("saved_user_role", role.name).apply()
    }

    // Strictly isolate Foreman (Usta) Mode: Only active if current selected role is USTA
    val isForemanMode: StateFlow<Boolean> = userRole.map { role ->
        role == UserRole.USTA
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    // Strictly isolate Accountant (Muhasebeci) Mode: Only active if current selected role is MUHASEBECI
    val isAccountantMode: StateFlow<Boolean> = userRole.map { role ->
        role == UserRole.MUHASEBECI
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    // Strictly isolate Patron Mode: Only active if current selected role is PATRON
    val isPatronMode: StateFlow<Boolean> = userRole.map { role ->
        role == UserRole.PATRON
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true
    )

    init {
        viewModelScope.launch {
            repository.userAccount.collect { account ->
                val now = System.currentTimeMillis()
                if (account?.isSubscriptionValid(now) == true || _abonelikDurumu.value == "Premium") {
                    _isPremiumUser.value = true
                }
            }
        }
        checkAndSyncUserProfileFromFirestore()
        if (_userRole.value == UserRole.PATRON && !FirebaseAuth.getInstance().currentUser?.uid.isNullOrBlank()) {
            startPatronNotificationListener()
        }
    }

    // Interactive Onboarding Tutorial State
    private val _showOnboardingTutorial = MutableStateFlow(false)
    val showOnboardingTutorial: StateFlow<Boolean> = _showOnboardingTutorial.asStateFlow()

    fun startOnboardingTutorial() {
        _showOnboardingTutorial.value = true
    }

    fun completeOnboardingTutorial() {
        _showOnboardingTutorial.value = false
        sharedPrefs.edit().putBoolean("tutorial_seen_v1", true).apply()
    }

    // Current selected navigation tab
    // Uygulama açılışında rolün kendi ekranıyla başla (muhasebeci/usta patron ana sayfasını görmesin)
    private val _currentTab = MutableStateFlow(
        when (_userRole.value) {
            UserRole.USTA -> AppNavTab.DAILY_ATTENDANCE
            UserRole.MUHASEBECI -> AppNavTab.ACCOUNTANT_PORTAL
            UserRole.PATRON -> AppNavTab.DASHBOARD
        }
    )
    val currentTab: StateFlow<AppNavTab> = _currentTab.asStateFlow()

    // Applied Promo Code for Discount on Subscription
    private val _appliedPromoCode = MutableStateFlow<com.example.data.model.PromoCodeEntity?>(null)
    val appliedPromoCode: StateFlow<com.example.data.model.PromoCodeEntity?> = _appliedPromoCode.asStateFlow()

    // All Promo Codes (Admin Flow)
    val allPromoCodes: StateFlow<List<com.example.data.model.PromoCodeEntity>> = repository.allPromoCodes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // All Workshops (Admin Flow)
    val allWorkshops: StateFlow<List<com.example.data.model.WorkshopEntity>> = repository.allWorkshops
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Selected Date for daily attendance (YYYY-MM-DD)
    private val _selectedDate = MutableStateFlow(TimeUtils.getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Selected Month for monthly reports (YYYY-MM)
    private val _selectedYearMonth = MutableStateFlow(TimeUtils.getCurrentYearMonth())
    val selectedYearMonth: StateFlow<String> = _selectedYearMonth.asStateFlow()

    // Filter department
    private val _selectedDepartmentFilter = MutableStateFlow<String?>("Tümü")
    val selectedDepartmentFilter: StateFlow<String?> = _selectedDepartmentFilter.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // User Account & Subscription
    val userAccount: StateFlow<UserAccountEntity?> = repository.userAccount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val paymentTransactions: StateFlow<List<PaymentTransactionEntity>> = repository.paymentTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val referralProfile: StateFlow<ReferralProfileEntity> = repository.referralProfile
        .flatMapLatest { profile ->
            if (profile != null) MutableStateFlow(profile)
            else MutableStateFlow(ReferralProfileEntity())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReferralProfileEntity()
        )

    val referralFriends: StateFlow<List<ReferralFriendEntity>> = repository.referralFriends
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val recentAuditLogs: StateFlow<List<AuditLogEntity>> = repository.recentAuditLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    // Real-time Access & 40-Day Trial Status Evaluation
    val accessEvaluation: StateFlow<AccessEvaluation> = repository.userAccount
        .map { account -> trialManager.evaluateAccess(account) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = trialManager.evaluateAccess(null)
        )

    // Company Settings
    val companySettings: StateFlow<CompanySettingsEntity> = repository.companySettings
        .flatMapLatest { settings ->
            MutableStateFlow(settings ?: CompanySettingsEntity())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CompanySettingsEntity()
        )

    // Onboarding & Multi-Account Data Isolation State
    private val _needsOnboarding = MutableStateFlow(false)
    val needsOnboarding: StateFlow<Boolean> = _needsOnboarding.asStateFlow()

    private val _pendingGoogleUser = MutableStateFlow<PendingGoogleUser?>(null)
    val pendingGoogleUser: StateFlow<PendingGoogleUser?> = _pendingGoogleUser.asStateFlow()

    private val _authenticatedGoogleUser = MutableStateFlow<PendingGoogleUser?>(
        sharedPrefs.getString("auth_google_email", null)?.let { savedEmail ->
            PendingGoogleUser(
                email = savedEmail,
                displayName = sharedPrefs.getString("auth_google_name", "") ?: "",
                photoUrl = sharedPrefs.getString("auth_google_photo", null),
                uid = sharedPrefs.getString("auth_google_uid", "") ?: ""
            )
        }
    )
    val authenticatedGoogleUser: StateFlow<PendingGoogleUser?> = _authenticatedGoogleUser.asStateFlow()

    // Firebase Auth oturumu: Firestore kuralları request.auth ister. Oturum yoksa kullanıcı
    // Google ile yeniden giriş ekranına yönlendirilir (eski sürümler Firebase'e hiç giriş yapmıyordu).
    private val _firebaseSignedIn = MutableStateFlow(
        runCatching { FirebaseAuth.getInstance().currentUser != null }.getOrDefault(false)
    )
    val firebaseSignedIn: StateFlow<Boolean> = _firebaseSignedIn.asStateFlow()

    init {
        runCatching {
            FirebaseAuth.getInstance().addAuthStateListener { auth ->
                _firebaseSignedIn.value = auth.currentUser != null
            }
        }
    }

    private val _showPortalSelection = MutableStateFlow(false)
    val showPortalSelection: StateFlow<Boolean> = _showPortalSelection.asStateFlow()

    private val _targetOnboardingRole = MutableStateFlow<UserRole>(UserRole.PATRON)
    val targetOnboardingRole: StateFlow<UserRole> = _targetOnboardingRole.asStateFlow()

    // Görünüm Tercihleri (Tema Modu & Dinamik Renk)
    private val _themeMode = MutableStateFlow(
        runCatching {
            ThemeMode.valueOf(sharedPrefs.getString("ui_theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        sharedPrefs.getBoolean("ui_dynamic_color", false)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        sharedPrefs.edit().putString("ui_theme_mode", mode.name).apply()
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        _dynamicColorEnabled.value = enabled
        sharedPrefs.edit().putBoolean("ui_dynamic_color", enabled).apply()
    }

    // Yazi boyutu: 1.0 normal, 1.15 buyuk, 1.3 cok buyuk
    private val _textScale = MutableStateFlow(sharedPrefs.getFloat("ui_text_scale", 1.0f))
    val textScale: StateFlow<Float> = _textScale.asStateFlow()

    fun setTextScale(scale: Float) {
        _textScale.value = scale
        sharedPrefs.edit().putFloat("ui_text_scale", scale).apply()
    }

    // Firebase Cloud Messaging (FCM) Token State
    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

    private fun saveActiveCompanyId(companyId: String) {
        val clean = companyId.trim().lowercase()
        if (clean.isNotBlank()) {
            sharedPrefs.edit().putString("active_company_id", clean).apply()
        }
    }

    /** Mesajlasma gibi sirket kapsamli ozellikler icin aktif sirket kimligi. */
    fun activeCompanyId(): String = resolveActiveCompanyId()

    private fun resolveActiveCompanyId(): String {
        val stored = sharedPrefs.getString("active_company_id", "")?.trim()?.lowercase().orEmpty()
        if (stored.isNotBlank()) return stored
        // If current user is Patron, their own email is the fallback companyId; never use Usta's email
        if (_userRole.value == UserRole.PATRON) {
            return userAccount.value?.email?.trim()?.lowercase().orEmpty()
        }
        return ""
    }

    fun startPatronNotificationListener() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrBlank() || _userRole.value != UserRole.PATRON) {
            return
        }
        patronNotificationListener?.remove()
        hasReceivedInitialNotifications = false

        try {
            val db = FirebaseFirestore.getInstance()
            patronNotificationListener = db.collection("notifications")
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("read", false)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("AttendanceVM", "Patron bildirim dinleyici hatası: ${error.message}")
                        // Fallback without orderBy in case composite index is missing
                        startPatronNotificationListenerFallback(uid)
                        return@addSnapshotListener
                    }
                    handleNotificationSnapshot(snapshot)
                }
        } catch (e: Exception) {
            Log.e("AttendanceVM", "Patron bildirim dinleyici başlatılamadı: ${e.message}")
        }
    }

    private fun startPatronNotificationListenerFallback(uid: String) {
        patronNotificationListener?.remove()
        try {
            patronNotificationListener = FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("read", false)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("AttendanceVM", "Patron bildirim yedek dinleyici hatası: ${error.message}")
                        return@addSnapshotListener
                    }
                    handleNotificationSnapshot(snapshot)
                }
        } catch (_: Exception) {}
    }

    private fun handleNotificationSnapshot(snapshot: com.google.firebase.firestore.QuerySnapshot?) {
        val docs = snapshot?.documents ?: return
        val items = docs.map { doc ->
            PatronNotificationItem(
                id = doc.id,
                title = doc.getString("title") ?: "Bildirim",
                body = doc.getString("body") ?: "",
                eventType = doc.getString("eventType") ?: "",
                companyId = doc.getString("companyId") ?: "",
                companyName = doc.getString("companyName") ?: "",
                senderName = doc.getString("senderName") ?: "",
                senderRole = doc.getString("senderRole") ?: "",
                timestamp = doc.getLong("timestamp") ?: 0L,
                read = doc.getBoolean("read") ?: false
            )
        }.sortedByDescending { it.timestamp }

        _patronNotifications.value = items
        _unreadNotificationCount.value = items.count { !it.read }

        if (hasReceivedInitialNotifications) {
            items.forEach { item ->
                if (!item.read && seenNotificationIds.add(item.id)) {
                    TekstilFirebaseMessagingService.showLocalNotification(
                        context = getApplication(),
                        title = item.title,
                        body = item.body,
                        notificationId = item.id.hashCode()
                    )
                }
            }
        } else {
            seenNotificationIds.addAll(items.map { it.id })
            hasReceivedInitialNotifications = true
        }
    }

    fun markNotificationRead(notificationId: String) {
        if (notificationId.isBlank()) return
        val updatedList = _patronNotifications.value.filterNot { it.id == notificationId }
        _patronNotifications.value = updatedList
        _unreadNotificationCount.value = updatedList.count { !it.read }
        try {
            FirebaseFirestore.getInstance()
                .collection("notifications")
                .document(notificationId)
                .update(
                    mapOf(
                        "read" to true,
                        "readAt" to FieldValue.serverTimestamp()
                    )
                )
        } catch (e: Exception) {
            Log.w("AttendanceVM", "Bildirim okundu işaretlenemedi: ${e.message}")
        }
    }

    fun markAllNotificationsRead() {
        val currentItems = _patronNotifications.value.filter { !it.read }
        if (currentItems.isEmpty()) return
        _patronNotifications.value = emptyList()
        _unreadNotificationCount.value = 0
        val db = FirebaseFirestore.getInstance()
        currentItems.forEach { item ->
            try {
                db.collection("notifications")
                    .document(item.id)
                    .update(
                        mapOf(
                            "read" to true,
                            "readAt" to FieldValue.serverTimestamp()
                        )
                    )
            } catch (_: Exception) {}
        }
    }

    private fun stopPatronNotificationListener() {
        patronNotificationListener?.remove()
        patronNotificationListener = null
        hasReceivedInitialNotifications = false
        seenNotificationIds.clear()
        _patronNotifications.value = emptyList()
        _unreadNotificationCount.value = 0
    }

    fun registerFcmToken(token: String) {
        if (token.isBlank()) return
        _fcmToken.value = token
        viewModelScope.launch {
            try {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid.isNullOrBlank()) {
                    Log.w("AttendanceVM", "FCM token kaydedilmedi: oturum uid yok")
                    return@launch
                }

                val tokenData = mapOf(
                    "fcmToken" to token,
                    "fcmUpdatedAt" to System.currentTimeMillis()
                )

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .set(tokenData, SetOptions.merge())
                Log.d("AttendanceVM", "FCM token Firestore'a kaydedildi (users/$uid)")
            } catch (e: Exception) {
                Log.e("AttendanceVM", "FCM token kaydedilemedi: ${e.message}")
            }
        }
    }

    fun completeDailyAttendanceAndNotify(context: Context, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val companyName = companySettings.value.companyName.ifBlank { "Tekstil Atölyesi" }
            val companyId = resolveActiveCompanyId()
            val totalCount = dailyAttendanceItems.value.size
            val presentCount = dailyAttendanceItems.value.count { it.attendance?.status == AttendanceStatus.PRESENT }

            logAction(
                actionType = "YOKLAMA_TAMAMLANDI",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - $date tarihli günlük yoklama tamamlandı ($presentCount/$totalCount personel)",
                targetItem = "Günlük Yoklama"
            )

            FcmNotificationDispatcher.notifyPatron(
                context = context,
                companyId = companyId,
                companyName = companyName,
                title = "Yoklama Tamamlandı",
                message = "$date tarihli günlük yoklama $currentUserName (Usta) tarafından tamamlandı. ($presentCount/$totalCount personel)",
                eventType = "ATTENDANCE_COMPLETED",
                senderName = currentUserName,
                senderRole = currentRoleName
            )

            onComplete?.invoke()
        }
    }

    fun openPortalSelection() {
        _showPortalSelection.value = true
        _needsOnboarding.value = false
    }

    fun closePortalSelection() {
        _showPortalSelection.value = false
    }

    fun setTargetOnboardingRole(role: UserRole) {
        _targetOnboardingRole.value = role
    }

    fun startOnboardingForRole(role: UserRole) {
        _targetOnboardingRole.value = role
        val googleUser = _authenticatedGoogleUser.value ?: _pendingGoogleUser.value
        if (googleUser != null) {
            _pendingGoogleUser.value = googleUser
        }
        _showPortalSelection.value = false
        _needsOnboarding.value = true
    }

    fun onGoogleSignInSuccess(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        uid: String? = null
    ) {
        val cleanEmail = email.trim().lowercase()
        val effectiveUid = uid?.trim()?.ifBlank { null }
            ?: FirebaseAuth.getInstance().currentUser?.uid
            ?: ("usr_" + cleanEmail.replace("@", "_at_").replace(".", "_"))

        val googleUser = PendingGoogleUser(
            email = cleanEmail,
            displayName = displayName,
            photoUrl = photoUrl,
            uid = effectiveUid
        )

        _authenticatedGoogleUser.value = googleUser
        _pendingGoogleUser.value = googleUser

        sharedPrefs.edit()
            .putString("auth_google_email", cleanEmail)
            .putString("auth_google_name", displayName)
            .putString("auth_google_photo", photoUrl ?: "")
            .putString("auth_google_uid", effectiveUid)
            .apply()

        _showPortalSelection.value = true
        _needsOnboarding.value = false
    }

    fun switchGoogleAccount() {
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {}
            try {
                val credentialManager = CredentialManager.create(getApplication())
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {}
            try {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                GoogleSignIn.getClient(getApplication(), gso).signOut()
            } catch (_: Exception) {}

            _authenticatedGoogleUser.value = null
            _pendingGoogleUser.value = null
            _showPortalSelection.value = false
            _needsOnboarding.value = false
            sharedPrefs.edit()
                .remove("auth_google_email")
                .remove("auth_google_name")
                .remove("auth_google_photo")
                .remove("auth_google_uid")
                .apply()
        }
    }

    private val _isCheckingUserInFirestore = MutableStateFlow(false)
    val isCheckingUserInFirestore: StateFlow<Boolean> = _isCheckingUserInFirestore.asStateFlow()

    private val _firestoreAccountantWorkshops = MutableStateFlow<List<WorkshopEntity>>(emptyList())

    val accountantWorkshops: StateFlow<List<WorkshopEntity>> = combine(
        allWorkshops,
        _firestoreAccountantWorkshops,
        userAccount
    ) { localList: List<WorkshopEntity>, cloudList: List<WorkshopEntity>, _ ->
        val merged = (cloudList + localList).distinctBy { it.workshopName.trim().lowercase() }
        if (merged.isNotEmpty()) merged else localList
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedWorkshopForAccountant = MutableStateFlow<WorkshopEntity?>(null)
    val selectedWorkshopForAccountant: StateFlow<WorkshopEntity?> = _selectedWorkshopForAccountant.asStateFlow()

    // Uygulama yeniden açıldığında (giriş ekranı olmadan) muhasebecinin atölye listesini ve
    // ustanın atölye verilerini buluttan tazele; aksi halde liste boş ya da eski kalıyordu.
    init {
        val authEmail = runCatching { FirebaseAuth.getInstance().currentUser?.email }.getOrNull()?.trim()?.lowercase()
        if (!authEmail.isNullOrBlank()) {
            when (_userRole.value) {
                UserRole.MUHASEBECI -> fetchAccountantWorkshopsFromFirestore(authEmail)
                UserRole.USTA -> fetchForemanSpecificDataFromFirestore(authEmail)
                UserRole.PATRON -> Unit
            }
        }
    }

    fun selectWorkshopForAccountant(workshop: WorkshopEntity?) {
        val previous = _selectedWorkshopForAccountant.value
        _selectedWorkshopForAccountant.value = workshop
        // Muhasebeci bir atölye seçince o atölyenin personelini ve yoklamalarını buluttan indir.
        // Önceki atölyenin verileri karışmasın diye önce yerel personel/yoklama temizlenir.
        if (workshop != null && _userRole.value == UserRole.MUHASEBECI &&
            !workshop.ownerEmail.equals(previous?.ownerEmail, ignoreCase = true)
        ) {
            viewModelScope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        database.attendanceDao().deleteAllAttendance()
                        database.employeeDao().deleteAllEmployees()
                    }
                }
                fetchUserDataFromFirestore(workshop.ownerEmail)
            }
        }
    }

    // All active employees
    val activeEmployees: StateFlow<List<EmployeeEntity>> = repository.activeEmployees
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allEmployees: StateFlow<List<EmployeeEntity>> = repository.allEmployees
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filter status for quick inspection
    private val _statusFilter = MutableStateFlow("Tümü")
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    // Cloud Bulk Sync State
    private val _isSyncingAllData = MutableStateFlow(false)
    val isSyncingAllData: StateFlow<Boolean> = _isSyncingAllData.asStateFlow()

    private val _syncStatusMessage = MutableStateFlow<String?>(null)
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage.asStateFlow()

    private val _lastAttendanceUndo = MutableStateFlow<AttendanceUndoSnapshot?>(null)
    val lastAttendanceUndo: StateFlow<AttendanceUndoSnapshot?> = _lastAttendanceUndo.asStateFlow()

    private val _appLockEnabled = MutableStateFlow(BiometricLockHelper.isAppLockEnabled(application))
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    private val _kvkkAccepted = MutableStateFlow(BiometricLockHelper.isKvkkAccepted(application))
    val kvkkAccepted: StateFlow<Boolean> = _kvkkAccepted.asStateFlow()

    val dailyMarkingProgress: StateFlow<Pair<Int, Int>> = combine(
        repository.activeEmployees,
        _selectedDate.flatMapLatest { date -> repository.getAttendanceForDate(date) }
    ) { employees, attendances ->
        val total = employees.size
        val attMap = attendances.associateBy { it.employeeId }
        val markedCount = employees.count { emp -> attMap[emp.id]?.isExplicitlyMarked == true }
        markedCount to total
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0 to 0
    )

    private val _filterParams = combine(
        _selectedDepartmentFilter,
        _searchQuery,
        _statusFilter
    ) { dept, query, status ->
        Triple(dept, query, status)
    }

    // Secili gun "Gelmedi" olarak isaretlenen personel (filtresiz, ana sayfa icin)
    val absentOnSelectedDate: StateFlow<List<EmployeeEntity>> = combine(
        repository.activeEmployees,
        _selectedDate.flatMapLatest { date -> repository.getAttendanceForDate(date) }
    ) { employees, attendances ->
        val absentIds = attendances.filter { it.status == AttendanceStatus.ABSENT }.map { it.employeeId }.toSet()
        employees.filter { it.id in absentIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily attendance items for selected date (unmarked defaults to PRESENT with isExplicitlyMarked = false)
    val dailyAttendanceItems: StateFlow<List<DailyAttendanceItem>> = combine(
        repository.activeEmployees,
        _selectedDate.flatMapLatest { date -> repository.getAttendanceForDate(date) },
        companySettings,
        _filterParams
    ) { employees, attendances, settings, (deptFilter, query, statusFilt) ->
        val attendanceMap = attendances.associateBy { it.employeeId }
        val curDate = _selectedDate.value
        var filteredEmployees = employees

        if (!deptFilter.isNullOrBlank() && deptFilter != "Tümü") {
            filteredEmployees = filteredEmployees.filter { it.department == deptFilter }
        }

        if (query.isNotBlank()) {
            filteredEmployees = filteredEmployees.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                it.department.contains(query, ignoreCase = true) ||
                it.roleTitle.contains(query, ignoreCase = true)
            }
        }

        val allItems = filteredEmployees.map { emp ->
            val attendance = attendanceMap[emp.id] ?: AttendanceEntity(
                employeeId = emp.id,
                date = curDate,
                status = AttendanceStatus.PRESENT,
                arrivalTime = settings.shiftStartTime,
                departureTime = settings.shiftEndTime,
                lateMinutes = 0,
                earlyMinutes = 0,
                overtimeMinutes = 0,
                note = null,
                isExplicitlyMarked = false
            )
            DailyAttendanceItem(
                employee = emp,
                attendance = attendance
            )
        }

        when (statusFilt) {
            "Henüz işaretlenmedi" -> allItems.filter { it.attendance?.isExplicitlyMarked != true }
            "İstisnalar" -> allItems.filter { it.attendance?.status != AttendanceStatus.PRESENT || (it.attendance?.overtimeMinutes ?: 0) > 0 }
            "Gelmedi" -> allItems.filter { it.attendance?.status == AttendanceStatus.ABSENT }
            "Geç" -> allItems.filter { it.attendance?.status == AttendanceStatus.LATE || it.attendance?.status == AttendanceStatus.LATE_AND_EARLY }
            "Erken" -> allItems.filter { it.attendance?.status == AttendanceStatus.EARLY_LEAVE || it.attendance?.status == AttendanceStatus.LATE_AND_EARLY }
            "İzin/Rapor" -> allItems.filter { it.attendance?.status in listOf(AttendanceStatus.LEAVE_PAID, AttendanceStatus.LEAVE_UNPAID, AttendanceStatus.SICK_REPORT) }
            "Geldi" -> allItems.filter { it.attendance?.status == AttendanceStatus.PRESENT }
            else -> allItems
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Monthly Puantaj and Salary calculation summaries
    val monthlySummaries: StateFlow<List<MonthlyEmployeeSummary>> = combine(
        _selectedYearMonth.flatMapLatest { ym -> repository.getMonthlySummaries(ym) },
        _selectedDepartmentFilter,
        _searchQuery
    ) { summaries, deptFilter, query ->
        var filtered = summaries
        if (!deptFilter.isNullOrBlank() && deptFilter != "Tümü") {
            filtered = filtered.filter { it.employee.department == deptFilter }
        }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.employee.fullName.contains(query, ignoreCase = true) ||
                it.employee.department.contains(query, ignoreCase = true) ||
                it.employee.roleTitle.contains(query, ignoreCase = true)
            }
        }
        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Dashboard Statistics for today & selected month
    val dashboardStats: StateFlow<DashboardStatistics> = combine(
        _selectedDate,
        _selectedYearMonth
    ) { date, ym ->
        date to ym
    }.flatMapLatest { (date, ym) ->
        repository.getDashboardStats(date, ym)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardStatistics()
    )

    // --- Production Batches & Fason Progress ---
    val allBatches: StateFlow<List<JobBatchEntity>> = repository.allBatches
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val batchesWithProgress: StateFlow<List<JobBatchWithProgress>> = repository.batchesWithProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Workshop Expenses for selected Month ---
    val expensesForMonth: StateFlow<List<ExpenseEntity>> = _selectedYearMonth
        .flatMapLatest { ym -> repository.getExpensesForMonth(ym) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Incomes for selected Month & All Incomes ---
    val incomesForMonth: StateFlow<List<IncomeEntity>> = _selectedYearMonth
        .flatMapLatest { ym -> repository.getIncomesForMonth(ym) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allIncomes: StateFlow<List<IncomeEntity>> = repository.allIncomes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Monthly Financial Net Profit Summary & Comparative Analytics ---
    val monthlyFinancialSummary: StateFlow<MonthlyFinancialSummary> = _selectedYearMonth
        .flatMapLatest { ym -> repository.getMonthlyFinancialSummary(ym) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MonthlyFinancialSummary(
                yearMonth = TimeUtils.getCurrentYearMonth(),
                totalProductionRevenue = 0.0,
                totalFactoryExpenses = 0.0,
                totalPayrollExpense = 0.0,
                totalAllExpenses = 0.0,
                netProfit = 0.0,
                profitMarginPercentage = 0.0,
                totalPiecesProducedThisMonth = 0,
                activeBatchesCount = 0,
                completedBatchesCount = 0,
                expenseBreakdownByCategory = emptyMap()
            )
        )

    val profitComparisonAnalysis: StateFlow<ProfitComparisonAnalysis> = _selectedYearMonth
        .flatMapLatest { ym -> repository.getProfitComparisonAnalysis(ym) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfitComparisonAnalysis(
                currentMonthProfit = 0.0,
                previousMonthProfit = null,
                profitChangePercentage = null,
                profitChangeAmount = null,
                averageHistoricalProfit = 0.0,
                comparisonToAveragePercentage = null,
                analysisSummaryMessage = "Analiz yükleniyor...",
                comparisonTrend = TrendDirection.STABLE
            )
        )


    init {
        viewModelScope.launch {
            autoPopulateMissingAsPresent(_selectedDate.value)
            checkAndProcessRecurringExpenses(_selectedYearMonth.value)
        }
    }

    fun setTab(tab: AppNavTab) {
        if (isForemanMode.value && tab != AppNavTab.DAILY_ATTENDANCE) {
            _currentTab.value = AppNavTab.DAILY_ATTENDANCE
            return
        }
        if (isAccountantMode.value) {
            val allowedAccountantTabs = listOf(
                AppNavTab.ACCOUNTANT_PORTAL,
                AppNavTab.MONTHLY_PUANTAJ,
                AppNavTab.SALARY_REPORT,
                AppNavTab.EMPLOYEES,
                AppNavTab.SETTINGS
            )
            if (!allowedAccountantTabs.contains(tab)) {
                _currentTab.value = AppNavTab.ACCOUNTANT_PORTAL
                return
            }
        }
        if (userRole.value == UserRole.PATRON && tab == AppNavTab.ACCOUNTANT_PORTAL) {
            _currentTab.value = AppNavTab.DASHBOARD
            return
        }
        _currentTab.value = tab
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
        autoPopulateMissingAsPresent(date)
    }

    fun setStatusFilter(filter: String) {
        _statusFilter.value = filter
    }

    fun setSelectedYearMonth(yearMonth: String) {
        _selectedYearMonth.value = yearMonth
        checkAndProcessRecurringExpenses(yearMonth)
    }

    fun setDepartmentFilter(dept: String?) {
        _selectedDepartmentFilter.value = dept
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun autoPopulateMissingAsPresent(date: String = _selectedDate.value) {
        viewModelScope.launch {
            try {
                val activeEmps = database.employeeDao().getActiveEmployeesDirect()
                if (activeEmps.isEmpty()) return@launch
                val currentAtts = database.attendanceDao().getAttendanceForDateDirect(date)
                val recordedEmpIds = currentAtts.map { it.employeeId }.toSet()
                val settings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()

                val missing = activeEmps.filter { it.id !in recordedEmpIds }
                if (missing.isNotEmpty()) {
                    val presents = missing.map { emp ->
                        AttendanceEntity(
                            employeeId = emp.id,
                            date = date,
                            status = AttendanceStatus.PRESENT,
                            arrivalTime = settings.shiftStartTime,
                            departureTime = settings.shiftEndTime,
                            lateMinutes = 0,
                            earlyMinutes = 0,
                            overtimeMinutes = 0,
                            note = null,
                            isExplicitlyMarked = false
                        )
                    }
                    database.attendanceDao().insertOrUpdateAll(presents)
                    AttendanceWidgetUpdater.updateAll(getApplication())
                }
            } catch (e: Exception) {
                // Ignore background sync errors
            }
        }
    }

    fun goToPreviousDay() {
        val currentDate = _selectedDate.value
        try {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val date = format.parse(currentDate) ?: return
            val cal = java.util.Calendar.getInstance()
            cal.time = date
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            val nextD = format.format(cal.time)
            _selectedDate.value = nextD
            autoPopulateMissingAsPresent(nextD)
        } catch (e: Exception) {
            // keep current
        }
    }

    fun goToNextDay() {
        val currentDate = _selectedDate.value
        try {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val date = format.parse(currentDate) ?: return
            val cal = java.util.Calendar.getInstance()
            cal.time = date
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            val nextD = format.format(cal.time)
            _selectedDate.value = nextD
            autoPopulateMissingAsPresent(nextD)
        } catch (e: Exception) {
            // keep current
        }
    }

    fun goToPreviousMonth() {
        _selectedYearMonth.value = TimeUtils.getPreviousMonth(_selectedYearMonth.value)
    }

    fun goToNextMonth() {
        _selectedYearMonth.value = TimeUtils.getNextMonth(_selectedYearMonth.value)
    }

    // Attendance Actions
    private suspend fun captureUndoSnapshot(employeeId: Long, date: String) {
        val prev = database.attendanceDao().getAttendance(employeeId, date)
        val empName = allEmployees.value.find { it.id == employeeId }?.fullName ?: "Personel"
        _lastAttendanceUndo.value = AttendanceUndoSnapshot(
            employeeId = employeeId,
            employeeName = empName,
            date = date,
            previousAttendance = prev
        )
    }

    fun dismissUndoSnapshot() {
        _lastAttendanceUndo.value = null
    }

    fun undoLastAttendanceChange() {
        val snapshot = _lastAttendanceUndo.value ?: return
        _lastAttendanceUndo.value = null
        viewModelScope.launch {
            val prev = snapshot.previousAttendance
            if (prev != null) {
                repository.markAttendance(prev)
                syncAttendanceToFirestore(prev)
            } else {
                val existing = database.attendanceDao().getAttendance(snapshot.employeeId, snapshot.date)
                if (existing != null) {
                    repository.deleteAttendance(existing)
                }
            }
            AttendanceWidgetUpdater.updateAll(getApplication())
        }
    }

    fun markPresent(employeeId: Long, overtimeMinutes: Int = 0, note: String? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            captureUndoSnapshot(employeeId, date)
            val settings = companySettings.value
            val entity = AttendanceEntity(
                employeeId = employeeId,
                date = date,
                status = AttendanceStatus.PRESENT,
                arrivalTime = settings.shiftStartTime,
                departureTime = settings.shiftEndTime,
                lateMinutes = 0,
                earlyMinutes = 0,
                overtimeMinutes = overtimeMinutes,
                note = note,
                isExplicitlyMarked = true
            )
            repository.markAttendance(entity)
            syncAttendanceToFirestore(entity)
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            logAction(
                actionType = "YOKLAMA_GELDİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #$employeeId"} için Geldi (${date}) işaretlendi",
                targetItem = "Yoklama"
            )
        }
    }

    fun markAbsent(employeeId: Long, note: String? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            captureUndoSnapshot(employeeId, date)
            val entity = AttendanceEntity(
                employeeId = employeeId,
                date = date,
                status = AttendanceStatus.ABSENT,
                arrivalTime = null,
                departureTime = null,
                lateMinutes = 0,
                earlyMinutes = 0,
                overtimeMinutes = 0,
                note = note,
                isExplicitlyMarked = true
            )
            repository.markAttendance(entity)
            syncAttendanceToFirestore(entity)
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            val noteSuffix = note?.takeIf { it.isNotBlank() }?.let { " (Not: $it)" } ?: ""
            logAction(
                actionType = "YOKLAMA_GELMEDİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #$employeeId"} için Gelmedi (${date}) işaretlendi$noteSuffix",
                targetItem = "Yoklama"
            )
        }
    }

    fun markLateArrival(employeeId: Long, arrivalTime: String, note: String? = null, overtimeMinutes: Int = 0) {
        viewModelScope.launch {
            val date = _selectedDate.value
            captureUndoSnapshot(employeeId, date)
            val settings = companySettings.value
            val lateMinutes = TimeUtils.calculateLateMinutes(
                settings.shiftStartTime,
                arrivalTime,
                settings.gracePeriodMinutes
            )
            val entity = AttendanceEntity(
                employeeId = employeeId,
                date = date,
                status = AttendanceStatus.LATE,
                arrivalTime = arrivalTime,
                departureTime = settings.shiftEndTime,
                lateMinutes = lateMinutes,
                earlyMinutes = 0,
                overtimeMinutes = overtimeMinutes,
                note = note,
                isExplicitlyMarked = true
            )
            repository.markAttendance(entity)
            syncAttendanceToFirestore(entity)
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            logAction(
                actionType = "YOKLAMA_GEÇ_GELDİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #$employeeId"} için Geç Geldi ($arrivalTime, ${lateMinutes} dk gecikme) işaretlendi",
                targetItem = "Yoklama"
            )
        }
    }

    fun markEarlyLeave(employeeId: Long, departureTime: String, note: String? = null, arrivalTime: String? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            captureUndoSnapshot(employeeId, date)
            val settings = companySettings.value
            val effectiveArrival = arrivalTime ?: settings.shiftStartTime
            val lateMins = TimeUtils.calculateLateMinutes(
                settings.shiftStartTime,
                effectiveArrival,
                settings.gracePeriodMinutes
            )
            val earlyMinutes = TimeUtils.calculateEarlyMinutes(settings.shiftEndTime, departureTime)

            val status = if (lateMins > 0) AttendanceStatus.LATE_AND_EARLY else AttendanceStatus.EARLY_LEAVE

            val entity = AttendanceEntity(
                employeeId = employeeId,
                date = date,
                status = status,
                arrivalTime = effectiveArrival,
                departureTime = departureTime,
                lateMinutes = lateMins,
                earlyMinutes = earlyMinutes,
                overtimeMinutes = 0,
                note = note,
                isExplicitlyMarked = true
            )
            repository.markAttendance(entity)
            syncAttendanceToFirestore(entity)
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            logAction(
                actionType = "YOKLAMA_ERKEN_ÇIKTI",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #$employeeId"} için Erken Çıktı ($departureTime, ${earlyMinutes} dk erken) işaretlendi",
                targetItem = "Yoklama"
            )
        }
    }

    fun markCustomAttendance(
        employeeId: Long,
        status: AttendanceStatus,
        arrivalTime: String?,
        departureTime: String?,
        overtimeMinutes: Int,
        note: String?
    ) {
        viewModelScope.launch {
            val date = _selectedDate.value
            captureUndoSnapshot(employeeId, date)
            val settings = companySettings.value
            val lateMins = if (arrivalTime != null) {
                TimeUtils.calculateLateMinutes(settings.shiftStartTime, arrivalTime, settings.gracePeriodMinutes)
            } else 0
            val earlyMins = if (departureTime != null) {
                TimeUtils.calculateEarlyMinutes(settings.shiftEndTime, departureTime)
            } else 0

            val entity = AttendanceEntity(
                employeeId = employeeId,
                date = date,
                status = status,
                arrivalTime = arrivalTime,
                departureTime = departureTime,
                lateMinutes = lateMins,
                earlyMinutes = earlyMins,
                overtimeMinutes = overtimeMinutes,
                note = note,
                isExplicitlyMarked = true
            )
            repository.markAttendance(entity)
            syncAttendanceToFirestore(entity)
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            logAction(
                actionType = "YOKLAMA_KAYDI",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Yoklama Güncellendi: ${emp?.fullName ?: "Personel #$employeeId"} -> ${status.label} ($date)",
                targetItem = "Yoklama"
            )
        }
    }

    fun markAllPresent() {
        viewModelScope.launch {
            // StateFlow abonesi yoksa boş kalabildiği için listeyi doğrudan veritabanından al
            val employees = repository.getActiveEmployeesDirect()
            val date = _selectedDate.value
            val settings = companySettings.value

            val attendances = employees.map { emp ->
                AttendanceEntity(
                    employeeId = emp.id,
                    date = date,
                    status = AttendanceStatus.PRESENT,
                    arrivalTime = settings.shiftStartTime,
                    departureTime = settings.shiftEndTime,
                    lateMinutes = 0,
                    earlyMinutes = 0,
                    overtimeMinutes = 0,
                    note = null,
                    isExplicitlyMarked = true
                )
            }
            repository.markBatchAttendance(attendances)
            attendances.forEach { syncAttendanceToFirestore(it) }
            AttendanceWidgetUpdater.updateAll(getApplication())

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            logAction(
                actionType = "YOKLAMA_TOPLU_GELDİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Tüm aktif personel (${employees.size} kişi) için Toplu Geldi ($date) işaretlendi",
                targetItem = "Yoklama"
            )
        }
    }

    /** İşçi karnesi için: bir işçinin iki tarih arasındaki (dahil) yoklama kayıtları. */
    suspend fun loadEmployeeAttendanceBetween(employeeId: Long, fromDate: String, toDate: String): List<AttendanceEntity> =
        runCatching { repository.getEmployeeAttendanceBetween(employeeId, fromDate, toDate) }.getOrDefault(emptyList())

    /** Ana sayfa uyarıları için: tüm işçilerin iki tarih arasındaki yoklama kayıtları. */
    suspend fun loadAttendanceBetween(fromDate: String, toDate: String): List<AttendanceEntity> =
        runCatching { repository.getAttendanceBetween(fromDate, toDate) }.getOrDefault(emptyList())

    /** Ana sayfa uyarıları için: aktif işçiler (doğrudan veritabanından). */
    suspend fun loadActiveEmployees(): List<EmployeeEntity> =
        runCatching { repository.getActiveEmployeesDirect() }.getOrDefault(emptyList())

    /**
     * Seçili günü, son yoklama alınan günün durumlarıyla doldurur (en fazla 7 gün geriye bakar).
     * Sadece bugün henüz işaretlenmemiş personele dokunur. Geç/erken durumları "Geldi" olarak taşınır;
     * izin, rapor ve devamsızlık olduğu gibi taşınır.
     */
    fun fillLikePreviousDay(onResult: (copied: Int, fromDate: String?) -> Unit) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val settings = companySettings.value
            val base = runCatching { java.time.LocalDate.parse(date) }.getOrNull()
            if (base == null) { onResult(0, null); return@launch }
            var sourceDate: String? = null
            var source: List<AttendanceEntity> = emptyList()
            // Önce gerçekten işaretlenmiş (elle alınmış) son günü ara; yoksa herhangi bir kaydı olan son güne düş
            for (i in 1..7) {
                val d = base.minusDays(i.toLong()).toString()
                val list = repository.getAttendanceForDateDirect(d)
                if (list.any { it.isExplicitlyMarked }) { sourceDate = d; source = list; break }
            }
            if (sourceDate == null) {
                for (i in 1..7) {
                    val d = base.minusDays(i.toLong()).toString()
                    val list = repository.getAttendanceForDateDirect(d)
                    if (list.isNotEmpty()) { sourceDate = d; source = list; break }
                }
            }
            if (sourceDate == null) { onResult(0, null); return@launch }
            // Arka planda açılan "varsayılan geldi" kayıtları işaretli sayılmaz, üzerine yazılır
            val alreadyMarked = repository.getAttendanceForDateDirect(date)
                .filter { it.isExplicitlyMarked }
                .map { it.employeeId }
                .toSet()
            val activeIds = repository.getActiveEmployeesDirect().map { it.id }.toSet()
            val copies = source
                .filter { it.employeeId in activeIds && it.employeeId !in alreadyMarked }
                .map { prev ->
                    val keep = prev.status in setOf(
                        AttendanceStatus.ABSENT, AttendanceStatus.LEAVE_PAID,
                        AttendanceStatus.LEAVE_UNPAID, AttendanceStatus.SICK_REPORT, AttendanceStatus.PRESENT
                    )
                    val status = if (keep) prev.status else AttendanceStatus.PRESENT
                    val worked = status == AttendanceStatus.PRESENT
                    AttendanceEntity(
                        employeeId = prev.employeeId,
                        date = date,
                        status = status,
                        arrivalTime = if (worked) settings.shiftStartTime else null,
                        departureTime = if (worked) settings.shiftEndTime else null,
                        lateMinutes = 0,
                        earlyMinutes = 0,
                        overtimeMinutes = 0,
                        note = if (status == AttendanceStatus.PRESENT) null else prev.note,
                        isExplicitlyMarked = true
                    )
                }
            if (copies.isNotEmpty()) {
                repository.markBatchAttendance(copies)
                copies.forEach { syncAttendanceToFirestore(it) }
                AttendanceWidgetUpdater.updateAll(getApplication())
                val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
                logAction(
                    actionType = "YOKLAMA_DUNKU_GIBI",
                    description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - $date yoklaması $sourceDate gününe göre dolduruldu (${copies.size} kişi)",
                    targetItem = "Yoklama"
                )
            }
            onResult(copies.size, sourceDate)
        }
    }

    fun clearAttendance(attendance: AttendanceEntity) {
        viewModelScope.launch {
            captureUndoSnapshot(attendance.employeeId, attendance.date)
            repository.deleteAttendance(attendance)
            AttendanceWidgetUpdater.updateAll(getApplication())
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (!authUid.isNullOrBlank() && companyId.isNotBlank()) {
                    val db = FirebaseFirestore.getInstance()
                    val docId = "${companyId}_${attendance.employeeId}_${attendance.date}"
                    db.collection("yoklamalar").document(docId).delete()
                    db.collection("attendances").document(docId).delete()
                }
            } catch (_: Exception) {}

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == attendance.employeeId }
            logAction(
                actionType = "YOKLAMA_TEMİZLENDİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #${attendance.employeeId}"} için ${attendance.date} yoklaması silindi",
                targetItem = "Yoklama"
            )
        }
    }

    private fun syncAttendanceToFirestore(attendance: AttendanceEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_${attendance.employeeId}_${attendance.date}"
            val data = hashMapOf<String, Any?>(
                "id" to docId,
                "companyId" to companyId,
                "employeeId" to attendance.employeeId,
                "date" to attendance.date,
                "status" to attendance.status.name,
                "arrivalTime" to attendance.arrivalTime,
                "departureTime" to attendance.departureTime,
                "lateMinutes" to attendance.lateMinutes,
                "earlyMinutes" to attendance.earlyMinutes,
                "overtimeMinutes" to attendance.overtimeMinutes,
                "note" to attendance.note,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("yoklamalar")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Puantaj Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { exception ->
                    val err = exception.localizedMessage ?: exception.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Yoklama sync fail: $err", exception)
                    Toast.makeText(getApplication(), "Yoklama Buluta Kaydedilemedi: $err", Toast.LENGTH_SHORT).show()
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Firestore exception: ${e.message}", e)
        }
    }

    // Employee Management with Direct Firestore Sync (.set / .delete) and Listeners
    /**
     * Toplu zam: verilen işçilerin taban ücretlerini yeni değerlerle günceller,
     * buluta tek seferde yazar ve işlem geçmişine kaydeder.
     */
    fun applyBulkRaise(updates: List<Pair<EmployeeEntity, Double>>, summary: String, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            var count = 0
            val companyId = resolveActiveCompanyId()
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val db = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
            updates.forEach { (emp, newSalary) ->
                if (newSalary <= 0.0 || newSalary == emp.baseSalary) return@forEach
                val updated = emp.copy(baseSalary = newSalary)
                runCatching { repository.saveEmployee(updated) }.onSuccess {
                count++
                runCatching { com.example.util.SalaryHistory.record(getApplication<Application>(), emp.id, emp.baseSalary, newSalary, summary) }
            }
                if (!authUid.isNullOrBlank() && companyId.isNotBlank() && db != null) {
                    runCatching {
                        db.collection("employees")
                            .document("${companyId}_${updated.id}")
                            .set(hashMapOf<String, Any>(
                                "baseSalary" to updated.baseSalary,
                                "updatedAt" to System.currentTimeMillis()
                            ), SetOptions.merge())
                    }
                }
            }
            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            logAction(
                actionType = "TOPLU_ZAM",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - $summary ($count kişi)",
                targetItem = "Personel"
            )
            onDone(count)
        }
    }

    fun saveEmployee(employee: EmployeeEntity, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val previous = if (employee.id != 0L) allEmployees.value.find { it.id == employee.id } else null
            val savedId = repository.saveEmployee(employee)
            val updatedEmployee = if (employee.id == 0L) employee.copy(id = savedId) else employee
            if (previous != null && previous.baseSalary != updatedEmployee.baseSalary) {
                runCatching {
                    com.example.util.SalaryHistory.record(getApplication<Application>(), updatedEmployee.id, previous.baseSalary, updatedEmployee.baseSalary, "Elle düzenlendi")
                }
            }
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) {
                onComplete?.invoke(true)
                return@launch
            }

            val employeeData = hashMapOf<String, Any>(
                "id" to updatedEmployee.id,
                "companyId" to companyId,
                "ownerEmail" to companyId,
                "fullName" to updatedEmployee.fullName,
                "department" to updatedEmployee.department,
                "roleTitle" to updatedEmployee.roleTitle,
                "phone" to updatedEmployee.phone,
                "nationalId" to updatedEmployee.nationalId,
                "sgkEntryDate" to updatedEmployee.sgkEntryDate,
                "sgkJobCode" to updatedEmployee.sgkJobCode,
                "iban" to updatedEmployee.iban,
                "baseSalary" to updatedEmployee.baseSalary,
                "salaryType" to updatedEmployee.salaryType.name,
                "startDate" to updatedEmployee.startDate,
                "isActive" to updatedEmployee.isActive,
                "updatedAt" to System.currentTimeMillis()
            )

            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("employees")
                    .document("${companyId}_${updatedEmployee.id}")
                    .set(employeeData, SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(getApplication(), "Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                        onComplete?.invoke(true)
                    }
                    .addOnFailureListener { exception ->
                        val err = exception.localizedMessage ?: exception.message ?: "Bilinmeyen hata"
                        Toast.makeText(getApplication(), "Buluta Kaydedilemedi: $err", Toast.LENGTH_LONG).show()
                        onComplete?.invoke(false)
                    }
            } catch (e: Exception) {
                val err = e.localizedMessage ?: e.message ?: "Firebase başlatılamadı"
                Toast.makeText(getApplication(), "Firestore Hatası: $err", Toast.LENGTH_LONG).show()
                onComplete?.invoke(false)
            }
        }
    }

    fun deleteEmployee(employee: EmployeeEntity, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) {
                onComplete?.invoke(true)
                return@launch
            }

            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("employees")
                    .document("${companyId}_${employee.id}")
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(getApplication(), "Buluttan Silindi", Toast.LENGTH_SHORT).show()
                        onComplete?.invoke(true)
                    }
                    .addOnFailureListener { exception ->
                        val err = exception.localizedMessage ?: exception.message ?: "Bilinmeyen hata"
                        Toast.makeText(getApplication(), "Buluttan Silme Hatası: $err", Toast.LENGTH_LONG).show()
                        onComplete?.invoke(false)
                    }
            } catch (e: Exception) {
                val err = e.localizedMessage ?: e.message ?: "Firebase başlatılamadı"
                Toast.makeText(getApplication(), "Firestore Hatası: $err", Toast.LENGTH_LONG).show()
                onComplete?.invoke(false)
            }
        }
    }

    // Sync all employees currently stored in Room to Firestore
    fun syncAllEmployeesToCloud(onResult: ((successCount: Int, failCount: Int, message: String) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (authUid.isNullOrBlank() || companyId.isBlank()) {
                    Toast.makeText(getApplication(), "Buluta aktarmak için oturum açmalısınız.", Toast.LENGTH_SHORT).show()
                    onResult?.invoke(0, 0, "Oturum gerekli")
                    return@launch
                }

                val employees = database.employeeDao().getAllEmployeesDirect()
                if (employees.isEmpty()) {
                    Toast.makeText(getApplication(), "Buluta aktarılacak personel bulunamadı.", Toast.LENGTH_SHORT).show()
                    onResult?.invoke(0, 0, "Aktarılacak personel yok")
                    return@launch
                }

                val db = FirebaseFirestore.getInstance()
                var successCount = 0
                var failureCount = 0
                var lastError: String? = null
                val total = employees.size

                employees.forEach { emp ->
                    val data = hashMapOf<String, Any>(
                        "id" to emp.id,
                        "companyId" to companyId,
                        "ownerEmail" to companyId,
                        "fullName" to emp.fullName,
                        "department" to emp.department,
                        "roleTitle" to emp.roleTitle,
                        "phone" to emp.phone,
                        "nationalId" to emp.nationalId,
                        "sgkEntryDate" to emp.sgkEntryDate,
                        "sgkJobCode" to emp.sgkJobCode,
                        "iban" to emp.iban,
                        "baseSalary" to emp.baseSalary,
                        "salaryType" to emp.salaryType.name,
                        "startDate" to emp.startDate,
                        "isActive" to emp.isActive,
                        "updatedAt" to System.currentTimeMillis()
                    )

                    db.collection("employees")
                        .document("${companyId}_${emp.id}")
                        .set(data, SetOptions.merge())
                        .addOnSuccessListener {
                            successCount++
                            if (successCount + failureCount == total) {
                                if (failureCount == 0) {
                                    Toast.makeText(getApplication(), "Tüm personeller ($total) Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(getApplication(), "$successCount personel aktarıldı, $failureCount hata: $lastError", Toast.LENGTH_LONG).show()
                                }
                                onResult?.invoke(successCount, failureCount, "Tamamlandı")
                            }
                        }
                        .addOnFailureListener { ex ->
                            failureCount++
                            lastError = ex.localizedMessage ?: ex.message
                            if (successCount + failureCount == total) {
                                Toast.makeText(getApplication(), "$failureCount personel için Bulut Hatası: $lastError", Toast.LENGTH_LONG).show()
                                onResult?.invoke(successCount, failureCount, lastError ?: "Hata")
                            }
                        }
                }
            } catch (e: Exception) {
                val err = e.localizedMessage ?: e.message ?: "Bilinmeyen hata"
                Toast.makeText(getApplication(), "Firestore Bağlantı Hatası: $err", Toast.LENGTH_LONG).show()
                onResult?.invoke(0, 0, err)
            }
        }
    }

    // Settings Management
    fun saveSettings(settings: CompanySettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (authUid.isNullOrBlank() || companyId.isBlank()) return@launch
                val db = FirebaseFirestore.getInstance()
                val data = hashMapOf<String, Any>(
                    "id" to settings.id,
                    "companyId" to companyId,
                    "companyName" to settings.companyName,
                    "workDaysOfWeek" to settings.workDaysOfWeek,
                    "shiftStartTime" to settings.shiftStartTime,
                    "shiftEndTime" to settings.shiftEndTime,
                    "lunchBreakMinutes" to settings.lunchBreakMinutes,
                    "gracePeriodMinutes" to settings.gracePeriodMinutes,
                    "overtimeMultiplier" to settings.overtimeMultiplier,
                    "monthlyStandardWorkDays" to settings.monthlyStandardWorkDays,
                    "deductLateArrivals" to settings.deductLateArrivals,
                    "deductEarlyLeaves" to settings.deductEarlyLeaves,
                    "payExtraForHolidayWork" to settings.payExtraForHolidayWork,
                    "foremanName" to settings.foremanName,
                    "foremanEmail" to settings.foremanEmail.trim().lowercase(),
                    "foremanPhone" to settings.foremanPhone,
                    "accountantName" to settings.accountantName,
                    "accountantEmail" to settings.accountantEmail.trim().lowercase(),
                    "muhasebeciEmail" to settings.accountantEmail.trim().lowercase(),
                    "accountantPhone" to settings.accountantPhone,
                    "accountantAccessEnabled" to settings.accountantAccessEnabled,
                    "updatedAt" to System.currentTimeMillis()
                )
                db.collection("company_settings")
                    .document("${companyId}_settings")
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(getApplication(), "Ayarlar Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { ex ->
                        val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                        Toast.makeText(getApplication(), "Ayarlar Bulut Hatası: $err", Toast.LENGTH_LONG).show()
                    }

                // Also update patron's workshop document & user/{uid} so rules and queries match
                val currentEmail = userAccount.value?.email?.trim()?.lowercase()
                val currentUid = FirebaseAuth.getInstance().currentUser?.uid
                val activeCompId = resolveActiveCompanyId().ifBlank { currentEmail.orEmpty() }
                if (!currentEmail.isNullOrBlank() && !currentUid.isNullOrBlank()) {
                    val workshopData = hashMapOf<String, Any>(
                        "companyName" to settings.companyName,
                        "workshopName" to settings.companyName,
                        "companyId" to activeCompId,
                        "ownerUid" to currentUid,
                        "foremanEmail" to settings.foremanEmail.trim().lowercase(),
                        "accountantEmail" to settings.accountantEmail.trim().lowercase(),
                        "muhasebeciEmail" to settings.accountantEmail.trim().lowercase(),
                        "accountantName" to settings.accountantName,
                        "accountantPhone" to settings.accountantPhone,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("workshops").document(currentEmail).set(workshopData, SetOptions.merge())
                    db.collection("users").document(currentUid).set(workshopData, SetOptions.merge())
                }
            } catch (_: Exception) {}
        }
    }

    // Salary Adjustments with Cloud Sync
    fun addAdjustment(employeeId: Long, type: AdjustmentType, amount: Double, note: String, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val adjustment = SalaryAdjustmentEntity(
                employeeId = employeeId,
                yearMonth = _selectedYearMonth.value,
                type = type,
                amount = amount,
                note = note,
                date = _selectedDate.value
            )
            val savedId = repository.saveAdjustment(adjustment)
            val updatedAdj = adjustment.copy(id = savedId)
            syncSalaryAdjustmentToFirestore(updatedAdj, showToast = true)

            // Log işlemi: Kullanıcı Adı/Rolü - Tarih/Saat - Yapılan İşlem
            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            val empName = emp?.fullName ?: "Personel #$employeeId"
            val typeTitle = type.title
            val noteSuffix = note.takeIf { it.isNotBlank() }?.let { " (Not: $it)" } ?: ""
            logAction(
                actionType = "AVANS_KAYDI",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - $typeTitle Verildi: $empName (${String.format(Locale("tr", "TR"), "%,.0f ₺", amount)})$noteSuffix",
                targetItem = "Avans"
            )

            // FCM Anlık Bildirim (Push Notification) - Patron'a ilet
            if (type == AdjustmentType.ADVANCE) {
                val companyName = companySettings.value.companyName.ifBlank { "Tekstil Atölyesi" }
                val (operatorName, operatorRole, _) = getCurrentOperatorInfo()
                val companyId = resolveActiveCompanyId()
                val amountFormatted = String.format(Locale("tr", "TR"), "%,.0f ₺", amount)

                FcmNotificationDispatcher.notifyPatron(
                    context = getApplication(),
                    companyId = companyId,
                    companyName = companyName,
                    title = "Yeni Avans Kaydı",
                    message = "$empName personeline $amountFormatted tutarında yeni avans kaydı girildi.$noteSuffix",
                    eventType = "NEW_ADVANCE",
                    senderName = operatorName,
                    senderRole = operatorRole
                )
            }

            onComplete?.invoke(true)
        }
    }

    fun deleteAdjustment(adjustment: SalaryAdjustmentEntity, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteAdjustment(adjustment)
            deleteSalaryAdjustmentFromFirestore(adjustment)

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == adjustment.employeeId }
            val empName = emp?.fullName ?: "Personel #${adjustment.employeeId}"
            logAction(
                actionType = "AVANS_SİLME",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Avans/İşlem Silindi: $empName (${String.format(Locale("tr", "TR"), "%,.0f ₺", adjustment.amount)})",
                targetItem = "Avans"
            )

            onComplete?.invoke(true)
        }
    }

    private fun syncSalaryAdjustmentToFirestore(adjustment: SalaryAdjustmentEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_adj_${adjustment.id}"
            val data = hashMapOf<String, Any?>(
                "id" to adjustment.id,
                "companyId" to companyId,
                "recordType" to "AVANS_KESINTI_PRIM",
                "type" to adjustment.type.name,
                "employeeId" to adjustment.employeeId,
                "yearMonth" to adjustment.yearMonth,
                "amount" to adjustment.amount,
                "note" to adjustment.note,
                "date" to adjustment.date,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("avans_odemeler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Avans/İşlem Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Avans sync fail: $err", ex)
                    Toast.makeText(getApplication(), "Avans Bulut Hatası: $err", Toast.LENGTH_LONG).show()
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Firestore exception: ${e.message}", e)
        }
    }

    private fun deleteSalaryAdjustmentFromFirestore(adjustment: SalaryAdjustmentEntity) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            db.collection("avans_odemeler")
                .document("${companyId}_adj_${adjustment.id}")
                .delete()
                .addOnSuccessListener {
                    Log.d("FirestoreSync", "Adjustment deleted from cloud: ${adjustment.id}")
                }
                .addOnFailureListener { ex ->
                    Log.e("FirestoreSync", "Adjustment delete cloud fail: ${ex.message}", ex)
                }
        } catch (_: Exception) {}
    }

    private fun syncSalaryPaymentRecordToFirestore(record: SalaryPaymentRecordEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_pay_${record.employeeId}_${record.yearMonth}"
            val data = hashMapOf<String, Any?>(
                "id" to record.id,
                "companyId" to companyId,
                "recordType" to "MAAS_ODEMESI",
                "employeeId" to record.employeeId,
                "yearMonth" to record.yearMonth,
                "isPaid" to record.isPaid,
                "paidAmount" to record.paidAmount,
                "paymentDate" to record.paymentDate,
                "paymentMethod" to record.paymentMethod,
                "expenseId" to record.expenseId,
                "note" to record.note,
                "recordedAt" to record.recordedAt,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("avans_odemeler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Maaş Ödemesi Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Maas payment sync fail: $err", ex)
                    Toast.makeText(getApplication(), "Maaş Bulut Hatası: $err", Toast.LENGTH_LONG).show()
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Firestore exception: ${e.message}", e)
        }
    }

    // --- Production Batches & Output Actions with Cloud Sync ---
    fun addOrUpdateBatch(batch: JobBatchEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val savedId = if (batch.id == 0L) {
                repository.insertBatch(batch)
            } else {
                repository.updateBatch(batch)
                batch.id
            }
            val updatedBatch = if (batch.id == 0L) batch.copy(id = savedId) else batch
            syncJobBatchToFirestore(updatedBatch, showToast = true)
            onComplete()
        }
    }

    fun deleteBatch(batchId: Long) {
        viewModelScope.launch {
            repository.deleteBatchById(batchId)
            deleteJobBatchFromFirestore(batchId)
        }
    }

    fun updateBatchStatus(batch: JobBatchEntity, newStatus: String) {
        viewModelScope.launch {
            val updated = batch.copy(status = newStatus)
            repository.updateBatch(updated)
            syncJobBatchToFirestore(updated, showToast = false)
        }
    }

    private fun syncJobBatchToFirestore(batch: JobBatchEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_batch_${batch.id}"
            val data = hashMapOf<String, Any?>(
                "id" to batch.id,
                "companyId" to companyId,
                "recordType" to "PARTI_IS",
                "batchCode" to batch.batchCode,
                "clientName" to batch.clientName,
                "itemName" to batch.itemName,
                "targetQuantity" to batch.targetQuantity,
                "unitPrice" to batch.unitPrice,
                "startDate" to batch.startDate,
                "deadlineDate" to batch.deadlineDate,
                "status" to batch.status,
                "note" to batch.note,
                "createdAt" to batch.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("fason_isler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Fason Parti Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Fason batch sync fail: $err", ex)
                    Toast.makeText(getApplication(), "Fason Parti Bulut Hatası: $err", Toast.LENGTH_LONG).show()
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Firestore exception: ${e.message}", e)
        }
    }

    private fun deleteJobBatchFromFirestore(batchId: Long) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            db.collection("fason_isler")
                .document("${companyId}_batch_$batchId")
                .delete()
                .addOnSuccessListener {
                    Log.d("FirestoreSync", "Batch deleted from cloud: $batchId")
                }
                .addOnFailureListener { ex ->
                    Log.e("FirestoreSync", "Batch delete cloud fail: ${ex.message}", ex)
                }
        } catch (_: Exception) {}
    }

    fun addBatchOutput(batchId: Long, quantity: Int, date: String = _selectedDate.value, note: String? = null, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            if (quantity <= 0) return@launch
            val output = BatchOutputEntity(
                batchId = batchId,
                outputDate = date,
                quantity = quantity,
                note = note
            )
            val savedId = repository.insertOutput(output)
            val updatedOutput = output.copy(id = savedId)
            syncBatchOutputToFirestore(updatedOutput, showToast = true)
            onComplete()
        }
    }

    fun deleteBatchOutput(outputId: Long) {
        viewModelScope.launch {
            repository.deleteOutputById(outputId)
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (authUid.isNullOrBlank() || companyId.isBlank()) return@launch
                val db = FirebaseFirestore.getInstance()
                db.collection("fason_isler")
                    .document("${companyId}_output_$outputId")
                    .delete()
            } catch (_: Exception) {}
        }
    }

    private fun syncBatchOutputToFirestore(output: BatchOutputEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_output_${output.id}"
            val data = hashMapOf<String, Any?>(
                "id" to output.id,
                "companyId" to companyId,
                "recordType" to "URETIM_CIKTISI",
                "batchId" to output.batchId,
                "outputDate" to output.outputDate,
                "quantity" to output.quantity,
                "note" to output.note,
                "loggedAt" to output.loggedAt,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("fason_isler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Üretim Çıktısı Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Batch output sync fail: $err", ex)
                    Toast.makeText(getApplication(), "Üretim Bulut Hatası: $err", Toast.LENGTH_SHORT).show()
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Firestore exception: ${e.message}", e)
        }
    }

    // --- Workshop Expense Actions with Cloud Sync ---
    fun addOrUpdateExpense(expense: ExpenseEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val account = userAccount.value
            val isNew = (expense.id == 0L)

            val expenseToSave = expense.copy(
                createdBy = expense.createdBy ?: currentUserName,
                workshopId = expense.workshopId ?: account?.companyName ?: "Yerel Atölye"
            )

            val savedId = if (isNew) {
                repository.insertExpense(expenseToSave)
            } else {
                repository.updateExpense(expenseToSave)
                expenseToSave.id
            }
            val updatedExp = if (isNew) expenseToSave.copy(id = savedId) else expenseToSave
            syncExpenseToFirestore(updatedExp, showToast = false)

            // Log işlemi: Kullanıcı Adı/Rolü - Tarih/Saat - Yapılan İşlem
            val actionDesc = if (isNew) {
                "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Yeni Gider Eklendi: ${updatedExp.title} (${String.format(Locale("tr", "TR"), "%,.0f ₺", updatedExp.amount)}) [${updatedExp.category}]"
            } else {
                "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Gider Güncellendi: ${updatedExp.title} (${String.format(Locale("tr", "TR"), "%,.0f ₺", updatedExp.amount)})"
            }
            logAction(
                actionType = if (isNew) "GİDER_EKLEME" else "GİDER_GÜNCELLEME",
                description = actionDesc,
                targetItem = "Gider"
            )

            Toast.makeText(getApplication(), if (isNew) "Gider başarıyla kaydedildi" else "Gider güncellendi", Toast.LENGTH_SHORT).show()
            onComplete()
        }
    }

    fun deleteExpense(expenseId: Long, expenseTitle: String = "Gider") {
        viewModelScope.launch {
            repository.deleteExpenseById(expenseId)
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (!authUid.isNullOrBlank() && companyId.isNotBlank()) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("giderler").document("${companyId}_exp_$expenseId").delete()
                }
            } catch (_: Exception) {}

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            logAction(
                actionType = "GİDER_SİLME",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - Gider Silindi: $expenseTitle (ID: $expenseId)",
                targetItem = "Gider"
            )
        }
    }

    /**
     * Tekrarlayan Gider Mantığı:
     * 'Her Ay Tekrarla' seçilen giderler, yeni aya geçildiğinde otomatik olarak o ayın listesine eklenir.
     */
    fun checkAndProcessRecurringExpenses(targetYearMonth: String = _selectedYearMonth.value) {
        viewModelScope.launch {
            try {
                val addedList = repository.processRecurringExpensesForMonth(targetYearMonth)
                for (exp in addedList) {
                    syncExpenseToFirestore(exp, showToast = false)
                }
            } catch (e: Exception) {
                Log.e("RecurringExpenses", "Hata: ${e.message}", e)
            }
        }
    }

    // --- Audit Log Actions & Cloud Sync ---
    fun getCurrentOperatorInfo(): Triple<String, String, String> {
        val fbUser = try { FirebaseAuth.getInstance().currentUser } catch (_: Exception) { null }
        val account = userAccount.value
        val role = userRole.value

        // Kimlik Eşleştirme: Öncelik FirebaseAuth.getInstance().currentUser?.displayName
        val fbName = fbUser?.displayName?.takeIf { it.isNotBlank() }
        val accName = account?.displayName?.takeIf { it.isNotBlank() }
        val fbEmail = fbUser?.email?.takeIf { it.isNotBlank() }

        val userName = fbName
            ?: accName
            ?: fbEmail?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: (if (role.displayName.isNotBlank() && role != UserRole.PATRON) role.displayName else null)
            ?: "Yetkili Kullanıcı"

        val userRoleName = role.displayName.takeIf { it.isNotBlank() } ?: "Yönetici"
        val userEmail = fbEmail ?: account?.email ?: "sistem@yerel"

        return Triple(userName, userRoleName, userEmail)
    }

    fun logAction(
        actionType: String,
        description: String,
        targetItem: String? = null,
        workshopId: String? = null
    ) {
        viewModelScope.launch {
            try {
                val (userName, userRoleName, userEmail) = getCurrentOperatorInfo()
                val account = userAccount.value

                val log = AuditLogEntity(
                    userName = userName,
                    userRole = userRoleName,
                    userEmail = userEmail,
                    actionType = actionType,
                    description = description,
                    targetItem = targetItem,
                    timestamp = System.currentTimeMillis(),
                    formattedDate = TimeUtils.getNowDateTimeString(),
                    workshopId = workshopId ?: account?.companyName ?: "Yerel Atölye"
                )
                // Güvenlik kilitleri gevşetildi: Doğrudan ve öncelikle yerel Room veritabanına kaydet
                repository.insertAuditLog(log)

                // Arka planda Firestore 'islem_gecmisi' koleksiyonuna eşitlemeye çalış (hata durumunda yerel kaydı asla engellemez)
                syncAuditLogToFirestore(log)
            } catch (e: Exception) {
                Log.w("AuditLog", "Log kayıt güvenlik koruması: ${e.message}")
                try {
                    val (userName, userRoleName, userEmail) = getCurrentOperatorInfo()
                    val fallbackLog = AuditLogEntity(
                        userName = userName,
                        userRole = userRoleName,
                        userEmail = userEmail,
                        actionType = actionType,
                        description = description,
                        targetItem = targetItem,
                        timestamp = System.currentTimeMillis(),
                        formattedDate = TimeUtils.getNowDateTimeString(),
                        workshopId = "Yerel Atölye"
                    )
                    repository.insertAuditLog(fallbackLog)
                } catch (_: Exception) {}
            }
        }
    }

    private fun syncAuditLogToFirestore(log: AuditLogEntity) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_log_${log.timestamp}_${(1000..9999).random()}"
            val data = hashMapOf<String, Any?>(
                "id" to log.id,
                "companyId" to companyId,
                "userName" to log.userName,
                "userRole" to log.userRole,
                "userEmail" to log.userEmail,
                "actionType" to log.actionType,
                "description" to log.description,
                "targetItem" to log.targetItem,
                "timestamp" to log.timestamp,
                "formattedDate" to log.formattedDate,
                "workshopId" to log.workshopId
            )
            db.collection("islem_gecmisi")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnFailureListener { ex ->
                    Log.w("AuditLogSync", "Firestore islem_gecmisi hatası: ${ex.message}")
                }
        } catch (e: Exception) {
            Log.w("AuditLogSync", "Firestore log exception: ${e.message}")
        }
    }

    private fun syncExpenseToFirestore(expense: ExpenseEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_exp_${expense.id}"
            val data = hashMapOf<String, Any?>(
                "id" to expense.id,
                "companyId" to companyId,
                "title" to expense.title,
                "category" to expense.category,
                "amount" to expense.amount,
                "date" to expense.date,
                "yearMonth" to expense.yearMonth,
                "isRecurring" to expense.isRecurring,
                "note" to expense.note,
                "createdBy" to expense.createdBy,
                "workshopId" to expense.workshopId,
                "createdAt" to expense.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("giderler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Gider Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Expense sync fail: $err", ex)
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Expense Firestore exception: ${e.message}", e)
        }
    }

    // --- Income Actions with Cloud Sync ---
    fun addOrUpdateIncome(income: IncomeEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val savedId = if (income.id == 0L) {
                repository.insertIncome(income)
            } else {
                repository.updateIncome(income)
                income.id
            }
            val updatedInc = if (income.id == 0L) income.copy(id = savedId) else income
            syncIncomeToFirestore(updatedInc, showToast = false)
            onComplete()
        }
    }

    fun deleteIncome(incomeId: Long) {
        viewModelScope.launch {
            repository.deleteIncomeById(incomeId)
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (!authUid.isNullOrBlank() && companyId.isNotBlank()) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("gelirler").document("${companyId}_inc_$incomeId").delete()
                }
            } catch (_: Exception) {}
        }
    }

    fun receiveBatchPayment(
        batch: JobBatchEntity,
        amount: Double,
        paymentDate: String = _selectedDate.value,
        paymentMethod: String = "Banka / Havale",
        note: String? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (amount <= 0.0) return@launch
            val ym = if (paymentDate.length >= 7) paymentDate.take(7) else _selectedYearMonth.value
            val income = IncomeEntity(
                title = "Parti Tahsilatı: ${batch.batchCode} (${batch.clientName})",
                category = "Fason Parti Tahsilatı",
                amount = amount,
                date = paymentDate,
                yearMonth = ym,
                batchId = batch.id,
                clientName = batch.clientName,
                paymentMethod = paymentMethod,
                note = note ?: "${batch.itemName} fason üretim tahsilatı"
            )
            val savedId = repository.insertIncome(income)
            syncIncomeToFirestore(income.copy(id = savedId), showToast = true)
            onComplete()
        }
    }

    private fun syncIncomeToFirestore(income: IncomeEntity, showToast: Boolean = false) {
        try {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) return
            val db = FirebaseFirestore.getInstance()
            val docId = "${companyId}_inc_${income.id}"
            val data = hashMapOf<String, Any?>(
                "id" to income.id,
                "companyId" to companyId,
                "title" to income.title,
                "category" to income.category,
                "amount" to income.amount,
                "date" to income.date,
                "yearMonth" to income.yearMonth,
                "batchId" to income.batchId,
                "clientName" to income.clientName,
                "paymentMethod" to income.paymentMethod,
                "note" to income.note,
                "createdAt" to income.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            db.collection("gelirler")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    if (showToast) {
                        Toast.makeText(getApplication(), "Gelir/Tahsilat Buluta Kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { ex ->
                    val err = ex.localizedMessage ?: ex.message ?: "Bilinmeyen hata"
                    Log.e("FirestoreSync", "Income sync fail: $err", ex)
                }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Income Firestore exception: ${e.message}", e)
        }
    }

    // --- Salary Payment Actions with Cloud Sync ---
    fun markSalaryPaid(
        employee: EmployeeEntity,
        amount: Double,
        paymentDate: String = _selectedDate.value,
        paymentMethod: String = "Banka / Havale",
        note: String? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val ym = _selectedYearMonth.value
            val recordId = repository.markSalaryPaid(
                employee = employee,
                yearMonth = ym,
                amount = amount,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod,
                note = note
            )
            val paymentRecord = SalaryPaymentRecordEntity(
                id = recordId,
                employeeId = employee.id,
                yearMonth = ym,
                isPaid = true,
                paidAmount = amount,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod,
                note = note
            )
            syncSalaryPaymentRecordToFirestore(paymentRecord, showToast = true)

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            logAction(
                actionType = "MAAŞ_ÖDEMESİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${employee.fullName} çalışanına ${TimeUtils.formatYearMonthToDisplay(ym)} maaşı ödendi (${String.format(Locale("tr", "TR"), "%,.0f ₺", amount)}) [$paymentMethod]",
                targetItem = "Maaş"
            )

            onComplete()
        }
    }

    fun markSalaryUnpaid(employeeId: Long, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val ym = _selectedYearMonth.value
            repository.markSalaryUnpaid(employeeId, ym)
            try {
                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId()
                if (!authUid.isNullOrBlank() && companyId.isNotBlank()) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("avans_odemeler")
                        .document("${companyId}_pay_${employeeId}_$ym")
                        .delete()
                        .addOnSuccessListener {
                            Log.d("FirestoreSync", "Salary unpaid marked in cloud")
                        }
                        .addOnFailureListener { ex ->
                            Log.e("FirestoreSync", "Salary unpaid mark fail in cloud: ${ex.message}", ex)
                        }
                }
            } catch (_: Exception) {}

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            val emp = allEmployees.value.find { it.id == employeeId }
            logAction(
                actionType = "MAAŞ_İPTAL",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${emp?.fullName ?: "Personel #$employeeId"} için $ym maaş ödeme kaydı iptal edildi",
                targetItem = "Maaş"
            )

            onComplete()
        }
    }

    fun markAllSalariesPaid(
        paymentDate: String = _selectedDate.value,
        paymentMethod: String = "Banka / Havale",
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val summaries = monthlySummaries.value
            val ym = _selectedYearMonth.value
            repository.markAllSalariesPaidForMonth(
                summaries = summaries,
                yearMonth = ym,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod
            )
            summaries.filter { !it.isSalaryPaid && it.salaryCalculation.netPayableSalary > 0 }.forEach { s ->
                val rec = SalaryPaymentRecordEntity(
                    employeeId = s.employee.id,
                    yearMonth = ym,
                    isPaid = true,
                    paidAmount = s.salaryCalculation.netPayableSalary,
                    paymentDate = paymentDate,
                    paymentMethod = paymentMethod,
                    note = "${TimeUtils.formatYearMonthToDisplay(ym)} dönemi toplu maaş ödemesi"
                )
                syncSalaryPaymentRecordToFirestore(rec, showToast = false)
            }

            val (currentUserName, currentRoleName, _) = getCurrentOperatorInfo()
            logAction(
                actionType = "TOPLU_MAAŞ_ÖDEMESİ",
                description = "$currentUserName ($currentRoleName) - ${TimeUtils.getNowDateTimeString()} - ${TimeUtils.formatYearMonthToDisplay(ym)} dönemi için tüm personelin maaşları ödendi [$paymentMethod]",
                targetItem = "Maaş"
            )

            Toast.makeText(getApplication(), "Tüm maaşlar ödendi ve buluta senkronize edildi", Toast.LENGTH_SHORT).show()
            onComplete()
        }
    }

    // ==========================================
    // 🚀 MASTER BULK CLOUD SYNC FUNCTION
    // Scans all local Room tables and uploads to Firestore
    // ==========================================
    fun syncAllDataToCloud(onResult: ((totalSuccess: Int, totalFail: Int, message: String) -> Unit)? = null) {
        viewModelScope.launch {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            val companyId = resolveActiveCompanyId()
            if (authUid.isNullOrBlank() || companyId.isBlank()) {
                Toast.makeText(getApplication(), "Bulut yedekleme için önce oturum açmalısınız.", Toast.LENGTH_SHORT).show()
                onResult?.invoke(0, 0, "Oturum gerekli")
                return@launch
            }

            _isSyncingAllData.value = true
            _syncStatusMessage.value = "Tüm yerel veriler taranıyor..."

            try {
                val employees = database.employeeDao().getAllEmployeesDirect()
                val attendances = database.attendanceDao().getAllAttendanceDirect()
                val adjustments = database.salaryAdjustmentDao().getAllAdjustmentsDirect()
                val salaryRecords = database.salaryPaymentRecordDao().getAllRecordsDirect()
                val batches = database.jobBatchDao().getAllBatchesDirect()
                val outputs = database.batchOutputDao().getAllOutputsDirect()
                val expenses = database.expenseDao().getAllExpensesDirect()
                val incomes = database.incomeDao().getAllIncomesDirect()
                val settings = database.settingsDao().getSettingsDirect()

                val totalItems = employees.size + attendances.size + adjustments.size +
                        salaryRecords.size + batches.size + outputs.size +
                        expenses.size + incomes.size + (if (settings != null) 1 else 0)

                if (totalItems == 0) {
                    _isSyncingAllData.value = false
                    _syncStatusMessage.value = null
                    Toast.makeText(getApplication(), "Buluta aktarılacak yerel veri bulunamadı.", Toast.LENGTH_SHORT).show()
                    onResult?.invoke(0, 0, "Aktarılacak veri yok")
                    return@launch
                }

                val db = FirebaseFirestore.getInstance()
                var completedCount = 0
                var successCount = 0
                var failCount = 0
                var lastError: String? = null

                fun checkCompletion() {
                    completedCount++
                    _syncStatusMessage.value = "Buluta aktarılıyor: $completedCount / $totalItems"
                    if (completedCount >= totalItems) {
                        _isSyncingAllData.value = false
                        _syncStatusMessage.value = null
                        if (failCount == 0) {
                            Toast.makeText(
                                getApplication(),
                                "🎉 Tüm Veriler Buluta Yedeklendi! ($successCount kayıt Firestore'a aktarıldı)",
                                Toast.LENGTH_LONG
                            ).show()
                            onResult?.invoke(successCount, 0, "Başarılı")
                        } else {
                            Toast.makeText(
                                getApplication(),
                                "⚠️ $successCount kayıt aktarıldı, $failCount hata: $lastError",
                                Toast.LENGTH_LONG
                            ).show()
                            onResult?.invoke(successCount, failCount, lastError ?: "Hata oluştu")
                        }
                    }
                }

                // 1. Employees -> "employees"
                employees.forEach { emp ->
                    val data = hashMapOf<String, Any>(
                        "id" to emp.id,
                        "companyId" to companyId,
                        "ownerEmail" to companyId,
                        "fullName" to emp.fullName,
                        "department" to emp.department,
                        "roleTitle" to emp.roleTitle,
                        "phone" to emp.phone,
                        "baseSalary" to emp.baseSalary,
                        "salaryType" to emp.salaryType.name,
                        "startDate" to emp.startDate,
                        "isActive" to emp.isActive,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("employees").document("${companyId}_${emp.id}").set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Employee sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 2. Yoklamalar -> "yoklamalar"
                attendances.forEach { att ->
                    val docId = "${companyId}_${att.employeeId}_${att.date}"
                    val data = hashMapOf<String, Any?>(
                        "id" to docId,
                        "companyId" to companyId,
                        "employeeId" to att.employeeId,
                        "date" to att.date,
                        "status" to att.status.name,
                        "arrivalTime" to att.arrivalTime,
                        "departureTime" to att.departureTime,
                        "lateMinutes" to att.lateMinutes,
                        "earlyMinutes" to att.earlyMinutes,
                        "overtimeMinutes" to att.overtimeMinutes,
                        "note" to att.note,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("yoklamalar").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Attendance sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 3. Avans & Kesinti & Primler -> "avans_odemeler"
                adjustments.forEach { adj ->
                    val docId = "${companyId}_adj_${adj.id}"
                    val data = hashMapOf<String, Any?>(
                        "id" to adj.id,
                        "companyId" to companyId,
                        "recordType" to "AVANS_KESINTI_PRIM",
                        "type" to adj.type.name,
                        "employeeId" to adj.employeeId,
                        "yearMonth" to adj.yearMonth,
                        "amount" to adj.amount,
                        "note" to adj.note,
                        "date" to adj.date,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("avans_odemeler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Adjustment sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 4. Maaş Ödemeleri -> "avans_odemeler"
                salaryRecords.forEach { rec ->
                    val docId = "${companyId}_pay_${rec.employeeId}_${rec.yearMonth}"
                    val data = hashMapOf<String, Any?>(
                        "id" to rec.id,
                        "companyId" to companyId,
                        "recordType" to "MAAS_ODEMESI",
                        "employeeId" to rec.employeeId,
                        "yearMonth" to rec.yearMonth,
                        "isPaid" to rec.isPaid,
                        "paidAmount" to rec.paidAmount,
                        "paymentDate" to rec.paymentDate,
                        "paymentMethod" to rec.paymentMethod,
                        "expenseId" to rec.expenseId,
                        "note" to rec.note,
                        "recordedAt" to rec.recordedAt,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("avans_odemeler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Salary record sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 5. Fason Parti İşleri -> "fason_isler"
                batches.forEach { batch ->
                    val docId = "${companyId}_batch_${batch.id}"
                    val data = hashMapOf<String, Any?>(
                        "id" to batch.id,
                        "companyId" to companyId,
                        "recordType" to "PARTI_IS",
                        "batchCode" to batch.batchCode,
                        "clientName" to batch.clientName,
                        "itemName" to batch.itemName,
                        "targetQuantity" to batch.targetQuantity,
                        "unitPrice" to batch.unitPrice,
                        "startDate" to batch.startDate,
                        "deadlineDate" to batch.deadlineDate,
                        "status" to batch.status,
                        "note" to batch.note,
                        "createdAt" to batch.createdAt,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("fason_isler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Batch sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 6. Üretim Çıktıları -> "fason_isler"
                outputs.forEach { out ->
                    val docId = "${companyId}_output_${out.id}"
                    val data = hashMapOf<String, Any?>(
                        "id" to out.id,
                        "companyId" to companyId,
                        "recordType" to "URETIM_CIKTISI",
                        "batchId" to out.batchId,
                        "outputDate" to out.outputDate,
                        "quantity" to out.quantity,
                        "note" to out.note,
                        "loggedAt" to out.loggedAt,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("fason_isler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Output sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 7. Giderler -> "giderler"
                expenses.forEach { exp ->
                    val docId = "${companyId}_exp_${exp.id}"
                    val data = hashMapOf<String, Any?>(
                        "id" to exp.id,
                        "companyId" to companyId,
                        "title" to exp.title,
                        "category" to exp.category,
                        "amount" to exp.amount,
                        "date" to exp.date,
                        "yearMonth" to exp.yearMonth,
                        "isRecurring" to exp.isRecurring,
                        "note" to exp.note,
                        "createdAt" to exp.createdAt,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("giderler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Expense sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 8. Gelirler -> "gelirler"
                incomes.forEach { inc ->
                    val docId = "${companyId}_inc_${inc.id}"
                    val data = hashMapOf<String, Any?>(
                        "id" to inc.id,
                        "companyId" to companyId,
                        "title" to inc.title,
                        "category" to inc.category,
                        "amount" to inc.amount,
                        "date" to inc.date,
                        "yearMonth" to inc.yearMonth,
                        "batchId" to inc.batchId,
                        "clientName" to inc.clientName,
                        "paymentMethod" to inc.paymentMethod,
                        "note" to inc.note,
                        "createdAt" to inc.createdAt,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("gelirler").document(docId).set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Income sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }

                // 9. Company Settings -> "company_settings"
                if (settings != null) {
                    val data = hashMapOf<String, Any>(
                        "id" to settings.id,
                        "companyId" to companyId,
                        "companyName" to settings.companyName,
                        "workDaysOfWeek" to settings.workDaysOfWeek,
                        "shiftStartTime" to settings.shiftStartTime,
                        "shiftEndTime" to settings.shiftEndTime,
                        "lunchBreakMinutes" to settings.lunchBreakMinutes,
                        "gracePeriodMinutes" to settings.gracePeriodMinutes,
                        "overtimeMultiplier" to settings.overtimeMultiplier,
                        "monthlyStandardWorkDays" to settings.monthlyStandardWorkDays,
                        "deductLateArrivals" to settings.deductLateArrivals,
                        "deductEarlyLeaves" to settings.deductEarlyLeaves,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    db.collection("company_settings").document("${companyId}_settings").set(data, SetOptions.merge())
                        .addOnSuccessListener { successCount++; checkCompletion() }
                        .addOnFailureListener { ex ->
                            failCount++
                            lastError = ex.localizedMessage ?: ex.message
                            Log.e("FirestoreSync", "Settings sync fail: $lastError", ex)
                            checkCompletion()
                        }
                }
            } catch (e: Exception) {
                _isSyncingAllData.value = false
                _syncStatusMessage.value = null
                val err = e.localizedMessage ?: e.message ?: "Firestore bağlantı hatası"
                Log.e("FirestoreSync", "Master sync error: $err", e)
                Toast.makeText(getApplication(), "Firestore Hatası: $err", Toast.LENGTH_LONG).show()
                onResult?.invoke(0, 0, err)
            }
        }
    }

    // Google Sign-In and Subscription Actions

    fun verifyPassword(email: String, inputPassword: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val trimmedInput = inputPassword.trim()
        if (cleanEmail.isBlank() || trimmedInput.isBlank()) return false

        val saved = sharedPrefs.getString("account_password_$cleanEmail", null)
        if (saved.isNullOrBlank()) return false

        val matches = PasswordHasher.verify(trimmedInput, saved)
        // Migrate legacy plaintext password to salted SHA-256 hash on first successful check
        if (matches && !PasswordHasher.isHashed(saved)) {
            sharedPrefs.edit()
                .putString("account_password_$cleanEmail", PasswordHasher.hash(trimmedInput))
                .apply()
        }
        return matches
    }

    fun setPasswordForEmail(email: String, password: String) {
        val cleanEmail = email.trim().lowercase()
        val trimmed = password.trim()
        if (cleanEmail.isBlank() || trimmed.isBlank() || trimmed == "GoogleAccountAuth") return
        sharedPrefs.edit()
            .putString("account_password_$cleanEmail", PasswordHasher.hash(trimmed))
            .apply()
    }

    fun getPasswordForEmail(email: String): String {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) return ""
        return sharedPrefs.getString("account_password_$cleanEmail", null) ?: ""
    }

    fun loginExistingUserWithGoogle(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        uid: String? = null,
        password: String = "GoogleAccountAuth",
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()
            val effectiveUid = uid?.trim()?.ifBlank { null }
                ?: FirebaseAuth.getInstance().currentUser?.uid
                ?: ("usr_" + cleanEmail.replace("@", "_at_").replace(".", "_"))

            Log.d("AttendanceAuth", "loginExistingUserWithGoogle for $cleanEmail, uid=$effectiveUid")

            // Wipe local Room before checking to guarantee strict data isolation
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            _needsOnboarding.value = false
            _pendingGoogleUser.value = null
            _isCheckingUserInFirestore.value = true

            try {
                val db = FirebaseFirestore.getInstance()

                // Check by UID first
                db.collection("users").document(effectiveUid).get()
                    .addOnSuccessListener { uidDoc ->
                        if (uidDoc.exists()) {
                            Log.d("AttendanceAuth", "User exists by UID: $effectiveUid")
                            handleExistingFirestoreUser(
                                doc = uidDoc,
                                cleanEmail = cleanEmail,
                                effectiveUid = effectiveUid,
                                displayName = displayName,
                                photoUrl = photoUrl,
                                password = password,
                                targetRole = UserRole.PATRON,
                                onResult = { onResult(true, null) }
                            )
                        } else {
                            // Check by email document
                            db.collection("users").document(cleanEmail).get()
                                .addOnSuccessListener { emailDoc ->
                                    if (emailDoc.exists()) {
                                        Log.d("AttendanceAuth", "User exists by email doc: $cleanEmail")
                                        handleExistingFirestoreUser(
                                            doc = emailDoc,
                                            cleanEmail = cleanEmail,
                                            effectiveUid = effectiveUid,
                                            displayName = displayName,
                                            photoUrl = photoUrl,
                                            password = password,
                                            targetRole = UserRole.PATRON,
                                            onResult = { onResult(true, null) }
                                        )
                                    } else {
                                        // Query by email field
                                        db.collection("users").whereEqualTo("email", cleanEmail).limit(1).get()
                                            .addOnSuccessListener { querySnap ->
                                                if (!querySnap.isEmpty) {
                                                    Log.d("AttendanceAuth", "User exists by email query: $cleanEmail")
                                                    handleExistingFirestoreUser(
                                                        doc = querySnap.documents[0],
                                                        cleanEmail = cleanEmail,
                                                        effectiveUid = effectiveUid,
                                                        displayName = displayName,
                                                        photoUrl = photoUrl,
                                                        password = password,
                                                        targetRole = UserRole.PATRON,
                                                        onResult = { onResult(true, null) }
                                                    )
                                                } else {
                                                    // NO ACCOUNT FOUND! BLOCK LOGIN!
                                                    Log.w("AttendanceAuth", "No user found in Firestore for $cleanEmail / $effectiveUid")
                                                    viewModelScope.launch {
                                                        withContext(Dispatchers.IO) {
                                                            database.clearAllTables()
                                                        }
                                                        _isCheckingUserInFirestore.value = false
                                                        _needsOnboarding.value = false
                                                        _pendingGoogleUser.value = null
                                                        onResult(false, "Kayıtlı hesap bulunamadı, lütfen önce hesap oluşturun")
                                                    }
                                                }
                                            }
                                            .addOnFailureListener { ex ->
                                                Log.e("AttendanceAuth", "Firestore error: ${ex.message}")
                                                _isCheckingUserInFirestore.value = false
                                                onResult(false, "Bağlantı hatası: ${ex.localizedMessage ?: ex.message}")
                                            }
                                    }
                                }
                                .addOnFailureListener { ex ->
                                    Log.e("AttendanceAuth", "Firestore error: ${ex.message}")
                                    _isCheckingUserInFirestore.value = false
                                    onResult(false, "Bağlantı hatası: ${ex.localizedMessage ?: ex.message}")
                                }
                        }
                    }
                    .addOnFailureListener { ex ->
                        Log.e("AttendanceAuth", "Firestore error: ${ex.message}")
                        _isCheckingUserInFirestore.value = false
                        onResult(false, "Bağlantı hatası: ${ex.localizedMessage ?: ex.message}")
                    }
            } catch (e: Exception) {
                Log.e("AttendanceAuth", "Exception during login check: ${e.message}", e)
                _isCheckingUserInFirestore.value = false
                onResult(false, "Giriş işlemi başarısız: ${e.localizedMessage ?: e.message}")
            }
        }
    }

    fun registerNewUserWithGoogle(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        uid: String? = null,
        onResult: (alreadyExists: Boolean, message: String?) -> Unit
    ) {
        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()
            val effectiveUid = uid?.trim()?.ifBlank { null }
                ?: FirebaseAuth.getInstance().currentUser?.uid
                ?: ("usr_" + cleanEmail.replace("@", "_at_").replace(".", "_"))

            Log.d("AttendanceAuth", "registerNewUserWithGoogle for $cleanEmail, uid=$effectiveUid")

            // Wipe local Room before registering to guarantee strict data isolation
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            _isCheckingUserInFirestore.value = true

            try {
                val db = FirebaseFirestore.getInstance()

                // Check if user already exists in Firestore
                db.collection("users").document(effectiveUid).get()
                    .addOnSuccessListener { uidDoc ->
                        if (uidDoc.exists()) {
                            Log.d("AttendanceAuth", "Account already exists for $effectiveUid, signing in directly...")
                            handleExistingFirestoreUser(
                                doc = uidDoc,
                                cleanEmail = cleanEmail,
                                effectiveUid = effectiveUid,
                                displayName = displayName,
                                photoUrl = photoUrl,
                                password = "GoogleAccountAuth",
                                targetRole = UserRole.PATRON,
                                onResult = {
                                    val savedRole = uidDoc.getString("role") ?: "Kullanıcı"
                                    onResult(true, "Bu Google hesabı zaten kayıtlı ($savedRole). Sisteme doğrudan giriş yapıldı.")
                                }
                            )
                        } else {
                            db.collection("users").document(cleanEmail).get()
                                .addOnSuccessListener { emailDoc ->
                                    if (emailDoc.exists()) {
                                        Log.d("AttendanceAuth", "Account already exists for $cleanEmail, signing in directly...")
                                        handleExistingFirestoreUser(
                                            doc = emailDoc,
                                            cleanEmail = cleanEmail,
                                            effectiveUid = effectiveUid,
                                            displayName = displayName,
                                            photoUrl = photoUrl,
                                            password = "GoogleAccountAuth",
                                            targetRole = UserRole.PATRON,
                                            onResult = {
                                                val savedRole = emailDoc.getString("role") ?: "Kullanıcı"
                                                onResult(true, "Bu Google hesabı zaten kayıtlı ($savedRole). Sisteme doğrudan giriş yapıldı.")
                                            }
                                        )
                                    } else {
                                        // User does NOT exist in Firestore -> Proceed to mandatory Onboarding!
                                        Log.d("AttendanceAuth", "New user confirmed. Triggering mandatory Onboarding Setup Screen.")
                                        viewModelScope.launch {
                                            withContext(Dispatchers.IO) {
                                                database.clearAllTables()
                                            }
                                            _isCheckingUserInFirestore.value = false
                                            _pendingGoogleUser.value = PendingGoogleUser(
                                                email = cleanEmail,
                                                displayName = displayName,
                                                photoUrl = photoUrl,
                                                uid = effectiveUid
                                            )
                                            _needsOnboarding.value = true
                                            onResult(false, null)
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    _isCheckingUserInFirestore.value = false
                                    _pendingGoogleUser.value = PendingGoogleUser(cleanEmail, displayName, photoUrl, effectiveUid)
                                    _needsOnboarding.value = true
                                    onResult(false, null)
                                }
                        }
                    }
                    .addOnFailureListener {
                        _isCheckingUserInFirestore.value = false
                        _pendingGoogleUser.value = PendingGoogleUser(cleanEmail, displayName, photoUrl, effectiveUid)
                        _needsOnboarding.value = true
                        onResult(false, null)
                    }
            } catch (e: Exception) {
                _isCheckingUserInFirestore.value = false
                _pendingGoogleUser.value = PendingGoogleUser(cleanEmail, displayName, photoUrl, effectiveUid)
                _needsOnboarding.value = true
                onResult(false, null)
            }
        }
    }

    fun loginWithGoogle(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        uid: String? = null,
        password: String = "GoogleAccountAuth",
        targetRole: UserRole = UserRole.PATRON,
        onComplete: (isExistingUser: Boolean) -> Unit = {}
    ) {
        loginWithGoogleExtended(
            email = email,
            displayName = displayName,
            photoUrl = photoUrl,
            uid = uid,
            password = password,
            targetRole = targetRole,
            onResult = onComplete
        )
    }

    fun checkRoleAuthorizationAndProceed(
        targetRole: UserRole,
        onResult: (hasAccess: Boolean, message: String?) -> Unit
    ) {
        viewModelScope.launch {
            val googleUser = _authenticatedGoogleUser.value ?: _pendingGoogleUser.value
            if (googleUser == null) {
                onResult(false, "Oturum açmış Google kullanıcısı bulunamadı.")
                return@launch
            }
            val cleanEmail = googleUser.email.trim().lowercase()
            val effectiveUid = googleUser.uid?.trim()?.ifBlank { null }
                ?: FirebaseAuth.getInstance().currentUser?.uid
                ?: ("usr_" + cleanEmail.replace("@", "_at_").replace(".", "_"))

            _isCheckingUserInFirestore.value = true

            withContext(Dispatchers.IO) {
                try {
                    val db = FirebaseFirestore.getInstance()
                    val isSuperAdmin = isVerifiedSuperAdmin(cleanEmail)

                    when (targetRole) {
                        UserRole.PATRON -> {
                            var userDoc: DocumentSnapshot? = null

                            // Super admin has direct master access to Patron portal
                            if (isSuperAdmin) {
                                handleRoleAuthorized(null, cleanEmail, effectiveUid, googleUser, UserRole.PATRON)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                                return@withContext
                            }

                            // 1. UID ile users dokümanı kontrolü (SADECE PATRON rolü)
                            try {
                                val d = Tasks.await(db.collection("users").document(effectiveUid).get())
                                if (d.exists()) {
                                    val r = d.getString("role")
                                    if (r == "PATRON" || (r == null && (d.contains("companyName") || d.contains("workshopName")))) {
                                        userDoc = d
                                    }
                                }
                            } catch (e: Exception) {
                                Log.w("AttendanceAuth", "patron uid check: ${e.message}")
                            }

                            // 2. Email ile users dokümanı kontrolü
                            if (userDoc == null) {
                                try {
                                    val d = Tasks.await(db.collection("users").document(cleanEmail).get())
                                    if (d.exists()) {
                                        val r = d.getString("role")
                                        if (r == "PATRON" || (r == null && (d.contains("companyName") || d.contains("workshopName")))) {
                                            userDoc = d
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "patron email doc check: ${e.message}")
                                }
                            }

                            // 3. Email alanı ile users sorgusu
                            if (userDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("users").whereEqualTo("email", cleanEmail).limit(1).get())
                                    if (!q.isEmpty) {
                                        val d = q.documents[0]
                                        val r = d.getString("role")
                                        if (r == "PATRON" || (r == null && (d.contains("companyName") || d.contains("workshopName")))) {
                                            userDoc = d
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "patron email query check: ${e.message}")
                                }
                            }

                            // 4. Workshops koleksiyonu kontrolü (ownerEmail veya doc ID)
                            if (userDoc == null) {
                                try {
                                    val d = Tasks.await(db.collection("workshops").document(cleanEmail).get())
                                    if (d.exists()) {
                                        userDoc = d
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "patron workshop doc check: ${e.message}")
                                }
                            }

                            if (userDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("workshops").whereEqualTo("ownerEmail", cleanEmail).limit(1).get())
                                    if (!q.isEmpty) {
                                        userDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "patron workshop query check: ${e.message}")
                                }
                            }

                            if (userDoc != null) {
                                handleRoleAuthorized(userDoc, cleanEmail, effectiveUid, googleUser, UserRole.PATRON)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(false, "Bu e-posta adresi için tanımlı bir patron veya atölye kaydı bulunmuyor.")
                                }
                            }
                        }

                        UserRole.USTA -> {
                            var ustaDoc: DocumentSnapshot? = null

                            // Super admin master test access
                            if (isSuperAdmin) {
                                handleRoleAuthorized(null, cleanEmail, effectiveUid, googleUser, UserRole.USTA)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                                return@withContext
                            }

                            // 1. UID ile users dokümanı
                            try {
                                val d = Tasks.await(db.collection("users").document(effectiveUid).get())
                                if (d.exists() && d.getString("role") == "USTA") {
                                    ustaDoc = d
                                }
                            } catch (e: Exception) {
                                Log.w("AttendanceAuth", "usta uid check: ${e.message}")
                            }

                            // 2. Email ile users dokümanı
                            if (ustaDoc == null) {
                                try {
                                    val d = Tasks.await(db.collection("users").document(cleanEmail).get())
                                    if (d.exists() && d.getString("role") == "USTA") {
                                        ustaDoc = d
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "usta email doc check: ${e.message}")
                                }
                            }

                            // 3. Email alanı ile users sorgusu
                            if (ustaDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("users").whereEqualTo("email", cleanEmail).whereEqualTo("role", "USTA").limit(1).get())
                                    if (!q.isEmpty) {
                                        ustaDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "usta email query check: ${e.message}")
                                }
                            }

                            // 4. Workshops koleksiyonunda yetkili usta olarak atanmış mı?
                            if (ustaDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("workshops").whereEqualTo("foremanEmail", cleanEmail).limit(1).get())
                                    if (!q.isEmpty) {
                                        ustaDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "usta workshop foreman query: ${e.message}")
                                }
                            }

                            // Demo / Destek hesabı
                            if (ustaDoc == null && cleanEmail == "usta@hilaltekstil.com") {
                                try {
                                    val d = Tasks.await(db.collection("users").document(cleanEmail).get())
                                    ustaDoc = if (d.exists()) d else null
                                } catch (_: Exception) {}
                            }

                            if (ustaDoc != null || cleanEmail == "usta@hilaltekstil.com") {
                                handleRoleAuthorized(ustaDoc, cleanEmail, effectiveUid, googleUser, UserRole.USTA)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(false, "Bu e-posta adresi için tanımlı bir usta yetkisi veya şirket bağlantısı bulunmuyor.")
                                }
                            }
                        }

                        UserRole.MUHASEBECI -> {
                            var acctDoc: DocumentSnapshot? = null

                            // Super admin master test access
                            if (isSuperAdmin) {
                                handleRoleAuthorized(null, cleanEmail, effectiveUid, googleUser, UserRole.MUHASEBECI)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                                return@withContext
                            }

                            // 1. UID ile users dokümanı
                            try {
                                val d = Tasks.await(db.collection("users").document(effectiveUid).get())
                                if (d.exists() && d.getString("role") == "MUHASEBECI") {
                                    acctDoc = d
                                }
                            } catch (e: Exception) {
                                Log.w("AttendanceAuth", "acct uid check: ${e.message}")
                            }

                            // 2. Email ile users dokümanı
                            if (acctDoc == null) {
                                try {
                                    val d = Tasks.await(db.collection("users").document(cleanEmail).get())
                                    if (d.exists() && d.getString("role") == "MUHASEBECI") {
                                        acctDoc = d
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "acct email doc check: ${e.message}")
                                }
                            }

                            // 3. Email alanı ile users sorgusu
                            if (acctDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("users").whereEqualTo("email", cleanEmail).whereEqualTo("role", "MUHASEBECI").limit(1).get())
                                    if (!q.isEmpty) {
                                        acctDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "acct email query check: ${e.message}")
                                }
                            }

                            // 4. Workshops koleksiyonunda accountantEmail veya muhasebeciEmail olarak atanmış mı?
                            if (acctDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("workshops").whereEqualTo("accountantEmail", cleanEmail).limit(1).get())
                                    if (!q.isEmpty) {
                                        acctDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "acct workshop accountantEmail query: ${e.message}")
                                }
                            }

                            if (acctDoc == null) {
                                try {
                                    val q = Tasks.await(db.collection("workshops").whereEqualTo("muhasebeciEmail", cleanEmail).limit(1).get())
                                    if (!q.isEmpty) {
                                        acctDoc = q.documents[0]
                                    }
                                } catch (e: Exception) {
                                    Log.w("AttendanceAuth", "acct workshop muhasebeciEmail query: ${e.message}")
                                }
                            }

                            if (acctDoc != null) {
                                handleRoleAuthorized(acctDoc, cleanEmail, effectiveUid, googleUser, UserRole.MUHASEBECI)
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(true, null)
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    _isCheckingUserInFirestore.value = false
                                    onResult(false, "Bu e-posta adresi için tanımlı bir mali müşavirlik veya muhasebe yetkisi bulunmuyor.")
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AttendanceAuth", "checkRoleAuthorizationAndProceed error: ${e.message}", e)
                    withContext(Dispatchers.Main) {
                        _isCheckingUserInFirestore.value = false
                        onResult(false, "Bağlantı hatası: ${e.localizedMessage ?: e.message}")
                    }
                }
            }
        }
    }

    private suspend fun handleRoleAuthorized(
        doc: DocumentSnapshot?,
        cleanEmail: String,
        effectiveUid: String,
        googleUser: PendingGoogleUser,
        targetRole: UserRole
    ) {
        val companyName = doc?.getString("companyName")
            ?: doc?.getString("workshopName")
            ?: if (googleUser.displayName.isNotBlank()) "${googleUser.displayName} Tekstil" else "Hilal Tekstil Ltd."
        val companyId = (doc?.getString("companyId") ?: cleanEmail).trim().lowercase()
        // Portal üzerinden rol/şirket değişiyorsa önceki şirketin personel ve yoklamalarını
        // yerelden temizle; yoksa başka şirketin verisi bu rolde görünür ve yanlış şirkete yazılabilir.
        val previousCompanyId = runCatching { resolveActiveCompanyId() }.getOrDefault("")
        if (previousCompanyId.isNotBlank() && !previousCompanyId.equals(companyId, ignoreCase = true)) {
            runCatching {
                withContext(Dispatchers.IO) {
                    database.attendanceDao().deleteAllAttendance()
                    database.employeeDao().deleteAllEmployees()
                }
            }
        }
        val authUid = FirebaseAuth.getInstance().currentUser?.uid
        if (!authUid.isNullOrBlank() && authUid == effectiveUid) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(authUid)
                    .set(
                        mapOf(
                            "uid" to authUid,
                            "email" to cleanEmail,
                            "role" to targetRole.name,
                            "companyId" to companyId,
                            "updatedAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
            } catch (e: Exception) {
                Log.w("AttendanceAuth", "handleRoleAuthorized users/$authUid sync: ${e.message}")
            }
        }
        val firstLogin = doc?.getLong("firstLoginTimestamp") ?: System.currentTimeMillis()
        val trialEnd = doc?.getLong("trialEndTimestamp") ?: (firstLogin + (40L * 24L * 60L * 60L * 1000L))
        val isSubActive = doc?.getBoolean("isSubscriptionActive") ?: false
        val subEnd = doc?.getLong("subscriptionEndTimestamp")

        val account = UserAccountEntity(
            id = 1,
            email = cleanEmail,
            displayName = doc?.getString("displayName") ?: googleUser.displayName.ifBlank { cleanEmail.substringBefore("@") },
            photoUrl = googleUser.photoUrl ?: doc?.getString("photoUrl"),
            password = "GoogleAccountAuth",
            firstLoginTimestamp = firstLogin,
            trialDurationDays = 40,
            trialEndTimestamp = trialEnd,
            isSubscriptionActive = isSubActive,
            subscriptionEndTimestamp = subEnd,
            companyName = companyName,
            taxOffice = doc?.getString("taxOffice") ?: "Merter Vergi Dairesi",
            taxNumber = doc?.getString("taxNumber") ?: "4820193810"
        )

        withContext(Dispatchers.IO) {
            database.userAccountDao().insertOrUpdateUserAccount(account)

            val currentSettings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()
            database.settingsDao().insertSettings(
                currentSettings.copy(
                    companyName = companyName,
                    shiftStartTime = doc?.getString("shiftStartTime") ?: currentSettings.shiftStartTime,
                    shiftEndTime = doc?.getString("shiftEndTime") ?: currentSettings.shiftEndTime,
                    workDaysOfWeek = doc?.getString("workDaysOfWeek") ?: currentSettings.workDaysOfWeek,
                    foremanEmail = doc?.getString("foremanEmail") ?: if (targetRole == UserRole.USTA) cleanEmail else if (targetRole == UserRole.PATRON && currentSettings.foremanEmail.equals(cleanEmail, ignoreCase = true)) "" else currentSettings.foremanEmail,
                    accountantEmail = doc?.getString("accountantEmail") ?: if (targetRole == UserRole.MUHASEBECI) cleanEmail else if (targetRole == UserRole.PATRON && currentSettings.accountantEmail.equals(cleanEmail, ignoreCase = true)) "" else currentSettings.accountantEmail
                )
            )
        }

        withContext(Dispatchers.Main) {
            saveActiveCompanyId(companyId)
            setUserRole(targetRole)
            _showPortalSelection.value = false
            _needsOnboarding.value = false

            when (targetRole) {
                UserRole.USTA -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.DAILY_ATTENDANCE
                    fetchForemanSpecificDataFromFirestore(cleanEmail)
                }
                UserRole.MUHASEBECI -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.ACCOUNTANT_PORTAL
                    fetchAccountantWorkshopsFromFirestore(cleanEmail)
                }
                UserRole.PATRON -> {
                    _currentTab.value = AppNavTab.DASHBOARD
                    fetchWorkshopSpecificDataFromFirestore(cleanEmail, companyId, effectiveUid)
                    startPatronNotificationListener()
                }
            }
        }
    }

    fun loginWithGoogleExtended(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        uid: String? = null,
        password: String = "GoogleAccountAuth",
        targetRole: UserRole = UserRole.PATRON,
        onResult: (isExistingUser: Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()
            val effectiveUid = uid?.trim()?.ifBlank { null }
                ?: FirebaseAuth.getInstance().currentUser?.uid
                ?: ("usr_" + cleanEmail.replace("@", "_at_").replace(".", "_"))

            Log.d("AttendanceAuth", "loginWithGoogleExtended initiated for email=$cleanEmail, uid=$effectiveUid, role=$targetRole")

            // =========================================================================
            // ADIM 1: Yerel Veri Temizliği (Local Wipe)
            // Farklı hesaba geçişte veya yeni hesap girişinde Oda (Room) veritabanındaki
            // tüm tabloları (clearAllTables()) derhal siliyoruz. Önbellekte eski hesaba ait
            // hiçbir veri kalmasın.
            // =========================================================================
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            _needsOnboarding.value = false
            _pendingGoogleUser.value = null
            _firestoreAccountantWorkshops.value = emptyList()
            sharedPrefs.edit()
                .putString("last_logged_in_email", cleanEmail)
                .putString("last_logged_in_uid", effectiveUid)
                .apply()
            if (password.isNotBlank() && password != "GoogleAccountAuth") {
                setPasswordForEmail(cleanEmail, password)
            }

            _isCheckingUserInFirestore.value = true

            // =========================================================================
            // ADIM 2: Firestore Kullanıcı Kontrolü
            // Google ile başarılı bir giriş yapıldıktan sonra, kullanıcının UID'sini
            // Firestore users koleksiyonunda ara.
            // =========================================================================
            try {
                val db = FirebaseFirestore.getInstance()

                // 2.1 Öncelikle kullanıcının UID'si ile Firestore'da ara
                db.collection("users").document(effectiveUid).get()
                    .addOnSuccessListener { uidDoc ->
                        if (uidDoc.exists()) {
                            Log.d("AttendanceAuth", "User exists in Firestore by UID: $effectiveUid")
                            handleExistingFirestoreUser(
                                doc = uidDoc,
                                cleanEmail = cleanEmail,
                                effectiveUid = effectiveUid,
                                displayName = displayName,
                                photoUrl = photoUrl,
                                password = password,
                                targetRole = targetRole,
                                onResult = onResult
                            )
                        } else {
                            // 2.2 UID dokümanı bulunamazsa e-posta bazlı kontrol et (önceki kayıtlarla uyumluluk)
                            db.collection("users").document(cleanEmail).get()
                                .addOnSuccessListener { emailDoc ->
                                    if (emailDoc.exists()) {
                                        Log.d("AttendanceAuth", "User exists in Firestore by email doc: $cleanEmail")
                                        handleExistingFirestoreUser(
                                            doc = emailDoc,
                                            cleanEmail = cleanEmail,
                                            effectiveUid = effectiveUid,
                                            displayName = displayName,
                                            photoUrl = photoUrl,
                                            password = password,
                                            targetRole = targetRole,
                                            onResult = onResult
                                        )
                                    } else {
                                        // 2.3 'email' alanına göre sorgula
                                        db.collection("users")
                                            .whereEqualTo("email", cleanEmail)
                                            .limit(1)
                                            .get()
                                            .addOnSuccessListener { querySnap ->
                                                if (!querySnap.isEmpty) {
                                                    Log.d("AttendanceAuth", "User exists in Firestore by email field query: $cleanEmail")
                                                    handleExistingFirestoreUser(
                                                        doc = querySnap.documents[0],
                                                        cleanEmail = cleanEmail,
                                                        effectiveUid = effectiveUid,
                                                        displayName = displayName,
                                                        photoUrl = photoUrl,
                                                        password = password,
                                                        targetRole = targetRole,
                                                        onResult = onResult
                                                    )
                                                } else {
                                                    // =========================================================
                                                    // ADIM 3: Yeni Kullanıcılar İçin Kayıt Ekranı (Onboarding)
                                                    // Eğer kullanıcı Firestore'da YOKSA (ilk kez girerse),
                                                    // onu KESİNLİKLE ana panellere alma.
                                                    // Karşısına tamamen boş, temiz bir Kurulum/Kayıt ekranı çıkar.
                                                    // =========================================================
                                                    Log.d("AttendanceAuth", "User NOT in Firestore. Triggering Onboarding gate for: $cleanEmail")
                                                    handleNewFirestoreUser(
                                                        cleanEmail = cleanEmail,
                                                        effectiveUid = effectiveUid,
                                                        displayName = displayName,
                                                        photoUrl = photoUrl,
                                                        onResult = onResult
                                                    )
                                                }
                                            }
                                            .addOnFailureListener { ex ->
                                                Log.w("AttendanceAuth", "Firestore email query failure: ${ex.message}")
                                                handleNewFirestoreUser(
                                                    cleanEmail = cleanEmail,
                                                    effectiveUid = effectiveUid,
                                                    displayName = displayName,
                                                    photoUrl = photoUrl,
                                                    onResult = onResult
                                                )
                                            }
                                    }
                                }
                                .addOnFailureListener { ex ->
                                    Log.w("AttendanceAuth", "Firestore email document get failure: ${ex.message}")
                                    handleNewFirestoreUser(
                                        cleanEmail = cleanEmail,
                                        effectiveUid = effectiveUid,
                                        displayName = displayName,
                                        photoUrl = photoUrl,
                                        onResult = onResult
                                    )
                                }
                        }
                    }
                    .addOnFailureListener { ex ->
                        Log.w("AttendanceAuth", "Firestore UID document get failure: ${ex.message}")
                        handleNewFirestoreUser(
                            cleanEmail = cleanEmail,
                            effectiveUid = effectiveUid,
                            displayName = displayName,
                            photoUrl = photoUrl,
                            onResult = onResult
                        )
                    }
            } catch (e: Exception) {
                Log.e("AttendanceAuth", "Firestore connection exception: ${e.message}", e)
                handleNewFirestoreUser(
                    cleanEmail = cleanEmail,
                    effectiveUid = effectiveUid,
                    displayName = displayName,
                    photoUrl = photoUrl,
                    onResult = onResult
                )
            }
        }
    }

    private fun handleNewFirestoreUser(
        cleanEmail: String,
        effectiveUid: String,
        displayName: String,
        photoUrl: String?,
        onResult: (isExistingUser: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            // Kesinlikle ana panellere alma! Yerel Room tablolarını temizle ve Onboarding ekranına yönlendir
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            _isCheckingUserInFirestore.value = false
            _pendingGoogleUser.value = PendingGoogleUser(
                email = cleanEmail,
                displayName = displayName,
                photoUrl = photoUrl,
                uid = effectiveUid
            )
            _needsOnboarding.value = true
            onResult(false)
        }
    }

    private fun handleExistingFirestoreUser(
        doc: DocumentSnapshot,
        cleanEmail: String,
        effectiveUid: String,
        displayName: String,
        photoUrl: String?,
        password: String,
        targetRole: UserRole,
        onResult: (isExistingUser: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isCheckingUserInFirestore.value = false
            val savedRoleStr = doc.getString("role") ?: targetRole.name
            val effectiveRole = try {
                UserRole.valueOf(savedRoleStr)
            } catch (_: Exception) {
                targetRole
            }
            val companyName = doc.getString("companyName")
                ?: doc.getString("workshopName")
                ?: if (displayName.isNotBlank()) "$displayName Tekstil" else "Hilal Tekstil Ltd."
            val companyId = (doc.getString("companyId") ?: cleanEmail).trim().lowercase()
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            if (!authUid.isNullOrBlank() && authUid == effectiveUid &&
                (doc.id != authUid || doc.getString("companyId").isNullOrBlank() || doc.getString("role").isNullOrBlank())
            ) {
                try {
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(authUid)
                        .set(
                            mapOf(
                                "uid" to authUid,
                                "email" to cleanEmail,
                                "role" to effectiveRole.name,
                                "companyId" to companyId,
                                "updatedAt" to System.currentTimeMillis()
                            ),
                            SetOptions.merge()
                        )
                } catch (e: Exception) {
                    Log.w("AttendanceAuth", "handleExistingFirestoreUser users/$authUid sync: ${e.message}")
                }
            }
            val firstLogin = doc.getLong("firstLoginTimestamp") ?: System.currentTimeMillis()
            val trialEnd = doc.getLong("trialEndTimestamp") ?: (firstLogin + (40L * 24L * 60L * 60L * 1000L))
            val isSubActive = doc.getBoolean("isSubscriptionActive") ?: false
            val subEnd = doc.getLong("subscriptionEndTimestamp")

            val account = UserAccountEntity(
                id = 1,
                email = cleanEmail,
                displayName = doc.getString("displayName") ?: displayName.ifBlank { cleanEmail.substringBefore("@") },
                photoUrl = photoUrl ?: doc.getString("photoUrl"),
                password = password,
                firstLoginTimestamp = firstLogin,
                trialDurationDays = 40,
                trialEndTimestamp = trialEnd,
                isSubscriptionActive = isSubActive,
                subscriptionEndTimestamp = subEnd,
                companyName = companyName,
                taxOffice = doc.getString("taxOffice") ?: "Merter Vergi Dairesi",
                taxNumber = doc.getString("taxNumber") ?: "4820193810"
            )

            withContext(Dispatchers.IO) {
                database.userAccountDao().insertOrUpdateUserAccount(account)

                val currentSettings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()
                database.settingsDao().insertSettings(
                    currentSettings.copy(
                        companyName = companyName,
                        shiftStartTime = doc.getString("shiftStartTime") ?: currentSettings.shiftStartTime,
                        shiftEndTime = doc.getString("shiftEndTime") ?: currentSettings.shiftEndTime,
                        workDaysOfWeek = doc.getString("workDaysOfWeek") ?: currentSettings.workDaysOfWeek,
                        foremanEmail = doc.getString("foremanEmail") ?: currentSettings.foremanEmail,
                        accountantEmail = doc.getString("accountantEmail") ?: currentSettings.accountantEmail
                    )
                )
            }

            saveActiveCompanyId(companyId)
            setUserRole(effectiveRole)
            _needsOnboarding.value = false
            _pendingGoogleUser.value = null

            // =========================================================================
            // ADIM 4: Eski Kullanıcılar İçin Veri Çekme
            // Eğer kullanıcı Firestore'da VARSA, onu kendi rolüne uygun ekrana yönlendir
            // ve SADECE kendi hesabına (şirket ID'sine) ait verileri Firestore'dan
            // indirip yerel veritabanına yaz.
            // =========================================================================
            when (effectiveRole) {
                UserRole.USTA -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.DAILY_ATTENDANCE
                    fetchForemanSpecificDataFromFirestore(cleanEmail)
                }
                UserRole.MUHASEBECI -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.ACCOUNTANT_PORTAL
                    fetchAccountantWorkshopsFromFirestore(cleanEmail)
                }
                UserRole.PATRON -> {
                    _currentTab.value = AppNavTab.DASHBOARD
                    fetchWorkshopSpecificDataFromFirestore(cleanEmail, companyId, effectiveUid)
                    startPatronNotificationListener()
                }
            }

            onResult(true)
        }
    }

    fun completeOnboarding(
        role: UserRole,
        companyName: String,
        phone: String,
        loadSampleData: Boolean = false,
        fullName: String = "",
        taxOffice: String = "Merter Vergi Dairesi",
        taxNumber: String = "4820193810",
        sgkNumber: String = "",
        fullAddress: String = "",
        foremanDepartment: String = "",
        foremanWorkshopOwnerEmail: String = "",
        accountantChamberId: String = "",
        workDaysOfWeek: String = "1,2,3,4,5,6",
        shiftStartTime: String = "08:30",
        shiftEndTime: String = "18:30",
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val pending = _pendingGoogleUser.value
            val email = pending?.email?.trim()?.lowercase() ?: "ornek@tekstil.com"
            val uid = pending?.uid?.trim()?.ifBlank { null }
                ?: FirebaseAuth.getInstance().currentUser?.uid
                ?: ("usr_" + email.replace("@", "_at_").replace(".", "_"))
            val effectiveDisplayName = fullName.trim().ifBlank { pending?.displayName?.trim() ?: "Atölye Yöneticisi" }
            val photoUrl = pending?.photoUrl
            val now = System.currentTimeMillis()
            val trialDays = 40
            val trialEnd = now + (trialDays.toLong() * 24L * 60L * 60L * 1000L)

            val resolvedCompanyName = when (role) {
                UserRole.PATRON -> companyName.ifBlank { "$effectiveDisplayName Atölyesi" }
                UserRole.USTA -> companyName.ifBlank { "Bağlı Atölye" }
                UserRole.MUHASEBECI -> companyName.ifBlank { "$effectiveDisplayName Mali Müşavirlik" }
            }

            val resolvedCompanyId = when (role) {
                UserRole.USTA -> if (foremanWorkshopOwnerEmail.isNotBlank()) foremanWorkshopOwnerEmail.trim().lowercase() else email
                else -> email
            }

            // 1. Save user profile to Firestore 'users/{uid}' ONLY when FirebaseAuth user is active
            val authUid = FirebaseAuth.getInstance().currentUser?.uid
            if (!authUid.isNullOrBlank()) {
                try {
                    val db = FirebaseFirestore.getInstance()
                    val userData = hashMapOf<String, Any?>(
                        "uid" to authUid,
                        "email" to email,
                        "displayName" to effectiveDisplayName,
                        "photoUrl" to photoUrl,
                        "role" to role.name,
                        "companyName" to resolvedCompanyName,
                        "companyId" to resolvedCompanyId,
                        "phone" to phone,
                        "taxOffice" to taxOffice,
                        "taxNumber" to taxNumber,
                        "sgkNumber" to sgkNumber,
                        "fullAddress" to fullAddress,
                        "foremanDepartment" to foremanDepartment,
                        "foremanWorkshopOwnerEmail" to foremanWorkshopOwnerEmail.trim().lowercase(),
                        "accountantChamberId" to accountantChamberId,
                        "firstLoginTimestamp" to now,
                        "kayitTarihi" to TrialManager.formatDateTime(now),
                        "trialDurationDays" to trialDays,
                        "trialEndTimestamp" to trialEnd,
                        "isSubscriptionActive" to false,
                        "workDaysOfWeek" to workDaysOfWeek,
                        "shiftStartTime" to shiftStartTime,
                        "shiftEndTime" to shiftEndTime,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                    db.collection("users").document(authUid).set(userData, SetOptions.merge())

                    if (role == UserRole.PATRON) {
                        val workshopData = hashMapOf<String, Any?>(
                            "workshopName" to resolvedCompanyName,
                            "companyName" to resolvedCompanyName,
                            "companyId" to resolvedCompanyId,
                            "ownerUid" to authUid,
                            "ownerName" to effectiveDisplayName,
                            "ownerEmail" to email,
                            "ownerPhone" to phone,
                            "taxOffice" to taxOffice,
                            "taxNumber" to taxNumber,
                            "sgkNumber" to sgkNumber,
                            "registeredStaffCount" to if (loadSampleData) 8 else 0,
                            "fullAddress" to fullAddress.ifBlank { "İstanbul" },
                            "cityDistrict" to fullAddress.ifBlank { "İstanbul" },
                            "createdAt" to now
                        )
                        db.collection("workshops").document(email).set(workshopData, SetOptions.merge())
                        db.collection("workshops").document(authUid).set(workshopData, SetOptions.merge())
                    }
                } catch (e: Exception) {
                    Log.e("Onboarding", "Failed to save user to Firestore: ${e.message}", e)
                }
            }

            // 2. Wipe database cleanly to ensure no stale data
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }

            // 3. Save User Account Entity in Room
            val userAccount = UserAccountEntity(
                id = 1,
                email = email,
                displayName = effectiveDisplayName,
                photoUrl = photoUrl,
                password = "GoogleAccountAuth",
                firstLoginTimestamp = now,
                trialDurationDays = trialDays,
                trialEndTimestamp = trialEnd,
                isSubscriptionActive = false,
                companyName = resolvedCompanyName,
                taxOffice = taxOffice,
                taxNumber = taxNumber,
                billingAddress = fullAddress
            )
            withContext(Dispatchers.IO) {
                database.userAccountDao().insertOrUpdateUserAccount(userAccount)

                // 4. Save Company Settings Entity in Room
                val companySettings = CompanySettingsEntity(
                    id = 1,
                    companyName = resolvedCompanyName,
                    workDaysOfWeek = workDaysOfWeek,
                    shiftStartTime = shiftStartTime,
                    shiftEndTime = shiftEndTime,
                    foremanEmail = if (role == UserRole.USTA) email else "",
                    accountantEmail = if (role == UserRole.MUHASEBECI) email else ""
                )
                database.settingsDao().insertSettings(companySettings)

                // 5. Populate sample demo data only if explicitly requested and role is PATRON
                if (loadSampleData && role == UserRole.PATRON) {
                    prepopulateDatabase(database)
                }
            }

            // 6. Set active role & navigate
            saveActiveCompanyId(resolvedCompanyId)
            setUserRole(role)
            _needsOnboarding.value = false
            _pendingGoogleUser.value = null

            when (role) {
                UserRole.PATRON -> {
                    _currentTab.value = AppNavTab.DASHBOARD
                    startPatronNotificationListener()
                }
                UserRole.USTA -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.DAILY_ATTENDANCE
                }
                UserRole.MUHASEBECI -> {
                    stopPatronNotificationListener()
                    _currentTab.value = AppNavTab.ACCOUNTANT_PORTAL
                    fetchAccountantWorkshopsFromFirestore(email)
                }
            }

            onComplete()
        }
    }

    fun fetchWorkshopSpecificDataFromFirestore(ownerEmail: String, companyId: String, ownerUid: String) {
        viewModelScope.launch {
            if (FirebaseAuth.getInstance().currentUser == null) return@launch
            try {
                val db = FirebaseFirestore.getInstance()
                val cleanEmail = ownerEmail.trim().lowercase()
                val normalizedCompanyId = companyId.trim().lowercase().ifBlank { cleanEmail }
                if (normalizedCompanyId.isBlank()) return@launch

                // Atölye ayarlarını Firestore'dan indir
                if (cleanEmail.isNotBlank()) {
                    db.collection("workshops").document(cleanEmail).get()
                        .addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                val wkName = doc.getString("companyName") ?: doc.getString("workshopName")
                                if (!wkName.isNullOrBlank()) {
                                    viewModelScope.launch {
                                        val curSettings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()
                                        database.settingsDao().insertSettings(curSettings.copy(companyName = wkName))
                                    }
                                }
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.w("AttendanceViewModel", "workshops fetch skipped: ${e.message}")
                        }
                }

                // SADECE bu companyId'ye ait personelleri indir (Zero-Trust kurallarıyla uyumlu)
                db.collection("employees")
                    .whereEqualTo("companyId", normalizedCompanyId)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        if (!snapshot.isEmpty) {
                            val empList = snapshot.documents.mapNotNull { doc ->
                                try {
                                    EmployeeEntity(
                                        id = doc.getLong("id") ?: 0L,
                                        fullName = doc.getString("fullName") ?: return@mapNotNull null,
                                        department = doc.getString("department") ?: "Dikim",
                                        roleTitle = doc.getString("roleTitle") ?: "Dikiş Operatörü",
                                        phone = doc.getString("phone") ?: "",
                                        baseSalary = doc.getDouble("baseSalary") ?: 25000.0,
                                        salaryType = try {
                                            SalaryType.valueOf(doc.getString("salaryType") ?: "MONTHLY")
                                        } catch (_: Exception) {
                                            SalaryType.MONTHLY
                                        },
                                        startDate = doc.getString("startDate") ?: TimeUtils.getTodayDateString(),
                                        isActive = doc.getBoolean("isActive") ?: true,
                                        nationalId = doc.getString("nationalId") ?: doc.getString("tcIdentityNumber") ?: "",
                                        sgkEntryDate = doc.getString("sgkEntryDate") ?: "",
                                        sgkJobCode = doc.getString("sgkJobCode") ?: "",
                                        iban = doc.getString("iban") ?: ""
                                    )
                                } catch (_: Exception) {
                                    null
                                }
                            }
                            if (empList.isNotEmpty()) {
                                viewModelScope.launch {
                                    database.employeeDao().insertEmployees(empList)
                                }
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w("AttendanceViewModel", "employees fetch skipped: ${e.message}")
                    }
                pullAttendanceFromCloud(db, normalizedCompanyId)
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "fetchWorkshopSpecificDataFromFirestore error: ${e.message}")
            }
        }
    }

    /**
     * Buluttaki yoklama kayıtlarını (yoklamalar koleksiyonu) bu cihaza indirir.
     * Girişte yerel veriler silindiği için; usta, muhasebeci ve yeniden giriş yapan patron
     * geçmiş yoklamaları buradan alır. Son ~400 günlük kayıtlar indirilir.
     */
    private fun pullAttendanceFromCloud(db: FirebaseFirestore, companyId: String) {
        val cleanId = companyId.trim().lowercase()
        if (cleanId.isBlank()) return
        val fromDate = java.time.LocalDate.now().minusDays(400).toString()
        db.collection("yoklamalar")
            .whereEqualTo("companyId", cleanId)
            .get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        val date = doc.getString("date") ?: return@runCatching null
                        if (date < fromDate) return@runCatching null
                        AttendanceEntity(
                            employeeId = doc.getLong("employeeId") ?: return@runCatching null,
                            date = date,
                            status = runCatching { AttendanceStatus.valueOf(doc.getString("status") ?: "PRESENT") }.getOrDefault(AttendanceStatus.PRESENT),
                            arrivalTime = doc.getString("arrivalTime"),
                            departureTime = doc.getString("departureTime"),
                            lateMinutes = (doc.getLong("lateMinutes") ?: 0L).toInt(),
                            earlyMinutes = (doc.getLong("earlyMinutes") ?: 0L).toInt(),
                            overtimeMinutes = (doc.getLong("overtimeMinutes") ?: 0L).toInt(),
                            note = doc.getString("note"),
                            isExplicitlyMarked = true
                        )
                    }.getOrNull()
                }
                if (list.isNotEmpty()) {
                    viewModelScope.launch {
                        runCatching { database.attendanceDao().insertOrUpdateAll(list) }
                            .onFailure { Log.w("AttendanceViewModel", "attendance restore failed: ${it.message}") }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.w("AttendanceViewModel", "attendance fetch skipped: ${e.message}")
            }
    }

    fun fetchForemanSpecificDataFromFirestore(foremanEmail: String) {
        viewModelScope.launch {
            if (FirebaseAuth.getInstance().currentUser == null) return@launch
            try {
                val db = FirebaseFirestore.getInstance()
                val cleanEmail = foremanEmail.trim().lowercase()
                if (cleanEmail.isBlank()) return@launch

                db.collection("workshops")
                    .whereEqualTo("foremanEmail", cleanEmail)
                    .limit(1)
                    .get()
                    .addOnSuccessListener { snap ->
                        if (!snap.isEmpty) {
                            val wkDoc = snap.documents[0]
                            val companyId = (wkDoc.getString("companyId") ?: wkDoc.getString("ownerEmail") ?: "").trim().lowercase()
                            val wkName = wkDoc.getString("workshopName") ?: wkDoc.getString("companyName") ?: "Atölye"
                            viewModelScope.launch {
                                val curSettings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()
                                database.settingsDao().insertSettings(
                                    curSettings.copy(
                                        companyName = wkName,
                                        foremanEmail = cleanEmail
                                    )
                                )
                                if (companyId.isNotBlank()) {
                                    saveActiveCompanyId(companyId)
                                    fetchUserDataFromFirestore(companyId)
                                }
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w("AttendanceViewModel", "fetchForemanSpecificDataFromFirestore error: ${e.message}")
                    }
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "fetchForemanSpecificDataFromFirestore error: ${e.message}")
            }
        }
    }

    fun fetchUserDataFromFirestore(userEmail: String) {
        viewModelScope.launch {
            if (FirebaseAuth.getInstance().currentUser == null) return@launch
            try {
                val db = FirebaseFirestore.getInstance()
                val cleanCompanyId = userEmail.trim().lowercase()
                if (cleanCompanyId.isBlank()) return@launch

                db.collection("workshops").document(cleanCompanyId).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val wkName = doc.getString("companyName") ?: doc.getString("workshopName")
                            if (!wkName.isNullOrBlank()) {
                                viewModelScope.launch {
                                    val curSettings = database.settingsDao().getSettingsDirect() ?: CompanySettingsEntity()
                                    database.settingsDao().insertSettings(curSettings.copy(companyName = wkName))
                                }
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w("AttendanceViewModel", "workshop fetch skipped: ${e.message}")
                    }

                db.collection("employees")
                    .whereEqualTo("companyId", cleanCompanyId)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        if (!snapshot.isEmpty) {
                            val empList = snapshot.documents.mapNotNull { doc ->
                                try {
                                    EmployeeEntity(
                                        id = doc.getLong("id") ?: 0L,
                                        fullName = doc.getString("fullName") ?: return@mapNotNull null,
                                        department = doc.getString("department") ?: "Dikim",
                                        roleTitle = doc.getString("roleTitle") ?: "Dikiş Operatörü",
                                        phone = doc.getString("phone") ?: "",
                                        baseSalary = doc.getDouble("baseSalary") ?: 25000.0,
                                        salaryType = try {
                                            SalaryType.valueOf(doc.getString("salaryType") ?: "MONTHLY")
                                        } catch (_: Exception) {
                                            SalaryType.MONTHLY
                                        },
                                        startDate = doc.getString("startDate") ?: TimeUtils.getTodayDateString(),
                                        isActive = doc.getBoolean("isActive") ?: true,
                                        nationalId = doc.getString("nationalId") ?: doc.getString("tcIdentityNumber") ?: "",
                                        sgkEntryDate = doc.getString("sgkEntryDate") ?: "",
                                        sgkJobCode = doc.getString("sgkJobCode") ?: "",
                                        iban = doc.getString("iban") ?: ""
                                    )
                                } catch (_: Exception) {
                                    null
                                }
                            }
                            if (empList.isNotEmpty()) {
                                viewModelScope.launch {
                                    database.employeeDao().insertEmployees(empList)
                                }
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w("AttendanceViewModel", "employees fetch skipped: ${e.message}")
                    }
                pullAttendanceFromCloud(db, cleanCompanyId)
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "fetchUserDataFromFirestore error: ${e.message}")
            }
        }
    }

    fun fetchAccountantWorkshopsFromFirestore(accountantEmail: String) {
        viewModelScope.launch {
            try {
                val cleanEmail = accountantEmail.trim().lowercase()
                val db = FirebaseFirestore.getInstance()
                db.collection("workshops")
                    .whereEqualTo("muhasebeciEmail", cleanEmail)
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        val list = querySnapshot.documents.mapNotNull { doc ->
                            val name = doc.getString("companyName") ?: doc.getString("workshopName") ?: return@mapNotNull null
                            val ownerName = doc.getString("ownerName")?.ifBlank { null }
                                ?: doc.getString("displayName")?.ifBlank { null }
                                ?: (doc.getString("ownerEmail") ?: doc.id).substringBefore("@")
                            val ownerEmail = doc.getString("ownerEmail") ?: doc.id
                            val ownerPhone = doc.getString("ownerPhone") ?: ""
                            WorkshopEntity(
                                // Listede her atölyenin anahtarı farklı olsun (aynı id ile çökmesin)
                                id = (doc.id.hashCode().toLong() and 0x7fffffffL) + 1L,
                                workshopName = name,
                                ownerName = ownerName,
                                ownerEmail = ownerEmail,
                                ownerPhone = ownerPhone,
                                // Bulutta yoksa uydurma sayı göstermeyelim
                                registeredStaffCount = doc.getLong("registeredStaffCount")?.toInt() ?: 0,
                                monthlyStaffSalaries = doc.getDouble("monthlyStaffSalaries") ?: 0.0,
                                departmentCount = doc.getLong("departmentCount")?.toInt() ?: 0,
                                licenseStatus = doc.getString("licenseStatus") ?: "ACTIVE_TRIAL",
                                licensePlanName = doc.getString("licensePlanName") ?: "",
                                lastActiveDate = doc.getString("lastActiveDate") ?: "",
                                monthlyProductionPieces = doc.getLong("monthlyProductionPieces")?.toInt() ?: 0,
                                monthlyTotalRevenue = doc.getDouble("monthlyTotalRevenue") ?: 0.0,
                                monthlyExpenses = doc.getDouble("monthlyExpenses") ?: 0.0,
                                monthlyFasonIncome = doc.getDouble("monthlyFasonIncome") ?: 0.0,
                                monthlyFasonExpense = doc.getDouble("monthlyFasonExpense") ?: 0.0,
                                activeFasonJobsCount = doc.getLong("activeFasonJobsCount")?.toInt() ?: 0,
                                fasonDetailsSummary = doc.getString("fasonDetailsSummary") ?: "",
                                fullAddress = doc.getString("fullAddress") ?: "",
                                cityDistrict = doc.getString("cityDistrict") ?: "",
                                accountantEmail = cleanEmail
                            )
                        }
                        if (list.isNotEmpty()) {
                            _firestoreAccountantWorkshops.value = list
                        }
                    }
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "Failed to fetch accountant workshops from Firestore: ${e.message}")
            }
        }
    }

    fun exportAccountingDataToExcel(context: Context, monthStr: String = "Eylül 2026") {
        viewModelScope.launch {
            val selectedWk = _selectedWorkshopForAccountant.value
            val wkName = selectedWk?.workshopName ?: companySettings.value.companyName
            val owner = selectedWk?.ownerName ?: "Atölye Sahibi"
            val emps = activeEmployees.value
            val payrolls = monthlySummaries.value.map { summary ->
                com.example.util.MonthlyPayrollRecord(
                    employeeId = summary.employee.id,
                    yearMonth = _selectedYearMonth.value,
                    daysPresent = summary.daysPresent,
                    daysAbsent = summary.daysAbsent,
                    daysLeavePaid = summary.daysLeavePaid,
                    daysLeaveUnpaid = summary.daysLeaveUnpaid,
                    daysSickReport = summary.daysSickReport,
                    totalLateMinutes = summary.totalLateMinutes,
                    totalEarlyMinutes = summary.totalEarlyMinutes,
                    totalOvertimeMinutes = summary.totalOvertimeMinutes,
                    baseSalary = summary.employee.baseSalary,
                    earnedRegularPay = summary.salaryCalculation.baseSalary,
                    overtimePay = summary.salaryCalculation.overtimeEarnings,
                    holidayWorkedDays = summary.holidayWorkedDays,
                    holidayExtraPay = summary.salaryCalculation.holidayExtraPay,
                    bonusAmount = summary.salaryCalculation.bonusAdditions,
                    advanceAmount = summary.salaryCalculation.advancesDeduction,
                    deductionAmount = summary.salaryCalculation.totalDeductions,
                    netSalary = summary.salaryCalculation.netPayableSalary
                )
            }
            val exportData = AccountingExportHelper.AccountingSummaryData(
                workshopName = wkName,
                ownerName = owner,
                monthStr = monthStr,
                employees = emps,
                payrolls = payrolls,
                companySettings = companySettings.value
            )
            val file = AccountingExportHelper.exportToExcelCsv(context, exportData)
            if (file != null) {
                AccountingExportHelper.shareExcelFile(context, file, "Tekstil Muhasebe İcmali ($wkName - $monthStr)")
                Toast.makeText(context, "Excel (CSV) dosyası hazırlandı ve paylaşıma açıldı!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Excel dosyası oluşturulurken hata oluştu", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun registerNewWorkshop(
        companyName: String,
        ownerName: String,
        email: String,
        password: String = "",
        phone: String,
        departments: List<String>,
        workDaysOfWeek: String,
        shiftStartTime: String,
        shiftEndTime: String,
        lunchBreakMinutes: Int,
        gracePeriodMinutes: Int,
        overtimeMultiplier: Double,
        taxOffice: String,
        taxNumber: String,
        billingAddress: String,
        foremanName: String,
        foremanEmail: String,
        foremanPhone: String,
        loadSampleData: Boolean,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            setPasswordForEmail(email, password)
            val user = repository.registerNewWorkshop(
                companyName = companyName,
                ownerName = ownerName,
                email = email,
                password = password,
                phone = phone,
                departments = departments,
                workDaysOfWeek = workDaysOfWeek,
                shiftStartTime = shiftStartTime,
                shiftEndTime = shiftEndTime,
                lunchBreakMinutes = lunchBreakMinutes,
                gracePeriodMinutes = gracePeriodMinutes,
                overtimeMultiplier = overtimeMultiplier,
                taxOffice = taxOffice,
                taxNumber = taxNumber,
                billingAddress = billingAddress,
                foremanName = foremanName,
                foremanEmail = foremanEmail,
                foremanPhone = foremanPhone,
                loadSampleData = loadSampleData
            )
            _currentTab.value = AppNavTab.DASHBOARD
            _showOnboardingTutorial.value = true
            syncUserProfileToFirestore(user)
            onComplete()
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {
            }
            try {
                val credentialManager = CredentialManager.create(getApplication())
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
            }
            try {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                GoogleSignIn.getClient(getApplication(), gso).signOut()
            } catch (_: Exception) {
            }

            // Step 1: Yerel Veri Temizliği (Local Wipe) - tum Room tablolarini temizle
            withContext(Dispatchers.IO) {
                database.clearAllTables()
            }
            stopPatronNotificationListener()
            _needsOnboarding.value = false
            _pendingGoogleUser.value = null
            _authenticatedGoogleUser.value = null
            _showPortalSelection.value = false
            _userRole.value = UserRole.PATRON
            _statusFilter.value = "Tümü"
            _selectedDepartmentFilter.value = null
            _searchQuery.value = ""
            sharedPrefs.edit().clear().apply()
            _currentTab.value = AppNavTab.DAILY_ATTENDANCE
        }
    }

    // Google Play Payment BottomSheet UI State
    private val _showGooglePlayPaymentSheet = MutableStateFlow(false)
    val showGooglePlayPaymentSheet: StateFlow<Boolean> = _showGooglePlayPaymentSheet.asStateFlow()

    private val _selectedBillingPackageMonths = MutableStateFlow(1)
    val selectedBillingPackageMonths: StateFlow<Int> = _selectedBillingPackageMonths.asStateFlow()

    private val _isBillingProcessing = MutableStateFlow(false)
    val isBillingProcessing: StateFlow<Boolean> = _isBillingProcessing.asStateFlow()

    fun openGooglePlayPaymentSheet(months: Int = 1) {
        _selectedBillingPackageMonths.value = months
        _showGooglePlayPaymentSheet.value = true
    }

    fun closeGooglePlayPaymentSheet() {
        _showGooglePlayPaymentSheet.value = false
        _isBillingProcessing.value = false
    }

    fun selectBillingPackageMonths(months: Int) {
        _selectedBillingPackageMonths.value = months
    }

    fun launchGooglePlayPurchaseFlow(activity: Activity? = null) {
        executeGooglePlayPurchase(activity = activity, months = 1)
    }

    fun executeGooglePlayPurchase(activity: Activity? = null, months: Int = _selectedBillingPackageMonths.value) {
        _isBillingProcessing.value = true
        _selectedBillingPackageMonths.value = months
        val productId = when (months) {
            1 -> BillingManager.PRODUCT_MONTHLY
            3 -> BillingManager.PRODUCT_QUARTERLY
            12 -> BillingManager.PRODUCT_ANNUAL
            else -> BillingManager.PRODUCT_MONTHLY
        }

        try {
            if (activity != null) {
                val launched = billingManager.launchBillingFlow(
                    activity = activity,
                    productId = productId
                )
                if (launched) {
                    _showGooglePlayPaymentSheet.value = false
                }
            } else {
                val err = "Activity referansı bulunamadı. Lütfen işlemi ana ekrandan tekrarlayın."
                billingManager.showFeedback(err)
            }
        } catch (e: Throwable) {
            val err = "Satın alma başlatma hatası: ${e.message}"
            android.util.Log.e("AttendanceViewModel", err, e)
            billingManager.showFeedback(err)
        } finally {
            _isBillingProcessing.value = false
        }
    }

    fun executeGooglePlayTestPurchaseFlow(activity: Activity?) {
        _isBillingProcessing.value = true
        try {
            if (activity != null) {
                billingManager.launchBillingFlow(
                    activity = activity,
                    productId = BillingManager.PRODUCT_TEST
                )
            } else {
                billingManager.showFeedback("Activity referansı bulunamadı.")
            }
        } catch (e: Throwable) {
            billingManager.showFeedback("Test satın alma hatası: ${e.message}")
        } finally {
            _isBillingProcessing.value = false
        }
    }

    fun activateMonthlySubscription(
        months: Int = 1,
        amount: Double = 2000.0,
        paymentMethod: String = "Google Play Billing",
        companyName: String? = null,
        taxOffice: String? = null,
        taxNumber: String? = null,
        billingAddress: String? = null,
        onComplete: (UserAccountEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = repository.activateMonthlySubscription(
                months = months,
                amount = amount,
                paymentMethod = paymentMethod,
                companyName = companyName,
                taxOffice = taxOffice,
                taxNumber = taxNumber,
                billingAddress = billingAddress
            )
            syncUserProfileToFirestore(updated)
            updateAbonelikDurumuInFirestore(
                durum = "Premium",
                days = 40,
                productId = if (paymentMethod.contains("TEST", ignoreCase = true) || paymentMethod.contains("android.test", ignoreCase = true)) BillingManager.PRODUCT_TEST else BillingManager.PRODUCT_MONTHLY,
                orderId = paymentMethod
            )
            onComplete(updated)
        }
    }

    private fun handleGooglePlayPurchaseSuccess(purchase: Purchase, productId: String) {
        val current = userAccount.value
        val orderId = purchase.orderId ?: "GPA.TEST-${System.currentTimeMillis().toString().takeLast(8)}"
        val now = System.currentTimeMillis()
        val fortyDaysMillis = 40L * 24L * 60L * 60L * 1000L
        val subEnd = now + fortyDaysMillis

        _isPremiumUser.value = true
        _abonelikDurumu.value = "Premium"
        _showGooglePlayPaymentSheet.value = false
        _isBillingProcessing.value = false

        viewModelScope.launch {
            val updated = current?.copy(
                isSubscriptionActive = true,
                subscriptionStartTimestamp = now,
                subscriptionEndTimestamp = subEnd,
                lastPaymentMethod = "Google Play ($productId)",
                lastPaymentTransactionId = orderId,
                lastPaymentTimestamp = now
            )
            if (updated != null) {
                repository.updateUserAccount(updated)
            }

            // Save purchaseToken under purchases/{uid} for server-side verification & audit
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (!uid.isNullOrBlank() && purchase.purchaseToken.isNotBlank()) {
                try {
                    val purchaseRecord = mapOf(
                        "uid" to uid,
                        "email" to (current?.email?.trim()?.lowercase() ?: ""),
                        "productId" to productId,
                        "orderId" to orderId,
                        "purchaseToken" to purchase.purchaseToken,
                        "purchaseTime" to purchase.purchaseTime,
                        "isAcknowledged" to purchase.isAcknowledged,
                        "isAutoRenewing" to purchase.isAutoRenewing,
                        "purchaseState" to purchase.purchaseState,
                        "status" to "ACTIVE",
                        "verifiedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to now
                    )
                    FirebaseFirestore.getInstance()
                        .collection("purchases")
                        .document(uid)
                        .set(purchaseRecord, SetOptions.merge())
                } catch (e: Exception) {
                    Log.e("AttendanceVM", "purchases/$uid kaydı yazılamadı: ${e.message}")
                }
            }

            updateAbonelikDurumuInFirestore(
                durum = "Premium",
                days = 40,
                productId = productId,
                orderId = orderId,
                onSuccess = {
                    Toast.makeText(getApplication(), "Tebrikler! Google Play ödemesi onaylandı. Premium üyeliğiniz aktif edildi (+40 Gün).", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    /**
     * Re-verifies active Play subscriptions returned by queryPurchasesAsync on every launch.
     * Downgrades locally & in Firestore if a previously active Play subscription has expired or been refunded.
     */
    private fun handleActiveSubscriptionsReverified(activePurchases: List<Purchase>) {
        if (activePurchases.isNotEmpty()) {
            return
        }
        viewModelScope.launch {
            val account = userAccount.value ?: repository.getUserAccountDirect() ?: return@launch
            val wasGooglePlaySubscriber = account.lastPaymentMethod?.startsWith("Google Play") == true
            val isCurrentlyMarkedActive = account.isSubscriptionActive || _isPremiumUser.value

            if (wasGooglePlaySubscriber && isCurrentlyMarkedActive && !isSuperAdminUser()) {
                Log.w("AttendanceVM", "Aktif Google Play aboneliği bulunamadı; abonelik süresi dolmuş veya iade edilmiş olabilir. Premium düşürülüyor.")
                _isPremiumUser.value = false
                _abonelikDurumu.value = if (account.isTrialActive()) "DENEME" else "EXPIRED"

                val downgraded = account.copy(
                    isSubscriptionActive = false,
                    subscriptionEndTimestamp = System.currentTimeMillis()
                )
                repository.updateUserAccount(downgraded)

                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (!uid.isNullOrBlank()) {
                    try {
                        val db = FirebaseFirestore.getInstance()
                        db.collection("users").document(uid).set(
                            mapOf(
                                "isSubscriptionActive" to false,
                                "abonelik_durumu" to _abonelikDurumu.value,
                                "updatedAt" to System.currentTimeMillis()
                            ),
                            SetOptions.merge()
                        )
                        db.collection("purchases").document(uid).set(
                            mapOf(
                                "status" to "EXPIRED_OR_REFUNDED",
                                "reverifiedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )
                    } catch (e: Exception) {
                        Log.w("AttendanceVM", "Abonelik düşürme Firestore güncellemesi başarısız: ${e.message}")
                    }
                }
            }
        }
    }

    /**
     * Updates 'abonelik_durumu' to 'Premium' and 'bitis_tarihi' to +40 days in Firestore users and workshops collection
     */
    fun updateAbonelikDurumuInFirestore(
        durum: String = "Premium",
        days: Int = 40,
        productId: String = BillingManager.PRODUCT_TEST,
        orderId: String? = null,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val account = userAccount.value ?: repository.getUserAccountDirect()
                val cleanEmail = account?.email?.trim()?.lowercase() ?: ""
                val effectiveUid = FirebaseAuth.getInstance().currentUser?.uid ?: cleanEmail
                val now = System.currentTimeMillis()
                val subEnd = now + (days.toLong() * 24L * 60L * 60L * 1000L)
                val bitisTarihiStr = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale("tr", "TR")).format(java.util.Date(subEnd))
                val resolvedOrderId = orderId ?: "GPA.TEST-${System.currentTimeMillis().toString().takeLast(8)}"

                val authUid = FirebaseAuth.getInstance().currentUser?.uid
                val companyId = resolveActiveCompanyId().ifBlank { cleanEmail }
                val updateData = hashMapOf<String, Any?>(
                    "abonelik_durumu" to durum,
                    "bitis_tarihi" to bitisTarihiStr,
                    "bitis_tarihi_timestamp" to subEnd,
                    "isSubscriptionActive" to (durum == "Premium" || durum == "AKTİF"),
                    "subscriptionStartTimestamp" to now,
                    "subscriptionEndTimestamp" to subEnd,
                    "subscriptionType" to "Google Play Billing",
                    "odeme_durumu" to "PURCHASED",
                    "son_odeme_tarihi" to TrialManager.formatDateTime(now),
                    "son_odeme_timestamp" to now,
                    "odeme_yontemi" to "Google Play Billing ($productId)",
                    "siparis_id" to resolvedOrderId,
                    "paket_kodu" to productId,
                    "companyId" to companyId,
                    "updatedAt" to now
                )

                if (!authUid.isNullOrBlank()) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("users").document(authUid).set(updateData, SetOptions.merge())
                    if (userRole.value == UserRole.PATRON && companyId.isNotBlank()) {
                        val workshopUpdate = HashMap(updateData).apply { put("ownerUid", authUid) }
                        db.collection("workshops").document(companyId).set(workshopUpdate, SetOptions.merge())
                    }
                }

                _isPremiumUser.value = (durum == "Premium" || durum == "AKTİF")
                _abonelikDurumu.value = durum

                // Also update local UserAccountEntity
                val current = account ?: repository.getUserAccountDirect()
                if (current != null) {
                    val updated = current.copy(
                        isSubscriptionActive = true,
                        subscriptionStartTimestamp = now,
                        subscriptionEndTimestamp = subEnd,
                        lastPaymentMethod = "Google Play ($productId)",
                        lastPaymentTransactionId = resolvedOrderId,
                        lastPaymentTimestamp = now
                    )
                    repository.updateUserAccount(updated)
                }

                Log.d("AttendanceViewModel", "Firestore 'abonelik_durumu' başarıyla güncellendi: $durum, bitis_tarihi: $bitisTarihiStr ($resolvedOrderId)")
                onSuccess()
            } catch (e: Exception) {
                Log.e("AttendanceViewModel", "Firestore 'abonelik_durumu' güncelleme hatası: ${e.message}", e)
                onFailure(e)
            }
        }
    }

    fun syncUserProfileToFirestore(account: UserAccountEntity) {
        viewModelScope.launch {
            val authUid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            try {
                val db = FirebaseFirestore.getInstance()
                val cleanEmail = account.email.trim().lowercase()
                val companyId = resolveActiveCompanyId().ifBlank { cleanEmail }
                val kayitTarihiStr = TrialManager.formatDateTime(account.firstLoginTimestamp)
                val settings = companySettings.value
                val userData = hashMapOf<String, Any?>(
                    "uid" to authUid,
                    "email" to cleanEmail,
                    "companyId" to companyId,
                    "displayName" to account.displayName,
                    "companyName" to account.companyName,
                    "firstLoginTimestamp" to account.firstLoginTimestamp,
                    "kayitTarihi" to kayitTarihiStr,
                    "kayitTarihiTimestamp" to account.firstLoginTimestamp,
                    "trialDurationDays" to account.trialDurationDays,
                    "trialEndTimestamp" to account.trialEndTimestamp,
                    "abonelik_durumu" to if (account.isSubscriptionActive) "AKTİF" else "DENEME",
                    "isSubscriptionActive" to account.isSubscriptionActive,
                    "subscriptionStartTimestamp" to account.subscriptionStartTimestamp,
                    "subscriptionEndTimestamp" to account.subscriptionEndTimestamp,
                    "foremanEmail" to settings.foremanEmail.trim().lowercase(),
                    "foremanName" to settings.foremanName,
                    "foremanPhone" to settings.foremanPhone,
                    "muhasebeciEmail" to settings.accountantEmail.trim().lowercase(),
                    "accountantEmail" to settings.accountantEmail.trim().lowercase(),
                    "accountantName" to settings.accountantName,
                    "accountantPhone" to settings.accountantPhone,
                    "lastSyncTimestamp" to System.currentTimeMillis()
                )
                db.collection("users").document(authUid).set(userData, SetOptions.merge())
                if (userRole.value == UserRole.PATRON && companyId.isNotBlank()) {
                    val workshopData = HashMap(userData).apply { put("ownerUid", authUid) }
                    db.collection("workshops").document(companyId).set(workshopData, SetOptions.merge())
                }
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "Failed to sync user profile to Firestore: ${e.message}")
            }
        }
    }

    fun checkAndSyncUserProfileFromFirestore() {
        viewModelScope.launch {
            try {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid.isNullOrBlank()) {
                    return@launch
                }
                val current = repository.getUserAccountDirect() ?: return@launch
                val db = FirebaseFirestore.getInstance()

                userProfileListener?.remove()
                userProfileListener = db.collection("users").document(uid)
                    .addSnapshotListener { doc, err ->
                        if (err != null) {
                            Log.w("AttendanceViewModel", "Firestore user listener error: ${err.message}")
                            return@addSnapshotListener
                        }
                        if (doc != null && doc.exists()) {
                            val cloudFirstLogin = doc.getLong("firstLoginTimestamp")
                                ?: doc.getLong("kayitTarihiTimestamp")
                                ?: current.firstLoginTimestamp
                            val cloudTrialEnd = doc.getLong("trialEndTimestamp")
                                ?: (cloudFirstLogin + (current.trialDurationDays.toLong() * 24L * 60L * 60L * 1000L))
                            val cloudAbonelikDurumu = doc.getString("abonelik_durumu")
                            val cloudBitisTimestamp = doc.getLong("bitis_tarihi_timestamp") ?: doc.getLong("subscriptionEndTimestamp")
                            val isSub = (cloudAbonelikDurumu == "Premium") || (cloudAbonelikDurumu == "AKTİF") || (doc.getBoolean("isSubscriptionActive") == true)
                            val subEnd = cloudBitisTimestamp ?: current.subscriptionEndTimestamp

                            _isPremiumUser.value = isSub
                            _abonelikDurumu.value = cloudAbonelikDurumu ?: if (isSub) "Premium" else "DENEME"

                            val updated = current.copy(
                                firstLoginTimestamp = cloudFirstLogin,
                                trialEndTimestamp = cloudTrialEnd,
                                isSubscriptionActive = isSub,
                                subscriptionEndTimestamp = subEnd
                            )
                            viewModelScope.launch {
                                repository.updateUserAccount(updated)
                            }
                        }
                    }
            } catch (e: Exception) {
                Log.w("AttendanceViewModel", "Failed to sync profile from Firestore: ${e.message}")
            }
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            val updated = repository.cancelSubscription()
            if (updated != null) {
                syncUserProfileToFirestore(updated)
            }
        }
    }

    fun resetTrialTo40Days() {
        viewModelScope.launch {
            val updated = repository.resetTrialPeriod(40)
            if (updated != null) {
                syncUserProfileToFirestore(updated)
            }
        }
    }

    fun expireTrialImmediately() {
        viewModelScope.launch {
            val updated = repository.expireTrialImmediately()
            if (updated != null) {
                syncUserProfileToFirestore(updated)
            }
        }
    }

    // ==========================================
    // SUPER ADMIN & PROMO CODE OPERATIONS
    // ==========================================

    fun isVerifiedSuperAdmin(email: String): Boolean {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return false
        val authEmail = currentUser.email?.trim() ?: return false
        val isGoogleProvider = currentUser.providerData.any { it.providerId == "google.com" }
        val isVerified = currentUser.isEmailVerified || isGoogleProvider
        return email.trim().equals(SUPER_ADMIN_EMAIL, ignoreCase = true) &&
            authEmail.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) &&
            isVerified
    }

    fun isSuperAdminUser(): Boolean {
        val email = userAccount.value?.email ?: ""
        return isVerifiedSuperAdmin(email)
    }

    fun applyPromoCode(code: String, onResult: (com.example.data.model.PromoValidationResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.validatePromoCode(code)
            if (result.isValid && result.promoCode != null) {
                _appliedPromoCode.value = result.promoCode
            }
            onResult(result)
        }
    }

    fun clearAppliedPromoCode() {
        _appliedPromoCode.value = null
    }

    fun createPromoCode(
        code: String,
        discountType: com.example.data.model.DiscountType,
        discountValue: Double,
        usageType: com.example.data.model.PromoUsageType,
        expiryDate: String,
        expiryTimestamp: Long,
        note: String? = null,
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val promo = com.example.data.model.PromoCodeEntity(
                code = code.trim().uppercase(),
                discountType = discountType,
                discountValue = discountValue,
                usageType = usageType,
                expiryDate = expiryDate,
                expiryTimestamp = expiryTimestamp,
                maxUses = if (usageType == com.example.data.model.PromoUsageType.SINGLE_USE) 1 else null,
                isActive = true,
                note = note
            )
            val id = repository.savePromoCode(promo)
            onComplete(id)
        }
    }

    fun togglePromoCodeStatus(promo: com.example.data.model.PromoCodeEntity) {
        viewModelScope.launch {
            repository.updatePromoCode(promo.copy(isActive = !promo.isActive))
        }
    }

    fun deletePromoCode(promo: com.example.data.model.PromoCodeEntity) {
        viewModelScope.launch {
            repository.deletePromoCode(promo)
        }
    }

    fun deletePromoCodeById(id: Long) {
        viewModelScope.launch {
            repository.deletePromoCodeById(id)
        }
    }

    fun extendWorkshopLicense(workshopId: Long, additionalDays: Int) {
        viewModelScope.launch {
            repository.extendWorkshopLicense(workshopId, additionalDays)
        }
    }

    fun cancelWorkshopLicense(workshopId: Long) {
        viewModelScope.launch {
            repository.cancelWorkshopLicense(workshopId)
        }
    }

    fun saveWorkshop(workshop: com.example.data.model.WorkshopEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            if (workshop.id == 0L) {
                repository.saveWorkshop(workshop)
            } else {
                repository.updateWorkshop(workshop)
            }
            onComplete()
        }
    }

    // --- Referral / Davet Kodu İşlemleri ---
    fun addReferralInvite(
        friendName: String,
        workshopName: String,
        phoneOrEmail: String,
        onResult: (ReferralActionResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.addReferralInvite(friendName, workshopName, phoneOrEmail)
            onResult(res)
        }
    }

    fun claimThreeMonthsReferralReward(onResult: (ReferralActionResult) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.claimThreeMonthsReferralReward()
            onResult(res)
        }
    }

    fun enterReferralCode(code: String, onResult: (ReferralActionResult) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.enterReferralCode(code)
            onResult(res)
        }
    }

    fun deleteReferralFriend(id: Long) {
        viewModelScope.launch {
            repository.deleteReferralFriend(id)
        }
    }

    fun addQuickTestInvite(onResult: (ReferralActionResult) -> Unit = {}) {
        viewModelScope.launch {
            val sampleNames = listOf("Mehmet Aksoy", "Hüseyin Kaya", "Kemal Yılmaz", "Engin Şahin", "Okan Demir", "Serdar Aydın", "Murat Koç", "Recep Usta", "Bülent Arslan", "Cengiz Kurt")
            val sampleWorkshops = listOf("Aksoy Triko Atölyesi", "Kaya Konfeksiyon & Dikim", "Yılmaz Baskı & Nakış", "Şahin Penye Sanayi", "Demir Kumaş & Kesim", "Aydın Fason Atölyesi", "Koçlar Tekstil Fabrikası", "Usta İlik Düğme", "Arslan Dikiş Atölyesi", "Kurt Tekstil Dokuma")
            val sampleIndex = (0 until sampleNames.size).random()
            val phone = "053" + (1..9).random() + " " + (100..999).random() + " " + (10..99).random() + (10..99).random()
            
            val res = repository.addReferralInvite(
                friendName = sampleNames[sampleIndex],
                workshopName = sampleWorkshops[sampleIndex],
                phoneOrEmail = phone
            )
            onResult(res)
        }
    }

    fun copyReferralCodeToClipboard(context: Context, code: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Davet Kodu", code)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Davet Kodu '$code' panoya kopyalandı! 📋", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Kod kopyalandı: $code", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareReferralCode(context: Context, code: String) {
        try {
            val shareText = """
                🏭 Merhaba! Tekstil Atölye & Personel Takip uygulamasını kullanıyorum.
                
                🎁 Davet Kodum: $code
                
                Bu kod ile uygulamayı indirip kaydolduğunda 40 Gün Ücretsiz Tam Sürüm Lisansı kazanırsın!
                Personel yoklama, aylık puantaj, maaş hesaplama ve fason üretim takibini kolayca yapabilirsin.
            """.trimIndent()

            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Davet Kodunu Paylaş")
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Paylaşım açılamadı: $code", Toast.LENGTH_SHORT).show()
        }
    }

    // --- KVKK, Uygulama Kilidi ve Tam Yedekleme İşlemleri ---
    fun setAppLockEnabled(enabled: Boolean) {
        BiometricLockHelper.setAppLockEnabled(getApplication(), enabled)
        _appLockEnabled.value = enabled
    }

    fun acceptKvkkConsent() {
        BiometricLockHelper.acceptKvkk(getApplication())
        _kvkkAccepted.value = true
    }

    fun exportFullBackup(context: Context, onResult: (Result<File>) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                BackupManager.exportToJsonFile(context, database)
            }
            onResult(result)
        }
    }

    fun inspectBackupFile(context: Context, uri: Uri, onResult: (Result<BackupPreview>) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                BackupManager.parseBackupFromUri(context, uri).preview
            }
            onResult(result)
        }
    }

    fun confirmRestoreBackup(context: Context, uri: Uri, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                // Mevcut veritabanını üzerine yazmadan önce otomatik yerel yedek al
                BackupManager.saveAutoPreRestoreBackup(context, database)
                val payload = BackupManager.parseBackupFromUri(context, uri)
                repository.restoreFullDatabase(payload)
                AttendanceWidgetUpdater.updateAll(context)
            }
            onResult(result)
        }
    }

    override fun onCleared() {
        super.onCleared()
        userProfileListener?.remove()
        patronNotificationListener?.remove()
        billingManager.endConnection()
    }
}
