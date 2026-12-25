package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.billing.BillingManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserAccountEntity
import com.example.ui.components.AppCard
import com.example.ui.components.InfoStrip
import com.example.ui.components.InitialAvatar
import com.example.ui.components.SectionHeader
import androidx.compose.material3.TextButton
import com.example.ui.components.EArchiveInvoiceDialog
import com.example.ui.components.PaymentSuccessDialog
import com.example.ui.components.ReferralDialog
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentBorder
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.InvoiceSummary
import com.example.util.TrialManager

@Composable
fun SubscriptionPaywallScreen(
    viewModel: AttendanceViewModel,
    userAccount: UserAccountEntity?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val transactions by viewModel.paymentTransactions.collectAsStateWithLifecycle()
    val billingStatusMessage by viewModel.billingManager.billingStatusMessage.collectAsStateWithLifecycle()
    val trialManager = remember { TrialManager() }

    // Selected Plan (Default: 1 Month 2.000 TL)
    var selectedPlan by remember { mutableStateOf(TrialManager.AVAILABLE_PLANS[0]) }
    var isProcessingPayment by remember { mutableStateOf(false) }

    // Dialog state
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showReferralDialog by remember { mutableStateOf(false) }
    var lastActivatedAccount by remember { mutableStateOf<UserAccountEntity?>(null) }
    var selectedInvoiceForView by remember { mutableStateOf<InvoiceSummary?>(null) }

    val benefits = listOf(
        "Sınırsız Personel ve Departman Ekleme",
        "Otomatik Yoklama & Gecikme Kesinti Algoritması",
        "Aylık Puantaj, Avans, Ek Mesai & Bordro Hesaplama",
        "Haftalık Gün Dağılımı ve Pik Devamsızlık Analizi",
        "Fason Üretim Koli, Parça & Kâr/Zarar Takibi",
        "Excel / CSV Dışa Aktarma ve Raporlama",
        "Google Hesabınızla 7/24 Güvenli Bulut Erişimi"
    )

    val c = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .testTag("subscription_paywall_screen")
    ) {
        // Üst blok
        Column(
            Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.heroSurface, c.heroSurfaceEnd)), RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(name = userAccount?.displayName?.takeIf { it.isNotBlank() } ?: "A", size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        userAccount?.displayName?.takeIf { it.isNotBlank() } ?: "—",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.onHeroSurface
                    )
                    Text(
                        userAccount?.email?.takeIf { it.isNotBlank() } ?: "—",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onHeroMuted
                    )
                }
                TextButton(onClick = { viewModel.logout() }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = c.onHeroMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Çıkış", color = c.onHeroMuted)
                }
            }
            Spacer(Modifier.height(24.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = c.statusAbsentBg) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WarningAmber, null, tint = c.statusAbsentFg, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Deneme süresi doldu", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = c.statusAbsentFg)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Kayıtlarınız güvende. Devam etmek için bir paket seçin.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = c.onHeroSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Personel, yoklama ve maaş kayıtlarınıza kesintisiz erişim için Google Play aboneliği başlatın.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.onHeroMuted
            )
        }

        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(title = "Paketler")
            TrialManager.AVAILABLE_PLANS.forEach { plan ->
                val isSelected = selectedPlan.id == plan.id
                Surface(
                    onClick = { selectedPlan = plan },
                    shape = RoundedCornerShape(24.dp),
                    color = if (isSelected) c.primaryContainer else c.surface,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) c.primary else c.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) c.primary else Color.Transparent,
                            border = BorderStroke(1.5.dp, if (isSelected) c.primary else c.outline),
                            modifier = Modifier.size(22.dp)
                        ) {
                            if (isSelected) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(plan.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                if (plan.badgeLabel != null) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(shape = RoundedCornerShape(10.dp), color = c.secondaryContainer) {
                                        Text(
                                            plan.badgeLabel,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = c.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                            Text(plan.description, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(TrialManager.formatPrice(plan.totalPrice), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                            Text("ayda ${TrialManager.formatPrice(plan.monthlyEquivalent)}", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                        }
                    }
                }
            }

            // Satın alma
            if (isProcessingPayment) {
                Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = c.primary, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Google Play ile bağlanılıyor…", style = MaterialTheme.typography.bodyMedium, color = c.primary)
                }
            } else {
                Button(
                    onClick = {
                        try {
                            val activity = context as? Activity
                            val productId = when (selectedPlan.durationMonths) {
                                1 -> BillingManager.PRODUCT_MONTHLY
                                3 -> BillingManager.PRODUCT_QUARTERLY
                                else -> BillingManager.PRODUCT_ANNUAL
                            }
                            if (activity != null) {
                                viewModel.billingManager.launchBillingFlow(activity = activity, productId = productId)
                            } else {
                                Toast.makeText(context, "Activity referansı bulunamadı. Lütfen işlemi ana ekrandan tekrarlayın.", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Throwable) {
                            Toast.makeText(context, "Ödeme akışı başlatılamadı: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("pay_and_subscribe_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Abone ol · ${TrialManager.formatPrice(selectedPlan.totalPrice)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            billingStatusMessage?.let { statusMsg ->
                val ok = statusMsg.contains("Başarılı") || statusMsg.contains("OK")
                InfoStrip(
                    text = statusMsg,
                    icon = if (ok) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                    fg = if (ok) c.statusPresentFg else c.statusAbsentFg,
                    bg = if (ok) c.statusPresentBg else c.statusAbsentBg
                )
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Security, null, tint = c.textMuted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Google Play ile güvenli ödeme · istediğiniz zaman iptal",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }

            // Dahil olanlar
            AppCard(Modifier.fillMaxWidth()) {
                Text("Tüm paketlerde", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Spacer(Modifier.height(8.dp))
                benefits.forEach { benefit ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = c.statusPresentFg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(benefit, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                    }
                }
            }

            // Davet kampanyası
            AppCard(Modifier.fillMaxWidth(), containerColor = c.secondaryContainer, border = null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard, null, tint = c.onSecondaryContainer, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Ödemeden devam edin", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onSecondaryContainer)
                        Text(
                            "10 atölye veya meslektaşınızı davet edin, 3 aylık tam sürüm (6.000 TL) ücretsiz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSecondaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showReferralDialog = true },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, c.onSecondaryContainer.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Davet kodunu gör ve paylaş", color = c.onSecondaryContainer, fontWeight = FontWeight.Bold)
                }
            }

            // Yönetici: işlem geçmişi ve test araçları
            val isOwnerUser = viewModel.isSuperAdminUser()
            if (isOwnerUser) {
                if (transactions.isNotEmpty()) {
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Receipt, null, tint = c.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Google Play işlem geçmişi (${transactions.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                        transactions.take(5).forEach { txn ->
                            Surface(
                                onClick = {
                                    userAccount?.let { acc ->
                                        selectedInvoiceForView = trialManager.generateInvoiceSummary(
                                            userAccount = acc,
                                            amount = txn.amount,
                                            months = txn.months,
                                            invoiceNoOverride = txn.invoiceNumber
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = c.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(txn.invoiceNumber, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                        Text("${txn.formattedDate} · ${txn.planName}", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                                    }
                                    Text(TrialManager.formatPrice(txn.amount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = c.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Default.Download, contentDescription = "Fatura Görüntüle", tint = c.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                AppCard(Modifier.fillMaxWidth(), containerColor = c.surfaceContainerLow) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BugReport, null, tint = c.textSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Test ve geliştirici kontrolleri", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.textSecondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewModel.resetTrialTo40Days()
                                Toast.makeText(context, "40 Günlük Deneme Süresi Sıfırlandı & Yeniden Başlatıldı!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("40 gün deneme", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                viewModel.activateMonthlySubscription(
                                    months = 1,
                                    amount = 2000.0,
                                    paymentMethod = "Hızlı Test Onayı",
                                    companyName = userAccount?.companyName,
                                    taxOffice = userAccount?.taxOffice,
                                    taxNumber = userAccount?.taxNumber,
                                    billingAddress = userAccount?.billingAddress,
                                    onComplete = { updated ->
                                        lastActivatedAccount = updated
                                        showSuccessDialog = true
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = c.statusPresentFg),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("1 ay lisans", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    // Success Celebration Modal
    val activatedAccount = lastActivatedAccount
    if (showSuccessDialog && activatedAccount != null) {
        PaymentSuccessDialog(
            userAccount = activatedAccount,
            plan = selectedPlan,
            onDismiss = { showSuccessDialog = false },
            onViewInvoice = {
                val inv = trialManager.generateInvoiceSummary(
                    userAccount = activatedAccount,
                    amount = selectedPlan.totalPrice,
                    months = selectedPlan.durationMonths
                )
                selectedInvoiceForView = inv
            }
        )
    }

    // Invoice View Dialog
    selectedInvoiceForView?.let { invoice ->
        EArchiveInvoiceDialog(
            invoice = invoice,
            onDismiss = { selectedInvoiceForView = null }
        )
    }

    if (showReferralDialog) {
        ReferralDialog(
            viewModel = viewModel,
            onDismiss = { showReferralDialog = false }
        )
    }
}