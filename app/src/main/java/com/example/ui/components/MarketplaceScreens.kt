@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.ui.theme.LocalAppColors
import com.example.util.ChatMessage
import com.example.util.FirmProfile
import com.example.util.FirmRating
import com.example.util.FirmReview
import com.example.util.JobListing
import com.example.util.ListingRequest
import com.example.util.ListingStatus
import com.example.util.MarketOptions
import com.example.util.MarketplaceRepository
import com.example.util.MediaPayload
import com.example.util.RequestStatus
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val trLoc = Locale("tr", "TR")
private fun mMoney(v: Double) = String.format(trLoc, "%,.2f ₺", v)
private fun mCount(v: Int) = String.format(trLoc, "%,d", v)
private fun mDate(iso: String): String = runCatching {
    val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!
    SimpleDateFormat("d MMM yyyy", trLoc).format(d)
}.getOrDefault(iso)
private fun mDateTime(ms: Long): String = if (ms <= 0) "" else SimpleDateFormat("d MMM HH:mm", trLoc).format(Date(ms))
private fun parseNum(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()

private fun dial(context: Context, phone: String) {
    if (phone.isBlank()) return
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.filter { it.isDigit() || it == '+' }))) }
}

private fun openLink(context: Context, link: String) {
    val url = if (link.startsWith("http")) link else "https://$link"
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show() }
}

private fun openMediaFile(context: Context, m: MediaPayload) {
    runCatching {
        val dir = File(context.cacheDir, "market").apply { mkdirs() }
        val safe = m.name.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "dosya" }
        val f = File(dir, safe)
        f.writeBytes(Base64.decode(m.base64, Base64.DEFAULT))
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
        val i = Intent(Intent.ACTION_VIEW).setDataAndType(uri, m.mime.ifBlank { "*/*" })
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(i, "Dosyayı aç"))
    }.onFailure { Toast.makeText(context, "Dosya açılamadı", Toast.LENGTH_SHORT).show() }
}

// =========================================================================== Ortak parçalar

@Composable
private fun FullScreen(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    // Bazı telefonlarda pencere ekrandan taşıyor. Ekranda gerçekten görünen alanı ölçüp
    // üstten ve alttan taşan kısım kadar boşluk veriyoruz (klavye açılınca da yeniden ölçülür).
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val view = androidx.compose.ui.platform.LocalView.current
        val density = androidx.compose.ui.platform.LocalDensity.current
        var padTop by remember { mutableStateOf(0) }
        var overflowBars by remember { mutableStateOf(0) }   // pencerenin sistem çubuklarının altına taşan kısmı
        var viewBottomOnScreen by remember { mutableStateOf(0) }
        var screenHeight by remember { mutableStateOf(0) }
        // Pencereyi telefon kendisi kaydırmasın; klavye boşluğunu biz veriyoruz (yoksa iki kez kayıyor)
        androidx.compose.runtime.SideEffect {
            (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                ?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        }
        val imeBottom = androidx.compose.foundation.layout.WindowInsets.ime.getBottom(density)
        androidx.compose.runtime.DisposableEffect(view) {
            val measure = {
                val r = android.graphics.Rect()
                view.getWindowVisibleDisplayFrame(r)
                val loc = IntArray(2)
                view.getLocationOnScreen(loc)
                @Suppress("DEPRECATION")
                val dm = android.util.DisplayMetrics().also { view.display?.getRealMetrics(it) }
                if (view.height > 0) {
                    padTop = (r.top - loc[1]).coerceAtLeast(0)
                    viewBottomOnScreen = loc[1] + view.height
                    screenHeight = if (dm.heightPixels > 0) dm.heightPixels else r.bottom
                    // Klavye açıkken görünen alan küçülür; çubuk taşmasını yalnızca klavye kapalıyken ölç
                    if (r.bottom >= screenHeight - (screenHeight / 6)) overflowBars = (viewBottomOnScreen - r.bottom).coerceAtLeast(0)
                }
            }
            val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener { measure() }
            view.viewTreeObserver.addOnGlobalLayoutListener(listener)
            measure()
            onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
        }
        Surface(color = LocalAppColors.current.background, modifier = Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .padding(
                        top = with(density) { padTop.toDp() }.coerceAtLeast(8.dp),
                        bottom = with(density) {
                            val imeOverlap = if (imeBottom > 0 && screenHeight > 0) imeBottom + viewBottomOnScreen - screenHeight else 0
                            maxOf(overflowBars, imeOverlap).coerceAtLeast(0).toDp()
                        } + 12.dp
                    )
                    .consumeWindowInsets(androidx.compose.foundation.layout.WindowInsets.systemBars.union(androidx.compose.foundation.layout.WindowInsets.ime))
            ) { content() }
        }
    }
}

@Composable
private fun TopBar(title: String, subtitle: String?, onClose: (() -> Unit)?, trailing: @Composable () -> Unit = {}) {
    val c = LocalAppColors.current
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = c.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2)
        }
        trailing()
        if (onClose != null) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Kapat", tint = c.textPrimary) }
        }
    }
}

@Composable
private fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, badges: List<Int> = emptyList()) {
    val c = LocalAppColors.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).clip(RoundedCornerShape(12.dp))
            .background(c.surfaceContainerHigh).padding(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(if (sel) c.surface else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) c.textPrimary else c.textSecondary, fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal)
                    val b = badges.getOrNull(i) ?: 0
                    if (b > 0) {
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.clip(CircleShape).background(c.statusAbsentFg).padding(horizontal = 6.dp, vertical = 1.dp)) {
                            Text("$b", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Chips(options: List<String>, isSelected: (String) -> Boolean, onClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            val sel = isSelected(o)
            Surface(
                onClick = { onClick(o) },
                shape = RoundedCornerShape(50),
                color = if (sel) c.textPrimary else c.surfaceContainerHigh,
            ) {
                Text(
                    o,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) c.background else c.textPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun Tag(text: String) {
    val c = LocalAppColors.current
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = c.textSecondary,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(c.surfaceContainerHigh).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun Stars(value: Double, size: Int = 14) {
    val c = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            Icon(
                if (value >= i - 0.25) Icons.Default.Star else Icons.Default.StarBorder,
                null,
                tint = c.accentAmber,
                modifier = Modifier.size(size.dp)
            )
        }
    }
}

@Composable
private fun RatingLine(r: FirmRating?) {
    val c = LocalAppColors.current
    if (r == null || r.count == 0) {
        Text("Henüz puan yok", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Stars(r.average)
            Spacer(Modifier.width(4.dp))
            Text(String.format(trLoc, "%.1f", r.average) + " (${r.count})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
        }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier.fillMaxWidth(), type: KeyboardType = KeyboardType.Text, singleLine: Boolean = true, minLines: Int = 1, numeric: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (numeric) com.example.util.ThousandsTransformation else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(trLoc), style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.textSecondary, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Thumb(b64: String, size: Int = 72) {
    val c = LocalAppColors.current
    val bmp = remember(b64) { if (b64.isBlank()) null else MarketplaceRepository.decodeBitmap(b64) }
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(12.dp)).background(c.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Icon(Icons.Default.Image, null, tint = c.textMuted)
    }
}

@Composable
private fun StatusPill(text: String, fg: androidx.compose.ui.graphics.Color, bg: androidx.compose.ui.graphics.Color) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
private fun requestStatusPill(status: String) {
    val c = LocalAppColors.current
    when (status) {
        RequestStatus.ACCEPTED -> StatusPill("Onaylandı", c.statusPresentFg, c.statusPresentBg)
        RequestStatus.REJECTED -> StatusPill("Reddedildi", c.statusAbsentFg, c.statusAbsentBg)
        else -> StatusPill("Bekliyor", c.statusLateFg, c.statusLateBg)
    }
}

// =========================================================================== FİRMA PORTALI

/** Mal diktirmek isteyen firmaların paneli: profil, ilanlar ve gelen talepler. */
@Composable
fun FirmPortalScreen(onExit: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var firm by remember { mutableStateOf<FirmProfile?>(null) }
    var editProfile by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        firm = runCatching { MarketplaceRepository.loadMyFirm() }.getOrNull()
        loading = false
    }

    // Geri tuşu: profil düzenleniyorsa düzenlemeyi kapatır, değilse giriş seçimine döner
    androidx.activity.compose.BackHandler(enabled = !loading) {
        if (editProfile && firm != null) editProfile = false else onExit()
    }

    Surface(color = c.background, modifier = Modifier.fillMaxSize().testTag("firm_portal")) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.primary) }
                firm == null || editProfile -> FirmProfileForm(
                    initial = firm,
                    onSaved = { firm = it; editProfile = false },
                    onCancel = if (firm != null) ({ editProfile = false }) else null,
                    onExit = onExit
                )
                else -> FirmHome(firm!!, onEditProfile = { editProfile = true }, onExit = onExit)
            }
        }
    }
}

@Composable
private fun FirmProfileForm(initial: FirmProfile?, onSaved: (FirmProfile) -> Unit, onCancel: (() -> Unit)?, onExit: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var contact by remember { mutableStateOf(initial?.contactName ?: MarketplaceRepository.displayName) }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "") }
    var about by remember { mutableStateOf(initial?.about ?: "") }
    var saving by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().imePadding()) {
        TopBar(
            if (initial == null) "Firma girişi" else "Firma profili",
            "Mal diktirmek isteyen firmalar için. Bilgileriniz ilanlarınızda görünür.",
            onClose = onCancel ?: onExit
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Field("Firma adı", name, { name = it.take(80) })
            Field("Yetkili kişi", contact, { contact = it.take(60) })
            Field("Telefon", phone, { phone = it.take(20) }, type = KeyboardType.Phone)
            Field("Şehir / semt", city, { city = it.take(40) })
            Field("Firma hakkında (isteğe bağlı)", about, { about = it.take(400) }, singleLine = false, minLines = 3)
            Text("E-posta: ${MarketplaceRepository.email}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isBlank() || phone.isBlank()) {
                        Toast.makeText(context, "Firma adı ve telefon gerekli", Toast.LENGTH_SHORT).show(); return@Button
                    }
                    saving = true
                    scope.launch {
                        val p = FirmProfile(MarketplaceRepository.uid, name, contact, phone, city, MarketplaceRepository.email, about)
                        runCatching { MarketplaceRepository.saveMyFirm(p) }
                            .onSuccess { onSaved(p) }
                            .onFailure { Toast.makeText(context, "Kaydedilemedi: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
                        saving = false
                    }
                },
                enabled = !saving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("firm_profile_save")
            ) { Text(if (saving) "Kaydediliyor…" else if (initial == null) "Kaydet ve devam et" else "Kaydet", fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FirmHome(firm: FirmProfile, onEditProfile: () -> Unit, onExit: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    val listings = remember { mutableStateListOf<JobListing>() }
    val requests = remember { mutableStateListOf<ListingRequest>() }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var openRequest by remember { mutableStateOf<ListingRequest?>(null) }
    var confirmDelete by remember { mutableStateOf<JobListing?>(null) }
    var myRating by remember { mutableStateOf<FirmRating?>(null) }
    var myReviews by remember { mutableStateOf<List<FirmReview>>(emptyList()) }

    DisposableEffect(Unit) {
        val a = MarketplaceRepository.listenMyListings({ listings.clear(); listings.addAll(it) }, { error = it })
        val b = MarketplaceRepository.listenRequestsForFirm({ requests.clear(); requests.addAll(it) }, { error = it })
        onDispose { a.remove(); b.remove() }
    }
    LaunchedEffect(tab) {
        if (tab == 2) {
            myReviews = MarketplaceRepository.loadReviews(firm.uid)
            myRating = MarketplaceRepository.loadRatings(listOf(firm.uid))[firm.uid]
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(firm.name, "Firma paneli · ${firm.city.ifBlank { "şehir girilmedi" }}", onClose = null) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("firm_exit")) { Icon(Icons.Default.Logout, "Çıkış", tint = c.textSecondary) }
        }
        Segmented(listOf("İlanlarım", "Talepler", "Profil"), tab, { tab = it }, badges = listOf(0, requests.count { it.firmUnread }, 0))
        Spacer(Modifier.height(10.dp))
        error?.let {
            Text("Bağlantı sorunu: $it", color = c.statusAbsentFg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 20.dp))
        }
        when (tab) {
            0 -> LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = { showCreate = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("firm_new_listing")
                    ) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Yeni ilan ver", fontWeight = FontWeight.SemiBold)
                    }
                }
                if (listings.isEmpty()) item {
                    EmptyHint("Henüz ilanınız yok", "Diktirmek istediğiniz ürünün fotoğrafını, adedini ve fiyatını yazın; atölyeler size ulaşsın.")
                }
                items(listings, key = { it.id }) { l ->
                    MyListingCard(
                        l,
                        onToggle = {
                            scope.launch {
                                runCatching { MarketplaceRepository.setListingStatus(l.id, if (l.status == ListingStatus.OPEN) ListingStatus.CLOSED else ListingStatus.OPEN) }
                            }
                        },
                        onDelete = { confirmDelete = l },
                        onRequests = { tab = 1 }
                    )
                }
            }
            1 -> LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (requests.isEmpty()) item {
                    EmptyHint("Henüz talep yok", "Atölyeler ilanınıza teklif verince burada görünür. Görüşüp en uygun atölyeyi onaylayın.")
                }
                items(requests, key = { it.id }) { r ->
                    RequestCard(r, asFirm = true) { openRequest = r }
                }
            }
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoCard {
                    Text(firm.name, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    RatingLine(myRating)
                    Spacer(Modifier.height(10.dp))
                    KV("Yetkili", firm.contactName)
                    KV("Telefon", firm.phone)
                    KV("Şehir", firm.city)
                    KV("E-posta", firm.email)
                    if (firm.about.isNotBlank()) { Spacer(Modifier.height(6.dp)); Text(firm.about, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onEditProfile, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Profili düzenle") }
                }
                SectionLabel("Atölyelerin yorumları")
                if (myReviews.isEmpty()) Text("Henüz yorum yok. İş verdiğiniz atölyeler sizi puanlayabilir.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                myReviews.forEach { ReviewItem(it) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showCreate) CreateListingDialog(firm, onDismiss = { showCreate = false })
    openRequest?.let { r ->
        val live = requests.firstOrNull { it.id == r.id } ?: r
        RequestThreadDialog(live, asFirm = true, onDismiss = { openRequest = null })
    }
    confirmDelete?.let { l ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("İlan silinsin mi?") },
            text = { Text("\"${l.title}\" ilanı ve fotoğrafları silinecek.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    scope.launch {
                        runCatching { MarketplaceRepository.deleteListing(l) }
                            .onFailure { Toast.makeText(context, "Silinemedi: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
                    }
                }) { Text("Sil", color = c.statusAbsentFg) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun EmptyHint(title: String, body: String) {
    val c = LocalAppColors.current
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Storefront, null, tint = c.textMuted, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    val c = LocalAppColors.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surfaceContainer).padding(16.dp), content = content)
}

@Composable
private fun KV(k: String, v: String) {
    val c = LocalAppColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(k, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, modifier = Modifier.width(110.dp))
        Text(v.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MyListingCard(l: JobListing, onToggle: () -> Unit, onDelete: () -> Unit, onRequests: () -> Unit) {
    val c = LocalAppColors.current
    InfoCard {
        Row {
            Thumb(l.thumb, 64)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(l.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${l.productType} · ${mCount(l.quantity)} adet · ${mMoney(l.unitPrice)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Spacer(Modifier.height(6.dp))
                when (l.status) {
                    ListingStatus.OPEN -> StatusPill("Yayında", c.statusPresentFg, c.statusPresentBg)
                    ListingStatus.AWARDED -> StatusPill("Verildi: ${l.awardedCompanyName}", c.info, c.infoContainer)
                    else -> StatusPill("Kapalı", c.textSecondary, c.surfaceContainerHigh)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onRequests) { Text("${l.requestCount} talep") }
            Spacer(Modifier.weight(1f))
            if (l.status != ListingStatus.AWARDED) {
                TextButton(onClick = onToggle) { Text(if (l.status == ListingStatus.OPEN) "Yayından kaldır" else "Yeniden yayınla") }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Sil", tint = c.textSecondary) }
        }
    }
}

@Composable
private fun RequestCard(r: ListingRequest, asFirm: Boolean, onClick: () -> Unit) {
    val c = LocalAppColors.current
    val unread = if (asFirm) r.firmUnread else r.patronUnread
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = c.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (unread) { Box(Modifier.size(8.dp).clip(CircleShape).background(c.primary)); Spacer(Modifier.width(8.dp)) }
                Text(
                    if (asFirm) r.companyName.ifBlank { r.patronName } else r.firmName,
                    style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                requestStatusPill(r.status)
            }
            Spacer(Modifier.height(4.dp))
            Text(r.listingTitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Teklif: ${mMoney(r.offerPrice)} / adet · ${mDateTime(r.updatedAt)}", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
    }
}

// =========================================================================== İLAN OLUŞTURMA

@Composable
private fun CreateListingDialog(firm: FirmProfile, onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    val sections = remember { mutableStateListOf<String>() }
    var qty by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var deadline by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 30) }.time))
    }
    var fabric by remember { mutableStateOf("") }
    var sizes by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    val photos = remember { mutableStateListOf<Uri>() }
    var file by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf("") }

    val pickPhotos = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        uris.forEach { if (photos.size < 5 && it !in photos) photos.add(it) }
        if (uris.size + photos.size > 5) Toast.makeText(context, "En fazla 5 fotoğraf", Toast.LENGTH_SHORT).show()
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            file = uri
            fileName = runCatching {
                context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cur ->
                    if (cur.moveToFirst()) cur.getString(0) else null
                }
            }.getOrNull() ?: "dosya"
        }
    }

    FullScreen(onDismiss = { if (!busy) onDismiss() }) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().testTag("create_listing_dialog")) {
            TopBar("Yeni ilan", "Ne diktirmek istiyorsunuz?", onClose = { if (!busy) onDismiss() })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionLabel("Fotoğraflar (en fazla 5)")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    photos.forEach { u ->
                        Box {
                            UriThumb(u)
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp).clip(CircleShape)
                                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f)).clickable { photos.remove(u) },
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.Close, "Kaldır", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(14.dp)) }
                        }
                    }
                    if (photos.size < 5) {
                        Surface(onClick = { pickPhotos.launch("image/*") }, shape = RoundedCornerShape(12.dp), color = c.surfaceContainerHigh, modifier = Modifier.size(84.dp).testTag("listing_add_photo")) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.Add, null, tint = c.textSecondary)
                                Text("Fotoğraf", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                            }
                        }
                    }
                }
                Field("İlan başlığı (ör. Erkek oxford gömlek)", title, { title = it.take(90) })
                SectionLabel("Ürün türü")
                Chips(MarketOptions.PRODUCTS, { it == product }, { product = it })
                SectionLabel("Hangi işler yapılacak?")
                Chips(MarketOptions.SECTIONS, { it in sections }, { if (it in sections) sections.remove(it) else sections.add(it) })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field("Adet", qty, { v -> qty = v.filter { it.isDigit() }.take(8) }, Modifier.weight(1f), KeyboardType.Number, numeric = true)
                    Field("Parça fiyatı (₺)", price, { v -> val s = v.replace('.', ',').filter { it.isDigit() || it == ',' }.take(10); if (s.count { it == ',' } <= 1) price = s }, Modifier.weight(1f), KeyboardType.Decimal, numeric = true)
                }
                Field("Teslim tarihi (yyyy-aa-gg)", deadline, { deadline = it.take(10) })
                Field("Kumaş (ör. %100 pamuk poplin)", fabric, { fabric = it.take(80) })
                Field("Beden dağılımı (ör. S-M-L-XL: 1-2-2-1)", sizes, { sizes = it.take(120) })
                Field("Açıklama, detaylar", desc, { desc = it.take(1500) }, singleLine = false, minLines = 3)
                SectionLabel("Dosya")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { pickFile.launch("*/*") }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.AttachFile, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                        Text(if (file == null) "Dosya ekle (en fazla 700 KB)" else "Değiştir")
                    }
                    if (file != null) {
                        Text(fileName, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(onClick = { file = null; fileName = "" }) { Icon(Icons.Default.Close, "Kaldır", tint = c.textSecondary) }
                    }
                }
                Field("Büyük dosya bağlantısı (Drive vb., isteğe bağlı)", link, { link = it.take(300) }, type = KeyboardType.Uri)
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.padding(20.dp)) {
                if (busy) Text(progress, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 8.dp))
                Button(
                    onClick = {
                        val q = qty.toIntOrNull() ?: 0
                        val p = parseNum(price) ?: 0.0
                        val err = when {
                            title.isBlank() -> "İlan başlığı yazın"
                            product.isBlank() -> "Ürün türünü seçin"
                            sections.isEmpty() -> "En az bir iş seçin (kesim, dikim…)"
                            q <= 0 -> "Adet girin"
                            p <= 0.0 -> "Parça fiyatı girin"
                            !Regex("\\d{4}-\\d{2}-\\d{2}").matches(deadline) -> "Teslim tarihini yyyy-aa-gg biçiminde yazın"
                            else -> null
                        }
                        if (err != null) { Toast.makeText(context, err, Toast.LENGTH_SHORT).show(); return@Button }
                        busy = true
                        scope.launch {
                            try {
                                progress = "Fotoğraflar hazırlanıyor…"
                                val media = mutableListOf<MediaPayload>()
                                photos.forEach { u -> MarketplaceRepository.preparePhoto(context, u)?.let { media.add(it) } }
                                val thumb = photos.firstOrNull()?.let { MarketplaceRepository.prepareThumb(context, it) } ?: ""
                                file?.let { u ->
                                    val f = MarketplaceRepository.prepareFile(context, u)
                                    if (f == null) {
                                        Toast.makeText(context, "Dosya 700 KB'tan büyük; bağlantı olarak ekleyin", Toast.LENGTH_LONG).show()
                                        busy = false; return@launch
                                    }
                                    media.add(f)
                                }
                                progress = "İlan yayınlanıyor…"
                                MarketplaceRepository.createListing(
                                    firm,
                                    JobListing(
                                        title = title, productType = product, sections = sections.toList(), quantity = q, unitPrice = p,
                                        deadline = deadline, fabric = fabric, sizes = sizes, description = desc, fileLink = link
                                    ),
                                    media, thumb
                                )
                                Toast.makeText(context, "İlanınız yayında", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Yayınlanamadı: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("listing_publish")
                ) { Text(if (busy) "Yayınlanıyor…" else "İlanı yayınla", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun UriThumb(u: Uri) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val bmp by androidx.compose.runtime.produceState<android.graphics.Bitmap?>(null, u) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val o = android.graphics.BitmapFactory.Options().apply { inSampleSize = 8 }
                context.contentResolver.openInputStream(u)?.use { android.graphics.BitmapFactory.decodeStream(it, null, o) }
            }.getOrNull()
        }
    }
    Box(Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(c.surfaceContainerHigh)) {
        bmp?.let { Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

// =========================================================================== PATRON: İŞ İLANLARI

/** Patronların tüm firmaların ilanlarını gördüğü pazar yeri. */
@Composable
fun JobMarketDialog(companyName: String, defaultPhone: String, onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    var tab by remember { mutableStateOf(0) }
    val listings = remember { mutableStateListOf<JobListing>() }
    val myRequests = remember { mutableStateListOf<ListingRequest>() }
    var ratings by remember { mutableStateOf<Map<String, FirmRating>>(emptyMap()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Tümü") }
    var product by remember { mutableStateOf("Tümü") }
    var sort by remember { mutableStateOf(0) }
    var openListing by remember { mutableStateOf<JobListing?>(null) }
    var openRequest by remember { mutableStateOf<ListingRequest?>(null) }

    DisposableEffect(Unit) {
        val a = MarketplaceRepository.listenOpenListings({ listings.clear(); listings.addAll(it); loaded = true }, { error = it; loaded = true })
        val b = MarketplaceRepository.listenRequestsForPatron({ myRequests.clear(); myRequests.addAll(it) }, { })
        onDispose { a.remove(); b.remove() }
    }
    LaunchedEffect(listings.map { it.firmUid }.toSet()) {
        ratings = MarketplaceRepository.loadRatings(listings.map { it.firmUid }.toSet())
    }

    val sortOptions = listOf("Fiyat: yüksekten düşüğe", "Fiyat: düşükten yükseğe", "Toplam tutar", "En yeni", "Teslimi en yakın", "Firma puanı")
    val filtered = listings
        .filter { it.firmUid != MarketplaceRepository.uid }
        .filter { section == "Tümü" || section in it.sections }
        .filter { product == "Tümü" || it.productType == product }
        .filter {
            val q = query.trim().lowercase(trLoc)
            q.isBlank() || listOf(it.title, it.firmName, it.productType, it.fabric, it.description, it.firmCity, it.sections.joinToString(" "))
                .any { s -> s.lowercase(trLoc).contains(q) }
        }
        .let { list ->
            when (sort) {
                1 -> list.sortedBy { it.unitPrice }
                2 -> list.sortedByDescending { it.totalValue }
                3 -> list.sortedByDescending { it.createdAt }
                4 -> list.sortedBy { it.deadline }
                5 -> list.sortedByDescending { ratings[it.firmUid]?.average ?: 0.0 }
                else -> list.sortedByDescending { it.unitPrice }
            }
        }

    FullScreen(onDismiss) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().testTag("job_market_dialog")) {
            TopBar("İş ilanları", "Mal diktirmek isteyen firmalar", onClose = onDismiss)
            Segmented(listOf("İlanlar", "Taleplerim"), tab, { tab = it }, badges = listOf(0, myRequests.count { it.patronUnread }))
            Spacer(Modifier.height(10.dp))
            if (tab == 0) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it.take(60) },
                    placeholder = { Text("Ürün, firma, kumaş ara") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).testTag("market_search")
                )
                Spacer(Modifier.height(8.dp))
                Chips(listOf("Tümü") + MarketOptions.SECTIONS, { it == section }, { section = it }, Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(6.dp))
                Chips(listOf("Tümü") + MarketOptions.PRODUCTS, { it == product }, { product = it }, Modifier.padding(horizontal = 20.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${filtered.size} ilan", style = MaterialTheme.typography.labelLarge, color = c.textSecondary, modifier = Modifier.weight(1f))
                    var menu by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { menu = true }, modifier = Modifier.testTag("market_sort")) { Text(sortOptions[sort]) }
                        androidx.compose.material3.DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            sortOptions.forEachIndexed { i, s ->
                                androidx.compose.material3.DropdownMenuItem(text = { Text(s) }, onClick = { sort = i; menu = false })
                            }
                        }
                    }
                }
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    error?.let { e -> item { Text("Bağlantı sorunu: $e", color = c.statusAbsentFg, style = MaterialTheme.typography.bodySmall) } }
                    if (!loaded) item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.primary) } }
                    else if (filtered.isEmpty()) item {
                        EmptyHint(
                            if (listings.isEmpty()) "Şu an açık ilan yok" else "Bu filtreye uyan ilan yok",
                            "Firmalar ilan verdikçe burada en yüksek fiyattan başlayarak listelenir."
                        )
                    }
                    items(filtered, key = { it.id }) { l ->
                        ListingCard(l, ratings[l.firmUid], myRequests.firstOrNull { it.listingId == l.id }) { openListing = l }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (myRequests.isEmpty()) item { EmptyHint("Henüz talebiniz yok", "Beğendiğiniz bir ilana \"İletişime geç\" diyerek teklif verin.") }
                    items(myRequests, key = { it.id }) { r -> RequestCard(r, asFirm = false) { openRequest = r } }
                }
            }
        }
    }

    openListing?.let { l ->
        ListingDetailDialog(
            l, ratings[l.firmUid], myRequests.firstOrNull { it.listingId == l.id }, companyName, defaultPhone,
            onDismiss = { openListing = null },
            onOpenThread = { r -> openListing = null; openRequest = r }
        )
    }
    openRequest?.let { r ->
        val live = myRequests.firstOrNull { it.id == r.id } ?: r
        RequestThreadDialog(live, asFirm = false, companyName = companyName, onDismiss = { openRequest = null })
    }
}

@Composable
private fun ListingCard(l: JobListing, rating: FirmRating?, myRequest: ListingRequest?, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = c.surfaceContainer, modifier = Modifier.fillMaxWidth().testTag("market_listing_card")) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Thumb(l.thumb, 84)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(l.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(l.firmName + if (l.firmCity.isNotBlank()) " · ${l.firmCity}" else "", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    RatingLine(rating)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(mMoney(l.unitPrice), style = MaterialTheme.typography.titleLarge, color = c.textPrimary, fontWeight = FontWeight.Bold)
                    Text("parça başı", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag(l.productType)
                l.sections.forEach { Tag(it) }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${mCount(l.quantity)} adet · Toplam ${mMoney(l.totalValue)} · Teslim ${mDate(l.deadline)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f))
                if (myRequest != null) requestStatusPill(myRequest.status)
            }
        }
    }
}

@Composable
private fun ListingDetailDialog(
    l: JobListing,
    rating: FirmRating?,
    myRequest: ListingRequest?,
    companyName: String,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onOpenThread: (ListingRequest) -> Unit
) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var media by remember { mutableStateOf<List<MediaPayload>?>(null) }
    var firm by remember { mutableStateOf<FirmProfile?>(null) }
    var reviews by remember { mutableStateOf<List<FirmReview>>(emptyList()) }
    var showContact by remember { mutableStateOf(false) }
    var zoom by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(l.id) {
        media = runCatching { MarketplaceRepository.loadMedia(l.id) }.getOrDefault(emptyList())
        firm = MarketplaceRepository.loadFirm(l.firmUid)
        reviews = MarketplaceRepository.loadReviews(l.firmUid)
    }

    FullScreen(onDismiss) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().testTag("listing_detail")) {
            TopBar(l.title, l.firmName, onClose = onDismiss)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val photos = media?.filter { it.kind == "photo" }.orEmpty()
                if (media == null) {
                    Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(18.dp)).background(c.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = c.primary)
                    }
                } else if (photos.isNotEmpty()) {
                    if (photos.size == 1) {
                        val bmp = remember(photos[0].base64) { MarketplaceRepository.decodeBitmap(photos[0].base64) }
                        Box(Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(18.dp)).background(c.surfaceContainerHigh).clickable { zoom = bmp }) {
                            bmp?.let { Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                        }
                    } else Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        photos.forEach { p ->
                            val bmp = remember(p.base64) { MarketplaceRepository.decodeBitmap(p.base64) }
                            Box(Modifier.width(260.dp).height(240.dp).clip(RoundedCornerShape(18.dp)).background(c.surfaceContainerHigh).clickable { zoom = bmp }) {
                                bmp?.let { Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text("Parça fiyatı", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                        Text(mMoney(l.unitPrice), style = MaterialTheme.typography.displaySmall, color = c.textPrimary, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Toplam", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                        Text(mMoney(l.totalValue), style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                InfoCard {
                    KV("Ürün", l.productType)
                    KV("İşler", l.sections.joinToString(", "))
                    KV("Adet", mCount(l.quantity))
                    KV("Teslim", mDate(l.deadline))
                    if (l.fabric.isNotBlank()) KV("Kumaş", l.fabric)
                    if (l.sizes.isNotBlank()) KV("Bedenler", l.sizes)
                }
                if (l.description.isNotBlank()) {
                    SectionLabel("Açıklama")
                    Text(l.description, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                }
                val file = media?.firstOrNull { it.kind == "file" }
                if (file != null || l.fileLink.isNotBlank()) {
                    SectionLabel("Dosyalar")
                    file?.let { f ->
                        OutlinedButton(onClick = { openMediaFile(context, f) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Description, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                            Text(f.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (l.fileLink.isNotBlank()) {
                        OutlinedButton(onClick = { openLink(context, l.fileLink) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Link, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                            Text("Bağlantıyı aç", maxLines = 1)
                        }
                    }
                }
                SectionLabel("Firma")
                InfoCard {
                    Text(l.firmName, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                    RatingLine(rating)
                    Spacer(Modifier.height(6.dp))
                    firm?.let { f ->
                        if (f.city.isNotBlank()) KV("Şehir", f.city)
                        if (f.about.isNotBlank()) Text(f.about, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    if (myRequest?.status == RequestStatus.ACCEPTED && firm != null) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { dial(context, firm!!.phone) }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Call, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Firmayı ara")
                        }
                    }
                }
                SectionLabel("Yorumlar (${reviews.size})")
                if (reviews.isEmpty()) Text("Bu firma için henüz yorum yok.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                reviews.take(10).forEach { ReviewItem(it) }
                Spacer(Modifier.height(12.dp))
            }
            Column(Modifier.padding(20.dp)) {
                if (myRequest != null) {
                    Button(onClick = { onOpenThread(myRequest) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Görüşmeyi aç", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Button(onClick = { showContact = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(52.dp).testTag("listing_contact")) {
                        Text("İletişime geç / teklif ver", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showContact) ContactDialog(l, companyName, defaultPhone, onDismiss = { showContact = false }) {
        showContact = false
        Toast.makeText(context, "Talebiniz firmaya iletildi", Toast.LENGTH_SHORT).show()
    }
    zoom?.let { bmp ->
        Dialog(onDismissRequest = { zoom = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black).clickable { zoom = null }, contentAlignment = Alignment.Center) {
                Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ContactDialog(l: JobListing, companyName: String, defaultPhone: String, onDismiss: () -> Unit, onSent: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf(defaultPhone) }
    var offer by remember { mutableStateOf(String.format(Locale.US, "%.2f", l.unitPrice).replace('.', ',')) }
    var msg by remember { mutableStateOf("Merhaba, ilanınızla ilgileniyoruz. Atölyemiz bu işi zamanında teslim edebilir.") }
    var sending by remember { mutableStateOf(false) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text("Firmaya ulaş") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Atölye: ${companyName.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                Field("Telefonunuz", phone, { phone = it.take(20) }, type = KeyboardType.Phone)
                Field("Teklif ettiğiniz parça fiyatı (₺)", offer, { v -> val s = v.replace('.', ',').filter { it.isDigit() || it == ',' }.take(10); if (s.count { it == ',' } <= 1) offer = s }, type = KeyboardType.Decimal, numeric = true)
                Field("Mesajınız", msg, { msg = it.take(1000) }, singleLine = false, minLines = 3)
            }
        },
        confirmButton = {
            TextButton(enabled = !sending, onClick = {
                val p = parseNum(offer) ?: 0.0
                if (phone.isBlank() || p <= 0.0) { Toast.makeText(context, "Telefon ve fiyat gerekli", Toast.LENGTH_SHORT).show(); return@TextButton }
                sending = true
                scope.launch {
                    runCatching { MarketplaceRepository.sendRequest(l, companyName, phone, msg, p) }
                        .onSuccess { onSent() }
                        .onFailure { Toast.makeText(context, "Gönderilemedi: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
                    sending = false
                }
            }) { Text(if (sending) "Gönderiliyor…" else "Gönder") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !sending) { Text("Vazgeç") } }
    )
}

@Composable
private fun ReviewItem(r: FirmReview) {
    val c = LocalAppColors.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainer).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.patronName, style = MaterialTheme.typography.labelLarge, color = c.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Stars(r.stars.toDouble(), 13)
        }
        if (r.comment.isNotBlank()) Text(r.comment, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
    }
}

// =========================================================================== GÖRÜŞME (talep + sohbet)

@Composable
private fun RequestThreadDialog(r: ListingRequest, asFirm: Boolean, companyName: String = "", onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var text by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var showRate by remember { mutableStateOf(false) }
    var firmPhone by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    DisposableEffect(r.id) {
        val reg = MarketplaceRepository.listenMessages(r.id) { messages.clear(); messages.addAll(it) }
        onDispose { reg.remove() }
    }
    LaunchedEffect(r.id) {
        MarketplaceRepository.markRead(r, asFirm)
        if (!asFirm) firmPhone = MarketplaceRepository.loadFirm(r.firmUid)?.phone.orEmpty()
    }
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex) }

    FullScreen(onDismiss) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().testTag("request_thread")) {
            TopBar(if (asFirm) r.companyName.ifBlank { r.patronName } else r.firmName, r.listingTitle, onClose = onDismiss) {
                val phone = if (asFirm) r.phone else firmPhone
                if (phone.isNotBlank() && (asFirm || r.status == RequestStatus.ACCEPTED)) {
                    IconButton(onClick = { dial(context, phone) }) { Icon(Icons.Default.Call, "Ara", tint = c.primary) }
                }
            }
            InfoCard2 {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Teklif: ${mMoney(r.offerPrice)} / adet", style = MaterialTheme.typography.titleSmall, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                        Text("${mCount(r.quantity)} adet · Teslim ${mDate(r.deadline)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        if (asFirm && r.phone.isNotBlank()) Text("Tel: ${r.phone}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    requestStatusPill(r.status)
                }
                if (asFirm && r.status == RequestStatus.PENDING) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { busy = true; scope.launch { runCatching { MarketplaceRepository.rejectRequest(r) }; busy = false } },
                            enabled = !busy, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                        ) { Text("Reddet") }
                        Button(
                            onClick = {
                                busy = true
                                scope.launch {
                                    runCatching { MarketplaceRepository.acceptRequest(r) }
                                        .onSuccess { Toast.makeText(context, "Onaylandı. İş atölyenin Fason listesine eklenecek.", Toast.LENGTH_LONG).show() }
                                        .onFailure { Toast.makeText(context, "Onaylanamadı: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
                                    busy = false
                                }
                            },
                            enabled = !busy, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("request_accept")
                        ) { Text("İşi ver (onayla)") }
                    }
                }
                if (!asFirm && r.status == RequestStatus.ACCEPTED) {
                    Spacer(Modifier.height(8.dp))
                    Text("İş Fason listenize eklendi.", style = MaterialTheme.typography.bodySmall, color = c.statusPresentFg)
                    TextButton(onClick = { showRate = true }) { Text("Firmayı puanla ve yorum yaz") }
                }
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (messages.isEmpty()) item { Text("Henüz mesaj yok.", style = MaterialTheme.typography.bodySmall, color = c.textMuted, modifier = Modifier.padding(8.dp)) }
                items(messages, key = { it.id }) { m ->
                    val mine = m.senderUid == MarketplaceRepository.uid
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Column(
                            Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp))
                                .background(if (mine) c.primary else c.surfaceContainerHigh).padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(m.text, style = MaterialTheme.typography.bodyMedium, color = if (mine) androidx.compose.ui.graphics.Color.White else c.textPrimary)
                            Text(mDateTime(m.createdAt), style = MaterialTheme.typography.labelSmall, color = (if (mine) androidx.compose.ui.graphics.Color.White else c.textMuted).copy(alpha = 0.7f))
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it.take(2000) },
                    placeholder = { Text("Mesaj yazın") }, shape = RoundedCornerShape(22.dp),
                    maxLines = 4, modifier = Modifier.weight(1f).testTag("thread_input")
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        val t = text.trim(); if (t.isEmpty()) return@IconButton
                        text = ""
                        scope.launch {
                            runCatching { MarketplaceRepository.sendMessage(r, t, asFirm) }
                                .onFailure { Toast.makeText(context, "Gönderilemedi", Toast.LENGTH_SHORT).show(); text = t }
                        }
                    },
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(c.primary).testTag("thread_send")
                ) { Icon(Icons.Default.Send, "Gönder", tint = androidx.compose.ui.graphics.Color.White) }
            }
        }
    }

    if (showRate) RateFirmDialog(r.firmUid, r.firmName, companyName, onDismiss = { showRate = false })
}


@Composable
private fun InfoCard2(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { InfoCard(content) }
}

@Composable
private fun RateFirmDialog(firmUid: String, firmName: String, companyName: String, onDismiss: () -> Unit) {
    val c = LocalAppColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stars by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$firmName nasıldı?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row {
                    for (i in 1..5) {
                        IconButton(onClick = { stars = i }) {
                            Icon(if (i <= stars) Icons.Default.Star else Icons.Default.StarBorder, "$i yıldız", tint = c.accentAmber, modifier = Modifier.size(32.dp))
                        }
                    }
                }
                Field("Yorumunuz (ödeme, iletişim, düzen…)", comment, { comment = it.take(600) }, singleLine = false, minLines = 3)
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                saving = true
                scope.launch {
                    runCatching { MarketplaceRepository.saveReview(firmUid, companyName, stars, comment) }
                        .onSuccess { Toast.makeText(context, "Teşekkürler, puanınız kaydedildi", Toast.LENGTH_SHORT).show(); onDismiss() }
                        .onFailure { Toast.makeText(context, "Kaydedilemedi: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
                    saving = false
                }
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

// =========================================================================== Onaylanan işleri Fason'a aktarma

/**
 * Patron tarafında çalışır: firmanın onayladığı talepleri bulur ve her biri için [onImport]
 * çağırır (Fason listesine iş ekler), sonra talebi "aktarıldı" olarak işaretler.
 */
@Composable
fun AcceptedJobsImporter(onImport: (ListingRequest) -> Unit) {
    val done = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()
    DisposableEffect(MarketplaceRepository.uid) {
        if (MarketplaceRepository.uid.isBlank()) return@DisposableEffect onDispose { }
        val reg = MarketplaceRepository.listenRequestsForPatron({ list ->
            list.filter { it.status == RequestStatus.ACCEPTED && !it.imported && it.id !in done }.forEach { r ->
                done.add(r.id)
                onImport(r)
                scope.launch { runCatching { MarketplaceRepository.markImported(r.id) } }
            }
        }, { })
        onDispose { reg.remove() }
    }
}
