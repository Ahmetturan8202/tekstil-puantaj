package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.util.AppUpdater
import kotlinx.coroutines.launch
import java.io.File

private const val UPDATE_PREFS = "app_update_prefs"
private const val KEY_SKIPPED = "skipped_version_code"

/** Uygulama acilinca bir kez yeni surum var mi diye bakar; varsa guncelleme penceresini gosterir. */
@Composable
fun AppUpdateAutoChecker() {
    val context = LocalContext.current
    var info by remember { mutableStateOf<AppUpdater.UpdateInfo?>(null) }
    LaunchedEffect(Unit) {
        val latest = AppUpdater.fetchLatest() ?: return@LaunchedEffect
        val skipped = context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE).getInt(KEY_SKIPPED, 0)
        if (latest.isNewer && latest.versionCode != skipped) info = latest
    }
    info?.let { latest ->
        AppUpdateDialog(
            info = latest,
            onDismiss = { info = null },
            onSkip = {
                context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE).edit()
                    .putInt(KEY_SKIPPED, latest.versionCode).apply()
                info = null
            }
        )
    }
}

/** Ayarlar icin: surumu gosterir ve elle guncelleme kontrolu yapar. */
@Composable
fun AppVersionCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<AppUpdater.UpdateInfo?>(null) }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = c.primaryContainer, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SystemUpdate, null, tint = c.primary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Uygulama sürümü", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text(AppUpdater.currentVersionName, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(14.dp))
        PillButton(
            text = if (checking) "Kontrol ediliyor…" else "Güncellemeleri kontrol et",
            icon = Icons.Default.SystemUpdate,
            enabled = !checking,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                checking = true
                scope.launch {
                    val latest = AppUpdater.fetchLatest()
                    checking = false
                    when {
                        latest == null -> Toast.makeText(context, "Sunucuya ulaşılamadı. İnterneti kontrol edin.", Toast.LENGTH_LONG).show()
                        latest.isNewer -> info = latest
                        else -> Toast.makeText(context, "Uygulama güncel (${AppUpdater.currentVersionName})", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    info?.let { latest ->
        AppUpdateDialog(info = latest, onDismiss = { info = null }, onSkip = null)
    }
}

@Composable
fun AppUpdateDialog(
    info: AppUpdater.UpdateInfo,
    onDismiss: () -> Unit,
    onSkip: (() -> Unit)?
) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    val scope = rememberCoroutineScope()
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var downloaded by remember { mutableStateOf<File?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun install(file: File) {
        if (!AppUpdater.canInstallPackages(context)) {
            Toast.makeText(context, "Açılan ekranda bu uygulamaya yükleme izni verip geri dönün, sonra \"Kur\"a dokunun.", Toast.LENGTH_LONG).show()
            AppUpdater.openInstallPermissionSettings(context)
        } else {
            runCatching { AppUpdater.launchInstaller(context, file) }
                .onFailure { error = "Kurulum ekranı açılamadı." }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        icon = {
            Surface(shape = CircleShape, color = c.primary, modifier = Modifier.size(56.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SystemUpdate, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(28.dp))
                }
            }
        },
        title = { Text("Yeni sürüm hazır", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Sürüm ${info.versionName} yayında. Şu an kullandığınız: ${AppUpdater.currentVersionName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                if (info.sizeBytes > 0) {
                    Text(
                        "Boyut: ${"%.1f".format(info.sizeBytes / 1024f / 1024f)} MB · Verileriniz silinmez.",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textSecondary
                    )
                }
                if (downloading) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = c.primary,
                        trackColor = c.surfaceContainerHigh
                    )
                    Text("İndiriliyor… %${(progress * 100).toInt()}", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                }
                error?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                enabled = !downloading,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                onClick = {
                    error = null
                    val file = downloaded
                    if (file != null && file.exists()) {
                        install(file)
                    } else {
                        downloading = true
                        progress = 0f
                        scope.launch {
                            runCatching { AppUpdater.download(context, info) { progress = it } }
                                .onSuccess { f ->
                                    downloaded = f
                                    downloading = false
                                    install(f)
                                }
                                .onFailure {
                                    downloading = false
                                    error = "İndirme başarısız. İnterneti kontrol edip tekrar deneyin."
                                }
                        }
                    }
                }
            ) {
                Text(if (downloaded != null) "Kur" else "Şimdi güncelle", fontWeight = FontWeight.Bold, maxLines = 1)
            }
        },
        dismissButton = {
            Row {
                if (onSkip != null) {
                    TextButton(enabled = !downloading, onClick = onSkip) { Text("Bu sürümü atla", maxLines = 1) }
                }
                TextButton(enabled = !downloading, onClick = onDismiss) { Text("Sonra", maxLines = 1) }
            }
        }
    )
}
