package com.example.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/** Ana sayfaya kısayol olarak eklenebilen her şey. */
enum class AppShortcut(val label: String, val icon: ImageVector, val group: String) {
    ATTENDANCE("Yoklama", Icons.Default.AssignmentTurnedIn, "Ekranlar"),
    EMPLOYEES("Personel", Icons.Default.People, "Ekranlar"),
    SALARY("Maaşlar", Icons.Default.Payments, "Ekranlar"),
    PUANTAJ("Puantaj", Icons.Default.CalendarMonth, "Ekranlar"),
    FASON("Fason ve gider", Icons.Default.PrecisionManufacturing, "Ekranlar"),
    JOB_MARKET("İş ilanları", Icons.Default.Storefront, "Ekranlar"),
    MACHINES("Makine bakımı", Icons.Default.Build, "Araçlar"),
    LOGBOOK("Atölye defteri", Icons.Default.Book, "Araçlar"),
    PIECE_COST("Parça maliyeti", Icons.Default.Calculate, "Araçlar"),
    MONTH_SUMMARY("Ay sonu özeti", Icons.Default.Share, "Araçlar"),
    SETTINGS("Ayarlar", Icons.Default.Settings, "Hesap"),
    TUTORIAL("Nasıl kullanılır?", Icons.AutoMirrored.Filled.HelpOutline, "Hesap"),
    REFERRAL("Davet et, kazan", Icons.Default.CardGiftcard, "Hesap"),
    PORTAL("Giriş türünü değiştir", Icons.Default.SwapHoriz, "Hesap");
}

/** Alt menüdeki "Daha fazla"dan ana sayfaya iş göndermek için (ör. makine bakımını aç). */
object AppActionBus {
    val pending = MutableStateFlow<AppShortcut?>(null)
}

/** Kullanıcının seçtiği ana sayfa kısayolları (sırasıyla) telefonda saklanır. */
object ShortcutStore {
    private const val PREFS = "home_shortcuts"
    private const val KEY = "list"
    val DEFAULT = listOf(
        AppShortcut.EMPLOYEES, AppShortcut.SALARY, AppShortcut.PUANTAJ, AppShortcut.JOB_MARKET,
        AppShortcut.MACHINES, AppShortcut.PIECE_COST, AppShortcut.LOGBOOK, AppShortcut.SETTINGS
    )

    fun load(context: Context): List<AppShortcut> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return DEFAULT
        return raw.split(',').mapNotNull { n -> AppShortcut.values().firstOrNull { it.name == n } }
    }

    fun save(context: Context, list: List<AppShortcut>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, list.joinToString(",") { it.name }).apply()
    }
}

/** Basınca hafifçe küçülen yüzey (abartısız dokunma hissi). */
@Composable
private fun Modifier.pressScale(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.94f else 1f, tween(120), label = "press")
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

/** Açılışta sırayla, yumuşakça beliren öğe. */
@Composable
fun Modifier.gentleAppear(index: Int): Modifier {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(30L * index.coerceAtMost(12))
        a.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
    }
    return this.graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * 18f
        val sc = 0.96f + 0.04f * a.value
        scaleX = sc; scaleY = sc
    }
}

/** Ana sayfa kısayolları: 4 sütunlu sade ikon ızgarası + düzenle. */
@Composable
fun ShortcutGrid(shortcuts: List<AppShortcut>, onClick: (AppShortcut) -> Unit, onEdit: () -> Unit) {
    val c = LocalAppColors.current
    Column(Modifier.fillMaxWidth().testTag("home_shortcuts")) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Kısayollar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = c.textPrimary, modifier = Modifier.weight(1f))
            TextButton(onClick = onEdit, modifier = Modifier.testTag("home_shortcuts_edit")) {
                Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Düzenle")
            }
        }
        Surface(shape = RoundedCornerShape(20.dp), color = c.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 14.dp, horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (shortcuts.isEmpty()) {
                    Text(
                        "Kısayol yok. \"Düzenle\"ye dokunup sık kullandıklarınızı ekleyin.",
                        style = MaterialTheme.typography.bodyMedium, color = c.textSecondary,
                        modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center
                    )
                }
                shortcuts.chunked(4).forEachIndexed { row, items ->
                    Row(Modifier.fillMaxWidth()) {
                        items.forEachIndexed { col, s ->
                            ShortcutTile(s, Modifier.weight(1f).gentleAppear(row * 4 + col)) { onClick(s) }
                        }
                        repeat(4 - items.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutTile(s: AppShortcut, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalAppColors.current
    val src = remember { MutableInteractionSource() }
    Column(
        modifier
            .pressScale(src)
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("shortcut_${s.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)).background(c.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(s.icon, null, tint = c.primary, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            s.label,
            style = MaterialTheme.typography.labelMedium,
            color = c.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

/** Kısayolları seç / sırala. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcutEditSheet(current: List<AppShortcut>, onSave: (List<AppShortcut>) -> Unit, onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val selected = remember { mutableStateListOf<AppShortcut>().apply { addAll(current) } }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = c.background) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Kısayolları düzenle", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                    Text("Seçtikleriniz ana sayfada bu sırayla görünür.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                TextButton(onClick = { onSave(selected.toList()) }, modifier = Modifier.testTag("shortcuts_save")) { Text("Bitti", fontWeight = FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(8.dp))
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                if (selected.isNotEmpty()) {
                    GroupLabel("Ana sayfada (${selected.size})")
                    GroupCard {
                        selected.toList().forEachIndexed { i, s ->
                            Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { selected.remove(s) }) { Icon(Icons.Default.CheckCircle, "Çıkar", tint = c.primary) }
                                Icon(s.icon, null, tint = c.textSecondary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(s.label, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = Modifier.weight(1f))
                                if (i > 0) IconButton(onClick = { selected.removeAt(i); selected.add(i - 1, s) }) {
                                    Icon(Icons.Default.KeyboardArrowUp, "Yukarı taşı", tint = c.textSecondary)
                                }
                            }
                        }
                    }
                }
                val rest = AppShortcut.values().filter { it !in selected }
                rest.groupBy { it.group }.forEach { (group, items) ->
                    GroupLabel(group)
                    GroupCard {
                        items.forEach { s ->
                            Row(
                                Modifier.fillMaxWidth().clickable { selected.add(s) }.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { selected.add(s) }) { Icon(Icons.Default.RadioButtonUnchecked, "Ekle", tint = c.textMuted) }
                                Icon(s.icon, null, tint = c.textSecondary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(s.label, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                TextButton(onClick = { selected.clear(); selected.addAll(ShortcutStore.DEFAULT) }, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Varsayılana döndür", color = c.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text.uppercase(java.util.Locale("tr", "TR")),
        style = MaterialTheme.typography.labelMedium,
        color = LocalAppColors.current.textSecondary,
        modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp)
    )
}

@Composable
private fun GroupCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = LocalAppColors.current.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

/** Alt menüdeki "Daha fazla": diğer tüm ekranlar ve araçlar, iOS ayarları gibi gruplu liste. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreMenuSheet(onPick: (AppShortcut) -> Unit, onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hidden = setOf(AppShortcut.ATTENDANCE, AppShortcut.FASON, AppShortcut.JOB_MARKET) // zaten alt menüde
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = c.background) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 20.dp).testTag("more_menu")) {
            Text("Daha fazla", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, color = c.textPrimary, modifier = Modifier.padding(start = 4.dp))
            AppShortcut.values().filter { it !in hidden }.groupBy { it.group }.forEach { (group, items) ->
                GroupLabel(group)
                GroupCard {
                    items.forEachIndexed { i, s ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onPick(s) }.padding(horizontal = 14.dp, vertical = 12.dp).testTag("more_${s.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(c.primaryContainer), contentAlignment = Alignment.Center) {
                                Icon(s.icon, null, tint = c.primary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(s.label, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted)
                        }
                        if (i < items.lastIndex) Box(Modifier.fillMaxWidth().padding(start = 58.dp).height(0.5.dp).background(c.outlineVariant))
                    }
                }
            }
        }
    }
}

@Suppress("unused")
private val unusedColor = Color.Transparent
