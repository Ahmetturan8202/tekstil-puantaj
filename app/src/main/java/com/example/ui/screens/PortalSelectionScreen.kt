package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.ui.components.AppCard
import com.example.ui.components.InitialAvatar
import com.example.ui.theme.DialogShape
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.ui.viewmodel.AttendanceViewModel

@Composable
fun PortalSelectionScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier,
    onOpenFirmPortal: () -> Unit = {}
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current
    val authenticatedGoogleUser by viewModel.authenticatedGoogleUser.collectAsState()
    val isChecking by viewModel.isCheckingUserInFirestore.collectAsState()

    var showUnauthorizedDialog by remember { mutableStateOf(false) }
    var selectedUnauthorizedRole by remember { mutableStateOf<UserRole?>(null) }
    var unauthorizedMessage by remember { mutableStateOf<String?>(null) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }

    BackHandler {
        showExitConfirmDialog = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = appColors.background
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hesap satırı
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    InitialAvatar(
                        name = authenticatedGoogleUser?.displayName?.ifBlank { null } ?: authenticatedGoogleUser?.email ?: "G",
                        size = 44.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = authenticatedGoogleUser?.displayName?.ifBlank { "Google Kullanıcısı" } ?: "Google Hesabı",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = appColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = authenticatedGoogleUser?.email ?: "Oturum açık",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.switchGoogleAccount() },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = appColors.textPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("portal_btn_switch_account")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Çıkış", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hesap değiştir", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Hangi rolle devam edeceksiniz?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = appColors.textPrimary
                )
                Text(
                    "Her rol yalnızca kendi yetkisindeki ekranları görür. Yetkiniz bulutta doğrulanır.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textSecondary
                )
                Spacer(Modifier.height(4.dp))

                PortalCard(
                    title = "Patron",
                    badge = "Atölye sahibi",
                    description = "Personel, yoklama, maaş ve avans, fason partiler ve kasa.",
                    icon = Icons.Default.PrecisionManufacturing,
                    accentColor = appColors.primary,
                    badgeBgColor = appColors.primaryContainer,
                    testTag = "portal_btn_patron",
                    enabled = !isChecking,
                    onClick = {
                        viewModel.checkRoleAuthorizationAndProceed(UserRole.PATRON) { hasAccess, msg ->
                            if (hasAccess) {
                                Toast.makeText(context, "Patron Paneline Hoş Geldiniz!", Toast.LENGTH_SHORT).show()
                            } else {
                                selectedUnauthorizedRole = UserRole.PATRON
                                unauthorizedMessage = msg
                                showUnauthorizedDialog = true
                            }
                        }
                    }
                )

                PortalCard(
                    title = "Usta",
                    badge = "Ustabaşı / şef",
                    description = "Sadece günlük yoklama, mesai ve izin/rapor girişi.",
                    icon = Icons.Default.Engineering,
                    accentColor = appColors.onSecondaryContainer,
                    badgeBgColor = appColors.secondaryContainer,
                    testTag = "portal_btn_usta",
                    enabled = !isChecking,
                    onClick = {
                        viewModel.checkRoleAuthorizationAndProceed(UserRole.USTA) { hasAccess, msg ->
                            if (hasAccess) {
                                Toast.makeText(context, "Usta Yoklama Paneline Hoş Geldiniz!", Toast.LENGTH_SHORT).show()
                            } else {
                                selectedUnauthorizedRole = UserRole.USTA
                                unauthorizedMessage = msg
                                showUnauthorizedDialog = true
                            }
                        }
                    }
                )

                PortalCard(
                    title = "Muhasebeci",
                    badge = "Mali müşavir",
                    description = "Bağlı atölyeler, SGK puantaj dökümü, resmi bordro ve Excel.",
                    icon = Icons.Default.Calculate,
                    accentColor = appColors.onTertiaryContainer,
                    badgeBgColor = appColors.tertiaryContainer,
                    testTag = "portal_btn_muhasebeci",
                    enabled = !isChecking,
                    onClick = {
                        viewModel.checkRoleAuthorizationAndProceed(UserRole.MUHASEBECI) { hasAccess, msg ->
                            if (hasAccess) {
                                Toast.makeText(context, "Muhasebe Paneline Hoş Geldiniz!", Toast.LENGTH_SHORT).show()
                            } else {
                                selectedUnauthorizedRole = UserRole.MUHASEBECI
                                unauthorizedMessage = msg
                                showUnauthorizedDialog = true
                            }
                        }
                    }
                )

                PortalCard(
                    title = "Firma",
                    badge = "Mal diktirmek istiyorum",
                    description = "Ürününüzün fotoğrafı ve özellikleriyle ilan verin, atölyeler size teklif versin.",
                    icon = Icons.Default.Storefront,
                    accentColor = appColors.onInfoContainer,
                    badgeBgColor = appColors.infoContainer,
                    testTag = "portal_btn_firma",
                    enabled = !isChecking,
                    onClick = onOpenFirmPortal
                )

                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.Security, null, tint = appColors.textMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rol yetkileri bulutta doğrulanır", style = MaterialTheme.typography.bodySmall, color = appColors.textMuted)
                }
            }

            // Yetki kontrolü
            AnimatedVisibility(visible = isChecking, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(shape = HeroCardShape, color = appColors.surface, modifier = Modifier.padding(32.dp)) {
                        Row(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = appColors.primary, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text("Yetki kontrol ediliyor…", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = appColors.textPrimary)
                                Text("Rol ve atölye bağlantısı doğrulanıyor", style = MaterialTheme.typography.bodySmall, color = appColors.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    val unauthorizedRole = selectedUnauthorizedRole
    if (showUnauthorizedDialog && unauthorizedRole != null) {
        val role = unauthorizedRole
        AlertDialog(
            onDismissRequest = { showUnauthorizedDialog = false },
            icon = {
                Surface(
                    shape = CircleShape,
                    color = appColors.statusAbsentBg,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = appColors.statusAbsentFg,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "Yetki veya Kayıt Bulunamadı",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = unauthorizedMessage
                            ?: "Bu Google hesabı (${authenticatedGoogleUser?.email}) için '${role.title}' yetkisi veya kayıtlı bir şirket bağlantısı bulunamadı.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textPrimary
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = appColors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Eğer bu rol ile yeni bir atölye veya hesap açmak istiyorsanız aşağıdaki butona tıklayarak kayıt formuna geçebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUnauthorizedDialog = false
                        viewModel.startOnboardingForRole(role)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                    shape = PillShape,
                    modifier = Modifier.testTag("dialog_btn_create_account")
                ) {
                    Text(
                        text = "Yeni ${role.title} Oluştur",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showUnauthorizedDialog = false },
                    shape = PillShape
                ) {
                    Text(text = "Vazgeç")
                }
            },
            shape = DialogShape,
            containerColor = appColors.surface
        )
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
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
                        (context as? Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = PillShape,
                    modifier = Modifier.testTag("portal_exit_confirm_btn")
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
                    modifier = Modifier.testTag("portal_exit_cancel_btn")
                ) {
                    Text(text = "İptal")
                }
            },
            shape = DialogShape,
            containerColor = appColors.surface,
            modifier = Modifier.testTag("portal_exit_confirm_dialog")
        )
    }
}

@Composable
private fun PortalCard(
    title: String,
    badge: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    badgeBgColor: Color,
    testTag: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    AppCard(
        onClick = if (enabled) onClick else null,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(20.dp), color = badgeBgColor, modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = appColors.textPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = appColors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = appColors.textSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = appColors.textSecondary, modifier = Modifier.size(20.dp))
        }
    }
}