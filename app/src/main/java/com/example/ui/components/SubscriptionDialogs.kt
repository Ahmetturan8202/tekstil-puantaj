package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import com.example.ui.theme.LocalAppColors

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.billing.BillingManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SubscriptionPlan
import com.example.data.model.UserAccountEntity
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeBorder
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.InvoiceSummary
import com.example.util.TrialManager
import kotlinx.coroutines.delay

/**
 * Top banner displayed at the top of main screens showing license / trial status
 */
@Composable
fun SubscriptionTopBanner(
    userAccount: UserAccountEntity?,
    onOpenDetails: () -> Unit,
    onPurchaseClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (userAccount == null) return

    val now = System.currentTimeMillis()
    val isSubscribed = userAccount.isSubscriptionValid(now)
    val remainingTrialDays = userAccount.getRemainingTrialDays(now)
    val remainingSubDays = userAccount.getRemainingSubscriptionDays(now)

    Surface(
        color = if (isSubscribed) StatusPresentBg else GoldBadgeBg,
        border = BorderStroke(1.dp, if (isSubscribed) StatusPresentBorder else GoldBadgeBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (!isSubscribed && onPurchaseClick != null) {
                    onPurchaseClick()
                } else {
                    onOpenDetails()
                }
            }
            .testTag("subscription_top_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isSubscribed) Icons.Default.WorkspacePremium else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (isSubscribed) StatusPresentFg else GoldBadgeFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isSubscribed) {
                            "Aylık Lisans Aktif (2.000 TL/Ay)"
                        } else {
                            "40 Günlük Ücretsiz Deneme Sürümü"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSubscribed) StatusPresentFg else GoldBadgeFg
                    )
                    Text(
                        text = if (isSubscribed) {
                            "Kalan Süre: $remainingSubDays Gün • ${userAccount.email}"
                        } else {
                            "Kalan Süre: $remainingTrialDays Gün • ${userAccount.email}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = if (isSubscribed) LocalAppColors.current.statusPresentFg else LocalAppColors.current.goldBadgeFg
                    )
                }
            }

            Surface(
                onClick = {
                    if (!isSubscribed && onPurchaseClick != null) {
                        onPurchaseClick()
                    } else {
                        onOpenDetails()
                    }
                },
                shape = MaterialTheme.shapes.extraSmall,
                color = if (isSubscribed) StatusPresentFg else LocalAppColors.current.tertiary,
                modifier = Modifier.padding(start = 8.dp).testTag("subscription_banner_action_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isSubscribed) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isSubscribed) "Yönet" else "Satın Al / Tam Sürüme Geç",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

/**
 * Google Play In-App Subscription Management Dialog
 */
@Composable
fun SubscriptionManagementDialog(
    userAccount: UserAccountEntity?,
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedPackage by remember { mutableIntStateOf(1) } // 1, 3 veya 12
    val transactions by viewModel.paymentTransactions.collectAsStateWithLifecycle()
    val appliedPromo by viewModel.appliedPromoCode.collectAsStateWithLifecycle()
    val billingStatusMessage by viewModel.billingManager.billingStatusMessage.collectAsStateWithLifecycle()

    var promoCodeInput by remember { mutableStateOf("") }
    var promoErrorMessage by remember { mutableStateOf<String?>(null) }

    val isSuperAdmin = viewModel.isSuperAdminUser()

    val now = System.currentTimeMillis()
    val isSubscribed = userAccount?.isSubscriptionValid(now) == true
    val remainingSubDays = userAccount?.getRemainingSubscriptionDays(now) ?: 0
    val remainingTrialDays = userAccount?.getRemainingTrialDays(now) ?: 0

    // Dynamic price calculations
    val basePrice1Month = 2000.0
    val basePrice3Months = 5400.0
    val basePrice12Months = 18000.0

    val finalPrice1Month = appliedPromo?.calculateDiscountedPrice(basePrice1Month) ?: basePrice1Month
    val finalPrice3Months = appliedPromo?.calculateDiscountedPrice(basePrice3Months) ?: basePrice3Months
    val finalPrice12Months = appliedPromo?.calculateDiscountedPrice(basePrice12Months) ?: basePrice12Months
    var showReferralDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.92f)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                shape = RoundedCornerShape(24.dp),
                color = LocalAppColors.current.surfaceContainerLow
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // BAŞLIK
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(LocalAppColors.current.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Hesap & Lisans Yönetimi", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Google Play Faturalandırma", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 10.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // SÜPER YÖNETİCİ BANNERI (SADECE turanahmet8202@gmail.com ise görünür)
                    if (isSuperAdmin) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.bannerSurface),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.WorkspacePremium,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.bannerAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            "👑 Süper Yönetici Yetkisi",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            "Atölye listesi ve indirim kodu üretici",
                                            color = LocalAppColors.current.textMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        onDismiss()
                                        viewModel.setTab(AppNavTab.ADMIN_PANEL)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                    shape = MaterialTheme.shapes.extraSmall,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Panele Git >", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // PROFİL KARTI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.primaryContainer),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(LocalAppColors.current.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val initial = (userAccount?.displayName?.takeIf { it.isNotBlank() }?.take(1) ?: "A").uppercase()
                                Text(initial, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    userAccount?.displayName?.takeIf { it.isNotBlank() } ?: "—",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    userAccount?.email?.takeIf { it.isNotBlank() } ?: "—",
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LocalAppColors.current.primary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        "Google Hesabı ile Doğrulandı",
                                        fontSize = 11.sp,
                                        color = LocalAppColors.current.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // LİSANS DURUMU
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSubscribed) LocalAppColors.current.statusPresentBg else LocalAppColors.current.goldBadgeBg
                        ),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(
                            1.dp,
                            if (isSubscribed) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.accentAmber
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (isSubscribed) LocalAppColors.current.statusPresentFg else LocalAppColors.current.accentAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSubscribed) "Aylık Lisans (2.000 TL/Ay)" else "40 Günlük Ücretsiz Deneme Sürümü",
                                    color = if (isSubscribed) LocalAppColors.current.statusPresentFg else LocalAppColors.current.accentAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isSubscribed) {
                                    "Kalan Abonelik Süresi: $remainingSubDays Gün • Google Play Otomatik Yenileme"
                                } else {
                                    "Kalan Deneme Süresi: $remainingTrialDays Gün (40 Günden) • Kredi kartı gerekmez."
                                },
                                color = if (isSubscribed) LocalAppColors.current.statusPresentFg else LocalAppColors.current.goldBadgeFg,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // PAKET ÖZELLİKLERİ LİSTESİ
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, LocalAppColors.current.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Tüm Abonelik Paketlerinde Dahil:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = LocalAppColors.current.primary
                            )
                            FeatureItem("Sınırsız Personel & Çoklu Vardiya Yönetimi")
                            FeatureItem("Günlük Giriş-Çıkış, Mola & Mesai Takibi")
                            FeatureItem("Aylık Otomatik Puantaj & Bordro Hesaplama")
                            FeatureItem("Fason Üretim Koli, Parça & Kâr/Zarar Analizi")
                            FeatureItem("Google Cloud Otomatik Güvenli Yedekleme")
                            FeatureItem("Excel & PDF Bordro/Rapor Dışa Aktarma")
                        }
                    }

                    // İNDİRİM KODU (OPSİYONEL) ALANI
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (appliedPromo != null) LocalAppColors.current.statusPresentBg else Color.White
                        ),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            1.dp,
                            if (appliedPromo != null) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.ConfirmationNumber,
                                        contentDescription = null,
                                        tint = if (appliedPromo != null) LocalAppColors.current.tertiary else LocalAppColors.current.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "İndirim Kodu (Opsiyonel)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (appliedPromo != null) LocalAppColors.current.statusPresentFg else LocalAppColors.current.textPrimary
                                    )
                                }

                                if (appliedPromo != null) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = LocalAppColors.current.tertiary
                                    ) {
                                        Text(
                                            "UYGULANDI",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            val activePromo = appliedPromo
                            if (activePromo != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "✓ '${activePromo.code}' Kodu ile ${activePromo.getFormattedDiscountLabel()} Tanımlandı!",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocalAppColors.current.statusPresentFg
                                        )
                                        Text(
                                            "Aşağıdaki tüm paket fiyatlarına indirim yansıtılmıştır.",
                                            fontSize = 11.sp,
                                            color = LocalAppColors.current.statusPresentFg
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.clearAppliedPromoCode()
                                            promoCodeInput = ""
                                            promoErrorMessage = null
                                            Toast.makeText(context, "İndirim kodu kaldırıldı.", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Kaldır", tint = LocalAppColors.current.statusAbsentFg, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = promoCodeInput,
                                        onValueChange = {
                                            promoCodeInput = it.uppercase().replace(" ", "")
                                            promoErrorMessage = null
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("discount_code_input"),
                                        placeholder = { Text("Örn: YENIMUSTERI50", fontSize = 12.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                        shape = MaterialTheme.shapes.small,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = LocalAppColors.current.surfaceContainerLow,
                                            unfocusedContainerColor = LocalAppColors.current.surfaceContainerLow
                                        )
                                    )

                                    Button(
                                        onClick = {
                                            if (promoCodeInput.isBlank()) {
                                                promoErrorMessage = "Lütfen bir indirim kodu girin!"
                                                return@Button
                                            }
                                            viewModel.applyPromoCode(promoCodeInput) { result ->
                                                if (result.isValid && result.promoCode != null) {
                                                    promoErrorMessage = null
                                                    Toast.makeText(
                                                        context,
                                                        "Tebrikler! ${result.promoCode.getFormattedDiscountLabel()} uygulandı.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    promoErrorMessage = result.errorMessage
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("apply_promo_button")
                                    ) {
                                        Text("Uygula", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }

                                promoErrorMessage?.let { errText ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = errText,
                                        fontSize = 11.5.sp,
                                        color = LocalAppColors.current.statusAbsentFg,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // 🎁 10 KİŞİ DAVET ET = 3 AY ÜCRETSİZ KAMPANYA BANNERI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.statusLeaveBg),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.5.dp, LocalAppColors.current.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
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
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "10 Atölye Davet Et, 3 Ay Bedava!",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LocalAppColors.current.onPrimaryContainer
                                    )
                                    Text(
                                        "6.000 TL değerinde 3 aylık lisans hediye",
                                        fontSize = 11.sp,
                                        color = LocalAppColors.current.primary
                                    )
                                }
                            }

                            Button(
                                onClick = { showReferralDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                shape = MaterialTheme.shapes.extraSmall,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("Davet Et >", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // ABONELİK PAKETİ SEÇİM BAŞLIĞI
                    Text(
                        "Abonelik Paketi Seçin",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // 1 AYLIK STANDART PLAN
                    val currentPromo = appliedPromo
                    SubscriptionPackageItem(
                        months = 1,
                        title = "1 Aylık Standart Plan",
                        price = if (currentPromo != null) "Ayda ${TrialManager.formatPrice(finalPrice1Month)} • Toplam ${TrialManager.formatPrice(finalPrice1Month)}"
                        else "Ayda 2.000 TL • Toplam 2.000 TL",
                        originalPriceForStrike = if (currentPromo != null) "2.000 TL" else null,
                        badge = currentPromo?.getFormattedDiscountLabel(),
                        badgeColor = LocalAppColors.current.tertiary,
                        isSelected = selectedPackage == 1,
                        onClick = { selectedPackage = 1 }
                    )

                    // 3 AYLIK AVANTAJ PAKETİ (%10 İndirim - Kahverengi/Bronz Rozet)
                    SubscriptionPackageItem(
                        months = 3,
                        title = "3 Aylık Avantaj Paketi",
                        price = if (currentPromo != null) "Ayda ${TrialManager.formatPrice(finalPrice3Months / 3)} • Toplam ${TrialManager.formatPrice(finalPrice3Months)}"
                        else "Ayda 1.800 TL • Toplam 5.400 TL",
                        originalPriceForStrike = if (currentPromo != null) "5.400 TL" else null,
                        badge = if (currentPromo != null) "${currentPromo.getFormattedDiscountLabel()} + %10 AVANTAJ" else "%10 İNDİRİM • EN ÇOK TERCİH EDİLEN",
                        badgeColor = if (currentPromo != null) LocalAppColors.current.tertiary else LocalAppColors.current.goldBadgeFg,
                        isSelected = selectedPackage == 3,
                        onClick = { selectedPackage = 3 }
                    )

                    // 12 AYLIK YILLIK KURUMSAL (%25 İndirim - Yeşil Rozet)
                    SubscriptionPackageItem(
                        months = 12,
                        title = "12 Aylık Yıllık Kurumsal",
                        price = if (currentPromo != null) "Ayda ${TrialManager.formatPrice(finalPrice12Months / 12)} • Toplam ${TrialManager.formatPrice(finalPrice12Months)}"
                        else "Ayda 1.500 TL • Toplam 18.000 TL",
                        originalPriceForStrike = if (currentPromo != null) "18.000 TL" else null,
                        badge = if (currentPromo != null) "${currentPromo.getFormattedDiscountLabel()} + %25 KURUMSAL" else "%25 İNDİRİM • EN AVANTAJLI",
                        badgeColor = LocalAppColors.current.statusPresentFg,
                        isSelected = selectedPackage == 12,
                        onClick = { selectedPackage = 12 }
                    )

                    // GOOGLE PLAY ABONE OL BUTONU (DİNAMİK FİYATLANDIRILMIŞ)
                    val (activeMonths, activeAmount, activePlanName) = when (selectedPackage) {
                        1 -> Triple(1, finalPrice1Month, "1 Aylık Standart Plan")
                        3 -> Triple(3, finalPrice3Months, "3 Aylık Avantaj Paketi")
                        else -> Triple(12, finalPrice12Months, "12 Aylık Yıllık Kurumsal")
                    }

                    Button(
                        onClick = {
                            try {
                                val activity = context as? Activity
                                val productId = when (activeMonths) {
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
                                    Toast.makeText(
                                        context,
                                        "Activity referansı bulunamadı, Google Play penceresi açılamıyor.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } catch (e: Throwable) {
                                val err = "Google Play ödeme akışı başlatılamadı: ${e.message}"
                                Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_play_subscribe_button")
                    ) {
                        Icon(
                            Icons.Default.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Google Play ile Abone Ol (${TrialManager.formatPrice(activeAmount)})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    billingStatusMessage?.let { statusMsg ->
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

                    Text(
                        text = "🔒 Google Play Güvenli Ödeme Altyapısı ile korunmaktadır. Faturanız Google Hesabınıza gönderilir.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // GEÇMİŞ GOOGLE PLAY FATURALARI & İŞLEMLER (Sadece doğrulanmış süper admin hesabında görünür)
                    val isOwnerUser = viewModel.isSuperAdminUser()
                    if (isOwnerUser) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        val txnCount = transactions.size
                        Text(
                            "Geçmiş Google Play İşlemleri ($txnCount)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        if (transactions.isEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.primaryContainer),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, tint = LocalAppColors.current.primary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("GPA.3392-4820-1920", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Google Play Deneme Kaydı • 40 Günlük Lisans", fontSize = 12.sp, color = Color.DarkGray)
                                    }
                                    Text("0 TL", fontWeight = FontWeight.Bold, color = LocalAppColors.current.primary)
                                }
                            }
                        } else {
                            transactions.take(5).forEach { txn ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.primaryContainer),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, tint = LocalAppColors.current.primary)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(txn.invoiceNumber, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                            Text("${txn.formattedDate} • ${txn.planName}", fontSize = 11.5.sp, color = Color.DarkGray)
                                        }
                                        Text(
                                            "${txn.amount.toInt()} TL",
                                            fontWeight = FontWeight.Bold,
                                            color = LocalAppColors.current.primary,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }

                        // HIZLI TEST SİMÜLATÖRÜ
                        Card(
                            colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainer),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    "🧪 Hızlı Test Simülatörü:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.expireTrialImmediately()
                                            onDismiss()
                                            Toast.makeText(
                                                context,
                                                "Deneme süresi bitirildi -> Google Play ekranı aktif!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Denemeyi Bitir", color = LocalAppColors.current.primary, fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.resetTrialTo40Days()
                                            Toast.makeText(context, "40 Günlük Deneme Sıfırlandı!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("40 Güne Sıfırla", color = LocalAppColors.current.primary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // ALT BUTONLAR (ÇIKIŞ YAP VE TAMAM)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.logout()
                            onDismiss()
                            Toast.makeText(context, "Çıkış yapıldı.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, LocalAppColors.current.primary)
                    ) {
                        Icon(
                            Icons.Default.ExitToApp,
                            contentDescription = null,
                            tint = LocalAppColors.current.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Çıkış Yap", color = LocalAppColors.current.primary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary)
                    ) {
                        Text("Tamam", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
    }

    if (showReferralDialog) {
        ReferralDialog(
            viewModel = viewModel,
            onDismiss = { showReferralDialog = false }
        )
    }
}

/**
 * Feature Bullet Item
 */
@Composable
private fun FeatureItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = LocalAppColors.current.statusPresentFg,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.5.sp,
            color = LocalAppColors.current.textPrimary,
            lineHeight = 16.sp
        )
    }
}

/**
 * Modern Subscription Package Selection Item with non-wrapping single line badge
 */
@Composable
fun SubscriptionPackageItem(
    months: Int,
    title: String,
    price: String,
    originalPriceForStrike: String? = null,
    badge: String? = null,
    badgeColor: Color = LocalAppColors.current.goldBadgeFg,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) LocalAppColors.current.primary else LocalAppColors.current.outlineVariant,
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) LocalAppColors.current.primaryContainer else Color.White
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Title and Badge in a single line or neat top arrangement
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = LocalAppColors.current.textPrimary
                    )

                    if (badge != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = badgeColor
                        ) {
                            Text(
                                text = badge,
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (originalPriceForStrike != null) {
                        Text(
                            text = originalPriceForStrike,
                            style = TextStyle(textDecoration = TextDecoration.LineThrough),
                            color = LocalAppColors.current.textMuted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = price,
                        fontSize = 12.5.sp,
                        color = if (originalPriceForStrike != null) LocalAppColors.current.tertiary else LocalAppColors.current.textSecondary,
                        fontWeight = if (originalPriceForStrike != null) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Seçildi",
                    tint = LocalAppColors.current.primary,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Icon(
                    Icons.Outlined.Circle,
                    contentDescription = "Seç",
                    tint = Color.Gray,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

/**
 * 3D Secure SMS Verification Dialog (Retained for compatibility)
 */
@Composable
fun ThreeDSecureVerificationDialog(
    plan: SubscriptionPlan,
    cardNumber: String,
    onDismiss: () -> Unit,
    onVerificationSuccess: () -> Unit
) {
    val trialManager = remember { TrialManager() }
    val simulatedCode = remember { trialManager.generate3DSecureCode() }
    var enteredCode by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableIntStateOf(120) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (countdownSeconds > 0) {
            delay(1000L)
            countdownSeconds--
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Google Play Güvenli Ödeme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OnPrimaryContainerSleek)
                                Text("Abonelik Doğrulama", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Paket:", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text(plan.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tutar:", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text(TrialManager.formatPrice(plan.totalPrice), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = PrimarySleek)
                        }
                    }
                }

                if (isVerifying) {
                    CircularProgressIndicator(color = PrimarySleek, modifier = Modifier.size(28.dp))
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("İptal")
                        }

                        Button(
                            onClick = {
                                isVerifying = true
                                onVerificationSuccess()
                            },
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Google Play Onayla", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Payment Success Celebration Dialog (Retained for compatibility)
 */
@Composable
fun PaymentSuccessDialog(
    userAccount: UserAccountEntity,
    plan: SubscriptionPlan,
    onDismiss: () -> Unit,
    onViewInvoice: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = StatusPresentBg,
                    border = BorderStroke(2.dp, StatusPresentBorder),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = StatusPresentFg,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Text(
                    text = "Aboneliğiniz Aktifleştirildi!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimarySleek,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${plan.name} lisansınız Google Play üzerinden hesabınıza tanımlandı. Tüm modülleri kesintisiz kullanabilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondarySleek,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Paket:", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text(plan.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ödenen Tutar:", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text(TrialManager.formatPrice(plan.totalPrice), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PrimarySleek)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kalan Gün:", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text("${userAccount.getRemainingSubscriptionDays()} Gün", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Atölye Paneline Başla", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Official E-Arşiv / Google Play Receipt Viewer Dialog (Retained for compatibility)
 */
@Composable
fun EArchiveInvoiceDialog(
    invoice: InvoiceSummary,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, PrimarySleek.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "GOOGLE PLAY SİPARİŞİ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LocalAppColors.current.primary,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "ABONELİK MAKBUZU",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimarySleek
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StatusPresentBg,
                        border = BorderStroke(1.dp, StatusPresentBorder)
                    ) {
                        Text(
                            text = "ONAYLANDI",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusPresentFg,
                            fontSize = 10.sp
                        )
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Sipariş No:", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        Text(invoice.invoiceNumber, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Tarih:", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        Text(invoice.issueDate, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("HİZMET / LİSANS:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimarySleek)
                        Text(invoice.planDescription, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                        Text("Toplam Tutar: ${TrialManager.formatPrice(invoice.totalAmount)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PrimarySleek)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Sipariş No", invoice.invoiceNumber)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Sipariş Numarası Kopyalandı: ${invoice.invoiceNumber}", Toast.LENGTH_SHORT).show()
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kopyala", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kapat")
                    }
                }
            }
        }
    }
}
