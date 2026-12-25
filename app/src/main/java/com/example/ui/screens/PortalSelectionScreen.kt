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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Calculate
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
import com.example.ui.theme.DialogShape
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.ui.viewmodel.AttendanceViewModel

@Composable
fun PortalSelectionScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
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
            // Denim -> Coral Soft Aura Gradient Backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                appColors.primary.copy(alpha = if (appColors.isDark) 0.28f else 0.16f),
                                appColors.secondary.copy(alpha = if (appColors.isDark) 0.16f else 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Account Pill Card
                AppCard(
                    shape = HeroCardShape,
                    containerColor = appColors.surfaceContainerHigh,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val initial = authenticatedGoogleUser?.displayName?.take(1)?.uppercase()
                            ?: authenticatedGoogleUser?.email?.take(1)?.uppercase()
                            ?: "G"
                        Surface(
                            shape = CircleShape,
                            color = appColors.primary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initial,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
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

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { viewModel.switchGoogleAccount() },
                            shape = PillShape,
                            border = BorderStroke(1.dp, appColors.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = appColors.textPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("portal_btn_switch_account")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Çıkış",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Çıkış",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Portal Selection Main Title
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = PillShape,
                        color = appColors.primaryContainer,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = appColors.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "GÜVENLİ ANA KAPI",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = appColors.onPrimaryContainer,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Text(
                        text = "Giriş Yapılacak Portalı Seçin",
                        style = MaterialTheme.typography.headlineLarge,
                        color = appColors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Lütfen erişmek istediğiniz rolü seçin. Firestore üzerinden yetkiniz doğrulanacak ve ilgili panele yönlendirileceksiniz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = appColors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                // 1- PATRON GİRİŞİ
                PortalCard(
                    title = "1- Patron Girişi",
                    badge = "Atölye Sahibi & Yönetim",
                    description = "Tüm atölye operasyonu, personel, puantaj, maaş & avans icmali, fason parti ve kasa takibi.",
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

                // 2- USTA GİRİŞİ
                PortalCard(
                    title = "2- Usta Girişi",
                    badge = "Yetkili Ustabaşı / Şef",
                    description = "Sadece günlük personel yoklaması, mesai saatleri ve eksik gün (izin/rapor) girişi.",
                    icon = Icons.Default.Engineering,
                    accentColor = appColors.secondary,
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

                // 3- MUHASEBECİ GİRİŞİ
                PortalCard(
                    title = "3- Muhasebeci Girişi",
                    badge = "Mali Müşavir / Muhasebe",
                    description = "Müşavir paneli, bağlı atölyeler, aylık SGK puantaj dökümleri, resmi bordro ve Excel çıktısı.",
                    icon = Icons.Default.Calculate,
                    accentColor = appColors.tertiary,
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Çoklu yetki sistemi: Her rol kendi veri alanını ve yetkilerini kullanır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = appColors.textMuted,
                    textAlign = TextAlign.Center
                )
            }

            // Checking Progress Overlay
            AnimatedVisibility(
                visible = isChecking,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(appColors.textPrimary.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = HeroCardShape,
                        color = appColors.surface,
                        shadowElevation = 10.dp,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = appColors.primary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Firestore Yetki Kontrolü...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "Kullanıcı rolü ve atölye bağlantısı doğrulanıyor, lütfen bekleyin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = appColors.textSecondary,
                                textAlign = TextAlign.Center
                            )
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
        shape = HeroCardShape,
        containerColor = appColors.surfaceContainerLow,
        onClick = if (enabled) onClick else null,
        contentPadding = PaddingValues(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = badgeBgColor,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = appColors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = PillShape,
                    color = badgeBgColor
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = badgeBgColor,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = appColors.textSecondary
        )
    }
}
