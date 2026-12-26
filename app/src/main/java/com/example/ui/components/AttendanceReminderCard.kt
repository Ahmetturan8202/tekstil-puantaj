package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.CardShape
import com.example.ui.theme.LocalAppColors
import com.example.worker.AttendanceReminderWorker

/** Ayarlar: her sabah yoklama alınmadıysa bildirim gönderen hatırlatma. */
@Composable
fun AttendanceReminderCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    var enabled by remember { mutableStateOf(AttendanceReminderWorker.isEnabled(context)) }
    var hour by remember { mutableIntStateOf(AttendanceReminderWorker.hour(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun apply(newEnabled: Boolean, newHour: Int) {
        enabled = newEnabled
        hour = newHour
        AttendanceReminderWorker.save(context, newEnabled, newHour)
        if (newEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    AppCard(
        shape = CardShape,
        containerColor = c.surfaceContainerLow,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth().testTag("settings_attendance_reminder_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = CircleShape, color = c.secondaryContainer, modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.NotificationsActive, null, tint = c.onSecondaryContainer, modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Yoklama hatırlatması", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text(
                    if (enabled) "Yoklama alınmadıysa her gün saat ${"%02d".format(hour)}:00'da bildirim gelir (Pazar hariç)"
                    else "Kapalı",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            }
            Switch(checked = enabled, onCheckedChange = { apply(it, hour) }, modifier = Modifier.testTag("settings_reminder_switch"))
        }
        if (enabled) {
            Spacer(Modifier.height(12.dp))
            Text("Hatırlatma saati", style = MaterialTheme.typography.labelLarge, color = c.textPrimary)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(8, 9, 10, 11, 12, 14).forEach { h ->
                    FilterChip(
                        selected = hour == h,
                        onClick = { apply(true, h) },
                        label = { Text("%02d:00".format(h), style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.primaryContainer,
                            selectedLabelColor = c.onPrimaryContainer
                        )
                    )
                }
            }
        }
    }
}
