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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryContainerSleek.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("subscription_paywall_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Expired Trial Warning Badge
            Surface(
                shape = MaterialTheme.shapes.large,
                color = StatusAbsentBg,
                border = BorderStroke(1.5.dp, StatusAbsentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StatusAbsentFg,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "40 Günlük Ücretsiz Deneme Süreniz Doldu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusAbsentFg
                        )
                        Text(
                            text = "Personel kayıtlarınıza ve yoklama raporlarınıza kesintisiz erişim sağlamak için Google Play aboneliğinizi başlatın.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp,
                            color = TextPrimarySleek
                        )
                    }
                }
            }

            // User Profile Row
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SurfaceVariantSleek,
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimarySleek,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (userAccount?.displayName?.take(1) ?: "A").uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = userAccount?.displayName?.takeIf { it.isNotBlank() } ?: "—",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = userAccount?.email?.takeIf { it.isNotBlank() } ?: "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondarySleek
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Çıkış Yap", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Interactive Plan Selection Cards
            Text(
                text = "Abonelik Paketinizi Seçin",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimarySleek,
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TrialManager.AVAILABLE_PLANS.forEach { plan ->
                    val isSelected = selectedPlan.id == plan.id
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryContainerSleek.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PrimarySleek else OutlineSleek.copy(alpha = 0.5f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPlan = plan }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimarySleek
                                    )
                                    if (plan.badgeLabel != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (plan.durationMonths == 12) LocalAppColors.current.statusPresentFg else LocalAppColors.current.goldBadgeFg
                                        ) {
                                            Text(
                                                text = plan.badgeLabel,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = plan.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondarySleek,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = "Ayda ${TrialManager.formatPrice(plan.monthlyEquivalent)} (Google Play ile)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimarySleek
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = TrialManager.formatPrice(plan.totalPrice),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimarySleek
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) PrimarySleek else Color.Transparent,
                                    border = BorderStroke(1.5.dp, if (isSelected) PrimarySleek else OutlineSleek),
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    if (isSelected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 🎁 10 KİŞİ DAVET ET = 3 AY ÜCRETSİZ KAMPANYASI
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusLeaveBg),
                border = BorderStroke(1.5.dp, LocalAppColors.current.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = LocalAppColors.current.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.accentAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "🎁 Ödeme Yapmak İstemiyor Musunuz?",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.onPrimaryContainer
                            )
                            Text(
                                "10 Atölye veya meslektaşınızı davet edin, 3 Aylık Tam Sürüm Lisansı (6.000 TL) ücretsiz kazanın!",
                                fontSize = 11.5.sp,
                                color = LocalAppColors.current.statusLeaveFg,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Button(
                        onClick = { showReferralDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Davet Kodunu Gör & Paylaş >", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Benefits Checklist Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tüm Paketlerde Dahil Özellikler",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )

                    benefits.forEach { benefit ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = LocalAppColors.current.statusPresentFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = benefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimarySleek,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Google Play Billing Info & Action Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Google Play Security & Account Information Banner
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = PrimaryContainerSleek.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Google Play Güvenli Faturalandırma",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryContainerSleek
                                )
                            }
                            Text(
                                text = "Aboneliğiniz Google Hesabınız üzerinden güvenle yönetilir. Faturanız doğrudan Google Play tarafından e-posta adresinize gönderilir ve istediğiniz zaman Google Play Abonelikler menüsünden yönetebilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimarySleek,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Google Play Subscription Button
                    if (isProcessingPayment) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = PrimarySleek, modifier = Modifier.size(30.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Google Play ile bağlanılıyor...", style = MaterialTheme.typography.bodyMedium, color = PrimarySleek)
                        }
                    } else {
                        val playButtonText = when (selectedPlan.durationMonths) {
                            1 -> "Google Play ile Abone Ol (2.000 TL)"
                            3 -> "Google Play ile Abone Ol (5.400 TL)"
                            else -> "Google Play ile Abone Ol (18.000 TL)"
                        }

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
                                        viewModel.billingManager.launchBillingFlow(
                                            activity = activity,
                                            productId = productId
                                        )
                                    } else {
                                        Toast.makeText(context, "Activity referansı bulunamadı. Lütfen işlemi ana ekrandan tekrarlayın.", Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Throwable) {
                                    val err = "Ödeme akışı başlatılamadı: ${e.message}"
                                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("pay_and_subscribe_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = playButtonText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        billingStatusMessage?.let { statusMsg ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (statusMsg.contains("Başarılı") || statusMsg.contains("OK")) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusAbsentBg
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (statusMsg.contains("Başarılı") || statusMsg.contains("OK")) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusAbsentBorder
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (statusMsg.contains("Başarılı") || statusMsg.contains("OK")) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = if (statusMsg.contains("Başarılı") || statusMsg.contains("OK")) LocalAppColors.current.tertiary else LocalAppColors.current.statusAbsentFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = statusMsg,
                                        fontSize = 11.5.sp,
                                        color = if (statusMsg.contains("Başarılı") || statusMsg.contains("OK")) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusAbsentFg,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Past Invoices & Developer Testing Section (Only visible for verified super admin)
            val isOwnerUser = viewModel.isSuperAdminUser()
            if (isOwnerUser) {
                if (transactions.isNotEmpty()) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Receipt, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Google Play İşlem Geçmişi (${transactions.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                            }

                            transactions.take(5).forEach { txn ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = SurfaceVariantSleek,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            userAccount?.let { acc ->
                                                selectedInvoiceForView = trialManager.generateInvoiceSummary(
                                                    userAccount = acc,
                                                    amount = txn.amount,
                                                    months = txn.months,
                                                    invoiceNoOverride = txn.invoiceNumber
                                                )
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(txn.invoiceNumber, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                                            Text("${txn.formattedDate} • ${txn.planName}", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(TrialManager.formatPrice(txn.amount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PrimarySleek)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Default.Download, contentDescription = "Fatura Görüntüle", tint = TextSecondarySleek, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Developer & Testing Tools
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantSleek),
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BugReport, contentDescription = null, tint = TextSecondarySleek, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test & Geliştirici Kontrolleri", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextSecondarySleek)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.resetTrialTo40Days()
                                    Toast.makeText(context, "40 Günlük Deneme Süresi Sıfırlandı & Yeniden Başlatıldı!", Toast.LENGTH_SHORT).show()
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("40 Gün Deneme Başlat", fontSize = 11.sp)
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
                                colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.statusPresentFg),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("1 Aylık Lisans Aktif Et", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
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
