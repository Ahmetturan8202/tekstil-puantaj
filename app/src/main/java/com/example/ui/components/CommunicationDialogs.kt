package com.example.ui.components

import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.AppUpdater
import com.example.util.CommunicationRepository
import com.example.util.SupportMessage
import com.example.util.SupportThread
import com.example.util.TeamMessage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val trLocale = Locale("tr", "TR")
private const val CHAT_PREFS = "communication_prefs"

private fun teamSeenKey(companyId: String) = "team_seen_$companyId"

// =====================================================================================
// Kisayollar: Ekip mesajlari + Destek (Panel, Usta ve Muhasebeci ekranlarinda)
// =====================================================================================

@Composable
fun CommunicationShortcuts(viewModel: AttendanceViewModel, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    var showTeam by remember { mutableStateOf(false) }
    var showSupport by remember { mutableStateOf(false) }
    val teamUnread = rememberTeamUnread(viewModel)
    val supportUnread = rememberSupportUnread()

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ShortcutTile(
            title = "Mesajlar",
            subtitle = if (teamUnread > 0) "$teamUnread yeni mesaj" else "Ekip sohbeti",
            icon = Icons.Default.Forum,
            bg = c.primaryContainer,
            fg = c.primary,
            badge = teamUnread,
            modifier = Modifier.weight(1f)
        ) { showTeam = true }
        ShortcutTile(
            title = "Destek",
            subtitle = if (supportUnread) "Yeni cevap var" else "Sorun bildir",
            icon = Icons.Default.SupportAgent,
            bg = c.tertiaryContainer,
            fg = c.onTertiaryContainer,
            badge = if (supportUnread) 1 else 0,
            modifier = Modifier.weight(1f)
        ) { showSupport = true }
    }

    if (showTeam) TeamChatDialog(viewModel) { showTeam = false }
    if (showSupport) SupportChatDialog(viewModel) { showSupport = false }
}

@Composable
private fun ShortcutTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    badge: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalAppColors.current
    AppCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                Surface(shape = CircleShape, color = bg, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = title, tint = fg, modifier = Modifier.size(21.dp))
                    }
                }
                if (badge > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                if (badge > 9) "9+" else "$badge",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun rememberTeamUnread(viewModel: AttendanceViewModel): Int {
    val context = LocalContext.current
    val companyId = remember { viewModel.activeCompanyId() }
    var count by remember { mutableIntStateOf(0) }
    DisposableEffect(companyId) {
        if (companyId.isBlank() || CommunicationRepository.currentUid.isBlank()) return@DisposableEffect onDispose { }
        val prefs = context.getSharedPreferences(CHAT_PREFS, Context.MODE_PRIVATE)
        val reg = runCatching {
            CommunicationRepository.listenTeam(companyId, onChange = { list ->
                val seen = prefs.getLong(teamSeenKey(companyId), 0L)
                count = list.count { it.createdAt > seen && it.senderUid != CommunicationRepository.currentUid }
            }, onError = { })
        }.getOrNull()
        onDispose { reg?.remove() }
    }
    return count
}

@Composable
private fun rememberSupportUnread(): Boolean {
    var unread by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val reg = runCatching { CommunicationRepository.listenMyThread { unread = it?.userUnread == true } }.getOrNull()
        onDispose { reg?.remove() }
    }
    return unread
}

// =====================================================================================
// Ekip sohbeti
// =====================================================================================

@Composable
fun TeamChatDialog(viewModel: AttendanceViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    val companyId = remember { viewModel.activeCompanyId() }
    val role by viewModel.userRole.collectAsStateWithLifecycle()
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    var messages by remember { mutableStateOf<List<TeamMessage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    val myUid = CommunicationRepository.currentUid

    DisposableEffect(companyId) {
        if (companyId.isBlank()) { loading = false; return@DisposableEffect onDispose { } }
        val prefs = context.getSharedPreferences(CHAT_PREFS, Context.MODE_PRIVATE)
        val reg = CommunicationRepository.listenTeam(companyId, onChange = {
            messages = it
            loading = false
            error = null
            prefs.edit().putLong(teamSeenKey(companyId), System.currentTimeMillis()).apply()
        }, onError = {
            loading = false
            error = "Mesajlar yüklenemedi. İnternet bağlantınızı kontrol edin."
        })
        onDispose {
            prefs.edit().putLong(teamSeenKey(companyId), System.currentTimeMillis()).apply()
            reg.remove()
        }
    }

    ChatScreenDialog(
        title = "Ekip mesajları",
        subtitle = "Patron, usta ve muhasebeci arasında",
        icon = Icons.Default.Forum,
        onDismiss = onDismiss,
        inputEnabled = companyId.isNotBlank() && !sending,
        sending = sending,
        placeholder = "Mesaj yazın…",
        onSend = { text, clear ->
            sending = true
            CommunicationRepository.sendTeam(
                companyId = companyId,
                senderName = account?.displayName.orEmpty(),
                senderRole = role.roleKey,
                text = text
            ) { ok ->
                sending = false
                if (ok) clear() else Toast.makeText(context, "Mesaj gönderilemedi", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        when {
            companyId.isBlank() -> CenterInfo(Icons.Default.Forum, "Atölye seçilmedi", "Mesajlaşmak için önce bir atölyeye bağlanın.")
            loading -> CenterLoading()
            error != null -> CenterInfo(Icons.Default.Forum, "Bağlantı sorunu", error!!)
            messages.isEmpty() -> CenterInfo(
                Icons.Default.Forum,
                "Henüz mesaj yok",
                "İlk mesajı siz yazın. Atölyenizdeki patron, usta ve muhasebeci burada görür."
            )
            else -> MessageList(
                items = messages.map {
                    BubbleData(
                        id = it.id,
                        text = it.text,
                        mine = it.senderUid == myUid,
                        header = "${it.senderName} · ${CommunicationRepository.roleTitle(it.senderRole)}",
                        createdAt = it.createdAt,
                        footer = null,
                        footerColor = c.textSecondary
                    )
                }
            )
        }
    }
}

// =====================================================================================
// Destek (kullanici tarafi)
// =====================================================================================

@Composable
fun SupportChatDialog(viewModel: AttendanceViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    val role by viewModel.userRole.collectAsStateWithLifecycle()
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val myUid = CommunicationRepository.currentUid
    var thread by remember { mutableStateOf<SupportThread?>(null) }
    var messages by remember { mutableStateOf<List<SupportMessage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }

    DisposableEffect(myUid) {
        if (myUid.isBlank()) { loading = false; return@DisposableEffect onDispose { } }
        val tReg = CommunicationRepository.listenMyThread { t ->
            thread = t
            if (t == null) loading = false
            if (t?.userUnread == true) CommunicationRepository.markThreadReadByUser()
        }
        val mReg = CommunicationRepository.listenSupportMessages(myUid, onChange = {
            messages = it
            loading = false
        }, onError = { loading = false })
        onDispose { tReg?.remove(); mReg.remove() }
    }

    val lastAdminAt = messages.filter { it.fromAdmin }.maxOfOrNull { it.createdAt } ?: 0L

    ChatScreenDialog(
        title = "Destek",
        subtitle = when {
            thread == null -> "Sorununuzu yazın, size dönelim"
            thread?.isAnswered == true -> "Cevaplandı"
            else -> "İnceleniyor"
        },
        icon = Icons.Default.SupportAgent,
        onDismiss = onDismiss,
        inputEnabled = myUid.isNotBlank() && !sending,
        sending = sending,
        placeholder = "Sorunu kısaca anlatın…",
        statusChip = thread?.let { t ->
            if (t.isAnswered) StatusChipData("Cevaplandı", Icons.Default.MarkEmailRead, c.statusPresentFg, c.statusPresentBg)
            else StatusChipData("İnceleniyor", Icons.Default.HourglassTop, c.statusLateFg, c.statusLateBg)
        },
        onSend = { text, clear ->
            sending = true
            CommunicationRepository.sendSupportFromUser(
                name = account?.displayName.orEmpty(),
                email = account?.email.orEmpty(),
                role = role.roleKey,
                companyId = viewModel.activeCompanyId(),
                appVersion = AppUpdater.currentVersionName,
                text = text
            ) { ok ->
                sending = false
                if (ok) clear() else Toast.makeText(context, "Mesaj gönderilemedi", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        when {
            loading -> CenterLoading()
            messages.isEmpty() -> CenterInfo(
                Icons.Default.SupportAgent,
                "Bir sorun mu var?",
                "Uygulamayla ilgili yaşadığınız sorunu veya önerinizi yazın. Mesajınız cevaplanana kadar \"İnceleniyor\" olarak görünür."
            )
            else -> MessageList(
                items = messages.map {
                    val pending = !it.fromAdmin && it.createdAt > lastAdminAt
                    BubbleData(
                        id = it.id,
                        text = it.text,
                        mine = !it.fromAdmin,
                        header = if (it.fromAdmin) "Destek ekibi" else null,
                        createdAt = it.createdAt,
                        footer = if (it.fromAdmin) null else if (pending) "İnceleniyor" else "Cevaplandı",
                        footerColor = if (pending) c.statusLateFg else c.statusPresentFg
                    )
                }
            )
        }
    }
}

// =====================================================================================
// Destek (super yonetici paneli)
// =====================================================================================

@Composable
fun AdminSupportSection(modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    var threads by remember { mutableStateOf<List<SupportThread>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var openThread by remember { mutableStateOf<SupportThread?>(null) }

    DisposableEffect(Unit) {
        val reg = CommunicationRepository.listenAllThreads(onChange = {
            threads = it
            loading = false
            error = null
        }, onError = {
            loading = false
            error = it
        })
        onDispose { reg.remove() }
    }

    val waiting = threads.count { !it.isAnswered }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "support_summary") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    value = "$waiting",
                    label = "Cevap bekleyen",
                    icon = Icons.Default.HourglassTop,
                    accentColor = c.statusLateFg,
                    badgeContainerColor = c.statusLateBg,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    value = "${threads.size}",
                    label = "Toplam talep",
                    icon = Icons.Default.SupportAgent,
                    accentColor = c.primary,
                    badgeContainerColor = c.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        when {
            loading -> item(key = "support_loading") {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            error != null -> item(key = "support_error") {
                EmptyState(Icons.Default.SupportAgent, "Yüklenemedi", error ?: "")
            }
            threads.isEmpty() -> item(key = "support_empty") {
                EmptyState(Icons.Default.SupportAgent, "Henüz geri bildirim yok", "Kullanıcılar uygulamadan destek mesajı gönderince burada görünür.")
            }
            else -> items(threads, key = { it.uid }) { t ->
                AppCard(onClick = { openThread = t }, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialAvatar(name = t.name.ifBlank { t.email }, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    t.name.ifBlank { t.email.ifBlank { "İsimsiz kullanıcı" } },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (t.adminUnread) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (t.adminUnread) {
                                    Spacer(Modifier.width(6.dp))
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error))
                                }
                            }
                            Text(
                                "${CommunicationRepository.roleTitle(t.role)} · ${formatShort(t.updatedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(t.lastMessage, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.width(8.dp))
                        if (t.isAnswered) {
                            StatusPill(label = "Cevaplandı", fgColor = c.statusPresentFg, bgColor = c.statusPresentBg)
                        } else {
                            StatusPill(label = "Bekliyor", fgColor = c.statusLateFg, bgColor = c.statusLateBg)
                        }
                    }
                }
            }
        }
    }

    openThread?.let { t ->
        AdminSupportThreadDialog(thread = threads.firstOrNull { it.uid == t.uid } ?: t) { openThread = null }
    }
}

@Composable
private fun AdminSupportThreadDialog(thread: SupportThread, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    var messages by remember { mutableStateOf<List<SupportMessage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }

    DisposableEffect(thread.uid) {
        CommunicationRepository.markThreadReadByAdmin(thread.uid)
        val reg = CommunicationRepository.listenSupportMessages(thread.uid, onChange = {
            messages = it
            loading = false
        }, onError = { loading = false })
        onDispose { reg.remove() }
    }

    ChatScreenDialog(
        title = thread.name.ifBlank { thread.email.ifBlank { "Kullanıcı" } },
        subtitle = listOf(
            CommunicationRepository.roleTitle(thread.role),
            thread.email,
            thread.appVersion.takeIf { it.isNotBlank() }?.let { "v$it" }
        ).filter { !it.isNullOrBlank() }.joinToString(" · "),
        icon = Icons.Default.SupportAgent,
        onDismiss = onDismiss,
        inputEnabled = !sending,
        sending = sending,
        placeholder = "Cevabınızı yazın…",
        statusChip = if (thread.isAnswered) StatusChipData("Cevaplandı", Icons.Default.MarkEmailRead, c.statusPresentFg, c.statusPresentBg)
        else StatusChipData("Cevap bekliyor", Icons.Default.HourglassTop, c.statusLateFg, c.statusLateBg),
        onSend = { text, clear ->
            sending = true
            CommunicationRepository.sendSupportFromAdmin(thread.uid, text) { ok ->
                sending = false
                if (ok) clear() else Toast.makeText(context, "Cevap gönderilemedi", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        if (loading) CenterLoading() else MessageList(
            items = messages.map {
                BubbleData(
                    id = it.id,
                    text = it.text,
                    mine = it.fromAdmin,
                    header = if (it.fromAdmin) null else thread.name.ifBlank { "Kullanıcı" },
                    createdAt = it.createdAt,
                    footer = null,
                    footerColor = c.textSecondary
                )
            }
        )
    }
}

// =====================================================================================
// Ortak sohbet iskeleti
// =====================================================================================

private data class StatusChipData(val label: String, val icon: ImageVector, val fg: Color, val bg: Color)

private data class BubbleData(
    val id: String,
    val text: String,
    val mine: Boolean,
    val header: String?,
    val createdAt: Long,
    val footer: String?,
    val footerColor: Color
)

@Composable
private fun ChatScreenDialog(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    inputEnabled: Boolean,
    sending: Boolean,
    placeholder: String,
    onSend: (text: String, clear: () -> Unit) -> Unit,
    statusChip: StatusChipData? = null,
    content: @Composable () -> Unit
) {
    val c = LocalAppColors.current
    var input by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        // Android 15+ pencereyi sistem cubuklarinin altina kadar cizer. Cubuk ve klavye
        // yuksekligini pencerenin kendisinden okuyup elle bosluk birakiyoruz.
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        val ctx = LocalContext.current
        val density = LocalDensity.current
        // Gorunen alani (klavye ve sistem cubuklari haric) pencereden olcup bosluk birakiyoruz.
        var topPx by remember { mutableStateOf(0) }
        var bottomPx by remember { mutableStateOf(0) }
        DisposableEffect(dialogWindow) {
            val w = dialogWindow
            val decor = w?.decorView
            w?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            @Suppress("DEPRECATION")
            w?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            val navFallback = sysDimen(ctx, "navigation_bar_height")
            val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
                if (decor == null) return@OnGlobalLayoutListener
                val visible = android.graphics.Rect()
                decor.getWindowVisibleDisplayFrame(visible)
                val loc = IntArray(2)
                decor.getLocationOnScreen(loc)
                val winTop = loc[1]
                val winBottom = loc[1] + decor.height
                val newTop = (visible.top - winTop).coerceAtLeast(0)
                var newBottom = (winBottom - visible.bottom).coerceAtLeast(0)
                if (newBottom == 0 && winBottom >= decor.resources.displayMetrics.heightPixels) newBottom = navFallback
                if (newTop != topPx) topPx = newTop
                if (newBottom != bottomPx) bottomPx = newBottom
            }
            decor?.viewTreeObserver?.addOnGlobalLayoutListener(listener)
            decor?.post { listener.onGlobalLayout() }
            onDispose { decor?.viewTreeObserver?.removeOnGlobalLayoutListener(listener) }
        }
        val topPad = with(density) { topPx.toDp() }
        val bottomPad = with(density) { bottomPx.toDp() }
        Surface(modifier = Modifier.fillMaxSize(), color = c.background) {
            Column(Modifier.fillMaxSize().padding(top = topPad, bottom = bottomPad)) {
                // Ust bar
                Row(
                    Modifier.fillMaxWidth().padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = c.textPrimary)
                    }
                    Surface(shape = CircleShape, color = c.primaryContainer, modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = c.primary, modifier = Modifier.size(21.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    statusChip?.let {
                        Spacer(Modifier.width(8.dp))
                        StatusPill(label = it.label, fgColor = it.fg, bgColor = it.bg, icon = it.icon)
                    }
                }

                Box(Modifier.weight(1f).fillMaxWidth()) { content() }

                // Yazma alani
                Surface(color = c.surfaceContainer, shadowElevation = 8.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        TextField(
                            value = input,
                            onValueChange = { input = it.take(2000) },
                            enabled = inputEnabled,
                            placeholder = { Text(placeholder, maxLines = 1) },
                            maxLines = 5,
                            shape = RoundedCornerShape(26.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = c.surfaceContainerHigh,
                                unfocusedContainerColor = c.surfaceContainerHigh,
                                disabledContainerColor = c.surfaceContainerHigh,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = { if (input.isNotBlank()) onSend(input) { input = "" } },
                            enabled = inputEnabled && input.isNotBlank(),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = c.primary, contentColor = Color.White),
                            modifier = Modifier.size(54.dp)
                        ) {
                            if (sending) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            else Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageList(items: List<BubbleData>) {
    val state = rememberLazyListState()
    LaunchedEffect(items.size) {
        if (items.isNotEmpty()) state.animateScrollToItem(items.size - 1 + dayHeaderCount(items))
    }
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        var lastDay = ""
        items.forEach { b ->
            val day = dayLabel(b.createdAt)
            if (day != lastDay) {
                lastDay = day
                item(key = "day_${b.id}") { DayHeader(day) }
            }
            item(key = b.id) { ChatBubble(b) }
        }
    }
}

private fun dayHeaderCount(items: List<BubbleData>): Int = items.map { dayLabel(it.createdAt) }.distinct().size

@Composable
private fun DayHeader(label: String) {
    val c = LocalAppColors.current
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = c.textSecondary,
            modifier = Modifier.clip(PillShape).background(c.surfaceContainerHigh).padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ChatBubble(b: BubbleData) {
    val c = LocalAppColors.current
    val bg = if (b.mine) c.primary else c.surfaceContainer
    val fg = if (b.mine) Color.White else c.textPrimary
    val shape = RoundedCornerShape(
        topStart = 22.dp, topEnd = 22.dp,
        bottomStart = if (b.mine) 22.dp else 6.dp,
        bottomEnd = if (b.mine) 6.dp else 22.dp
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (b.mine) Alignment.End else Alignment.Start) {
        Column(
            Modifier.widthIn(max = 300.dp).clip(shape).background(bg).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            b.header?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (b.mine) Color.White.copy(alpha = 0.85f) else c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
            }
            Text(b.text, style = MaterialTheme.typography.bodyMedium, color = fg)
            Spacer(Modifier.height(2.dp))
            Text(
                formatTime(b.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = if (b.mine) Color.White.copy(alpha = 0.7f) else c.textSecondary,
                modifier = Modifier.align(Alignment.End)
            )
        }
        b.footer?.let {
            Spacer(Modifier.height(2.dp))
            Text(it, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = b.footerColor, modifier = Modifier.padding(horizontal = 6.dp))
        }
    }
}

@Composable
private fun CenterLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun CenterInfo(icon: ImageVector, title: String, text: String) {
    val c = LocalAppColors.current
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = c.primaryContainer, modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = c.primary, modifier = Modifier.size(34.dp)) }
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, textAlign = TextAlign.Center)
    }
}

private fun formatTime(ms: Long): String = SimpleDateFormat("HH:mm", trLocale).format(Date(ms))

private fun formatShort(ms: Long): String {
    if (ms <= 0) return ""
    return if (dayLabel(ms) == "Bugün") formatTime(ms) else SimpleDateFormat("d MMM HH:mm", trLocale).format(Date(ms))
}

private fun dayLabel(ms: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = ms }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    fun same(a: Calendar, b: Calendar) = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    return when {
        same(cal, today) -> "Bugün"
        same(cal, yesterday) -> "Dün"
        else -> SimpleDateFormat("d MMMM yyyy", trLocale).format(Date(ms))
    }
}

private fun sysDimen(context: android.content.Context, name: String): Int {
    val id = context.resources.getIdentifier(name, "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else 0
}
