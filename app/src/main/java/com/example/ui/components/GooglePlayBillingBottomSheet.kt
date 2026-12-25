package com.example.ui.components

import com.example.ui.theme.LocalAppColors

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.billing.BillingManager
import com.example.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GooglePlayBillingBottomSheet(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val selectedMonths by viewModel.selectedBillingPackageMonths.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isBillingProcessing.collectAsStateWithLifecycle()
    val billingStatusMessage by viewModel.billingManager.billingStatusMessage.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = {
            if (!isProcessing) {
                viewModel.closeGooglePlayPaymentSheet()
            }
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Surface(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.LightGray.copy(alpha = 0.5f),
                shape = CircleShape
            ) {
                Box(modifier = Modifier.size(width = 36.dp, height = 4.dp))
            }
        },
        modifier = modifier
            .statusBarsPadding()
            .testTag("google_play_billing_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Google Play Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = LocalAppColors.current.tertiary.copy(alpha = 0.12f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Google Play",
                                tint = LocalAppColors.current.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Google Play",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.textPrimary
                        )
                        Text(
                            text = "Güvenli Satın Alma ve Abonelik",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Sandbox/Test Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = LocalAppColors.current.statusLeaveBg,
                    border = BorderStroke(1.dp, LocalAppColors.current.primary.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "TEST MODU",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LocalAppColors.current.statusLeaveFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(14.dp))

            // App & SKU Details Card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = LocalAppColors.current.surfaceContainerLow
                ),
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = LocalAppColors.current.primary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tekstil Puantaj - Tam Sürüm Lisansı",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Google Ürün Kodu: ${BillingManager.PRODUCT_TEST}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = LocalAppColors.current.textMuted
                        )
                        Text(
                            text = "Hesap: ${userAccount?.email ?: "Google Hesabı"}",
                            fontSize = 10.5.sp,
                            color = LocalAppColors.current.textMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Package Plan Selection
            Text(
                text = "Abonelik Paketini Seçin:",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = LocalAppColors.current.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillingPlanOptionItem(
                    title = "1 Aylık",
                    price = "₺2.000",
                    period = "/ ay",
                    badge = "Standart",
                    isSelected = selectedMonths == 1,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectBillingPackageMonths(1) }
                )
                BillingPlanOptionItem(
                    title = "3 Aylık",
                    price = "₺5.400",
                    period = "toplam",
                    badge = "%10 İndirim",
                    isSelected = selectedMonths == 3,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectBillingPackageMonths(3) }
                )
                BillingPlanOptionItem(
                    title = "12 Aylık",
                    price = "₺18.000",
                    period = "yıllık",
                    badge = "3 Ay Hediye",
                    isSelected = selectedMonths == 12,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectBillingPackageMonths(12) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Test Payment Method Section
            Surface(
                shape = MaterialTheme.shapes.small,
                color = LocalAppColors.current.surfaceContainer,
                border = BorderStroke(1.dp, LocalAppColors.current.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = LocalAppColors.current.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Google Play Test Kartı (Otomatik Onaylı)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.textPrimary
                            )
                            Text(
                                text = "android.test.purchased • Gerçek ücret tahsil edilmez",
                                fontSize = 10.5.sp,
                                color = LocalAppColors.current.textMuted
                            )
                        }
                    }
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = "Doğrulandı",
                        tint = LocalAppColors.current.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Information Note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Security,
                    contentDescription = null,
                    tint = LocalAppColors.current.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Satın alma onaylandığında Firestore profilindeki 'abonelik_durumu' 'Premium' olarak güncellenir (+40 Gün).",
                    fontSize = 10.5.sp,
                    color = LocalAppColors.current.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Action Button (Google Play 1-Tıkla Satın Al)
            Button(
                onClick = {
                    val activity = context as? Activity
                    viewModel.executeGooglePlayPurchase(activity = activity, months = selectedMonths)
                },
                enabled = !isProcessing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalAppColors.current.tertiary, // Official Google Play brand green
                    disabledContainerColor = LocalAppColors.current.tertiary.copy(alpha = 0.5f)
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_play_confirm_purchase_button")
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Google Play ile Bağlanılıyor...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val amountText = when (selectedMonths) {
                        3 -> "₺5.400"
                        12 -> "₺18.000"
                        else -> "₺2.000"
                    }
                    Text(
                        text = "Google Play ile Satın Al ($amountText)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            billingStatusMessage?.let { statusMsg ->
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = androidx.compose.material3.CardDefaults.cardColors(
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

            Spacer(modifier = Modifier.height(8.dp))

            // Cancel Button
            OutlinedButton(
                onClick = { viewModel.closeGooglePlayPaymentSheet() },
                enabled = !isProcessing,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, LocalAppColors.current.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("google_play_cancel_purchase_button")
            ) {
                Text(
                    text = "İptal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = LocalAppColors.current.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun BillingPlanOptionItem(
    title: String,
    price: String,
    period: String,
    badge: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) LocalAppColors.current.statusLeaveBg else LocalAppColors.current.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) LocalAppColors.current.primary else LocalAppColors.current.outlineVariant
        ),
        modifier = modifier.testTag("billing_plan_${title}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isSelected) LocalAppColors.current.statusLeaveBg else LocalAppColors.current.surfaceContainer
            ) {
                Text(
                    text = badge,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) LocalAppColors.current.statusLeaveFg else LocalAppColors.current.textMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = LocalAppColors.current.textPrimary
            )
            Text(
                text = price,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) LocalAppColors.current.primary else LocalAppColors.current.textPrimary
            )
            Text(
                text = period,
                fontSize = 9.5.sp,
                color = LocalAppColors.current.textMuted
            )
        }
    }
}
