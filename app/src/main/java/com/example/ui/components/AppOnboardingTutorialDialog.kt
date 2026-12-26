package com.example.ui.components

import com.example.ui.theme.LocalAppColors

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.AttendanceViewModel

data class TutorialStep(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val iconFgColor: Color,
    val description: String,
    val keyFeatures: List<String>,
    val proTip: String,
    val targetTab: AppNavTab? = null,
    val buttonText: String = "İleri"
)

@Composable
fun AppOnboardingTutorialDialog(
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    val steps = remember(colors) {
        listOf(
            TutorialStep(
                stepNumber = 1,
                title = "Her sabah yoklama alın",
                subtitle = "Alttaki \"Yoklama\" düğmesine basın",
                icon = Icons.Default.AssignmentTurnedIn,
                iconBgColor = colors.statusPresentBg,
                iconFgColor = colors.tertiary,
                description = "Herkes \"Geldi\" sayılır. Siz sadece gelmeyeni, geç kalanı veya izinli olanı işaretlersiniz. Bitince \"Yoklamayı Bitir\" düğmesine basın.",
                keyFeatures = listOf(
                    "Gelmeyen kişinin kartında \"Gelmedi\" düğmesine basın",
                    "Geç kalan için \"Geç\", izinli için \"İzin\" düğmesine basın",
                    "Fazla mesai yapan için \"Mesai\" düğmesine basın",
                    "Yoklamayı unutursanız saat 10:00'da telefonunuza hatırlatma gelir"
                ),
                proTip = "Kartı sağa kaydırırsanız \"Geldi\", sola kaydırırsanız \"Gelmedi\" olur.",
                targetTab = AppNavTab.DAILY_ATTENDANCE
            ),
            TutorialStep(
                stepNumber = 2,
                title = "İşçilerinizi ekleyin",
                subtitle = "Alttaki \"Personel\" düğmesine basın",
                icon = Icons.Default.Engineering,
                iconBgColor = colors.statusEarlyBg,
                iconFgColor = colors.statusEarlyFg,
                description = "\"Personel ekle\" düğmesine basın. Adını, bölümünü ve maaşını yazıp \"Kaydet\" deyin. TC ve IBAN yazmak zorunlu değildir.",
                keyFeatures = listOf(
                    "Kalem simgesi: işçinin bilgilerini değiştirir",
                    "Çöp kutusu simgesi: işçiyi listeden çıkarır",
                    "\"TC/IBAN\" düğmesi: gizli bilgileri gösterir veya gizler",
                    "\"Yedekle\" düğmesi: bilgileri internete yedekler"
                ),
                proTip = "Maaşı aylık, günlük veya saatlik olarak girebilirsiniz.",
                targetTab = AppNavTab.EMPLOYEES
            ),
            TutorialStep(
                stepNumber = 3,
                title = "Maaşlar kendiliğinden hesaplanır",
                subtitle = "Alttaki \"Maaş\" düğmesine basın",
                icon = Icons.Default.Calculate,
                iconBgColor = colors.statusLateBg,
                iconFgColor = colors.accentAmber,
                description = "Yoklamaya göre her işçinin bu ay ne kadar alacağı hesaplanır. Gelmediği günler ve geç kalmalar düşülür, fazla mesai eklenir.",
                keyFeatures = listOf(
                    "Maaşı verdiğinizde \"Maaşı öde\" düğmesine basın",
                    "Avans verdiyseniz \"Avans\" düğmesine basıp yazın, maaştan düşülür",
                    "\"Pusula\" düğmesi işçiye verilecek maaş kâğıdını hazırlar",
                    "\"Puantaj\" ekranında kimin ayda kaç gün geldiğini görürsünüz"
                ),
                proTip = "Ödediğiniz maaşlar giderlere kendiliğinden eklenir.",
                targetTab = AppNavTab.SALARY_REPORT
            ),
            TutorialStep(
                stepNumber = 4,
                title = "Fason işlerinizi ve giderlerinizi yazın",
                subtitle = "Alttaki \"Fason\" düğmesine basın",
                icon = Icons.Default.Calculate,
                iconBgColor = colors.statusLeaveBg,
                iconFgColor = colors.primary,
                description = "Gelen her işi \"Yeni iş ekle\" ile yazın. Aldığınız parayı \"Gelir\", kira ve fatura gibi masrafları \"Gider\" bölümüne yazın. \"Kâr\" bölümü ay sonunda ne kadar kazandığınızı gösterir.",
                keyFeatures = listOf(
                    "İşler: hangi iş, kaç adet, adet fiyatı, teslim günü",
                    "Gelir: iş sahibinden aldığınız paralar",
                    "Gider: kira, elektrik, yemek, iplik gibi masraflar",
                    "Kâr: gelirden giderler ve maaşlar çıkınca kalan para"
                ),
                proTip = "Masrafı yaptığınız gün yazarsanız ay sonunda unutmazsınız.",
                targetTab = AppNavTab.BATCH_PRODUCTION
            ),
            TutorialStep(
                stepNumber = 5,
                title = "Ustanızı ve muhasebecinizi ekleyin",
                subtitle = "Ayarlar'dan Gmail adreslerini yazın",
                icon = Icons.Default.Security,
                iconBgColor = colors.statusPresentBg,
                iconFgColor = colors.tertiary,
                description = "Ustanız uygulamaya girince sadece yoklama alabilir; maaşları ve kârı göremez. Muhasebeciniz puantaj ve maaş listelerini görüp indirebilir.",
                keyFeatures = listOf(
                    "Ayarlar'da \"Atölye Ustası\" bölümüne ustanın Gmail adresini yazın",
                    "\"Mali Müşavir\" bölümüne muhasebecinin Gmail adresini yazın",
                    "Ana sayfadaki \"Mesajlar\" ile birbirinize yazabilirsiniz",
                    "Bir sorun olursa ana sayfadaki \"Destek\" düğmesinden bize yazın"
                ),
                proTip = "Her ekranın üstündeki \"?\" (Yardım) düğmesi o ekranın ne işe yaradığını anlatır.",
                targetTab = AppNavTab.SETTINGS
            )
        )
    }

    var currentStepIndex by remember { mutableIntStateOf(0) }
    val step = steps[currentStepIndex]
    val isLastStep = currentStepIndex == steps.size - 1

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
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, PrimarySleek.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(vertical = 16.dp)
                    .testTag("onboarding_tutorial_dialog")
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Header with Step Counter & Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = PrimaryContainerSleek,
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.RocketLaunch,
                                contentDescription = null,
                                tint = PrimarySleek,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Adım ${step.stepNumber} / ${steps.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnPrimaryContainerSleek
                            )
                        }
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Kapat", fontSize = 14.sp, color = TextSecondarySleek)
                    }
                }

                // Progress Indicator Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val isCurrent = index == currentStepIndex
                        val isPassed = index < currentStepIndex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (isCurrent) 28.dp else 12.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> PrimarySleek
                                        isPassed -> PrimarySleek.copy(alpha = 0.5f)
                                        else -> OutlineSleek.copy(alpha = 0.4f)
                                    }
                                )
                        )
                    }
                }

                // Step Content with Animation
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tutorial_step_anim"
                ) { currentStep ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Icon & Title Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = currentStep.iconBgColor,
                                border = BorderStroke(1.5.dp, currentStep.iconFgColor.copy(alpha = 0.3f)),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        currentStep.icon,
                                        contentDescription = null,
                                        tint = currentStep.iconFgColor,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentStep.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = currentStep.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondarySleek,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Description Box
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = SurfaceVariantSleek,
                            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentStep.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimarySleek,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        // Key Features Checklist
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Nasıl yapılır:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )

                            currentStep.keyFeatures.forEach { feature ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = currentStep.iconFgColor,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = feature,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimarySleek,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }

                        // Pro Tip Box
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = LocalAppColors.current.statusLateBg,
                            border = BorderStroke(1.dp, LocalAppColors.current.statusLateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.accentAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "İpucu",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = LocalAppColors.current.statusLateFg
                                    )
                                    Text(
                                        text = currentStep.proTip,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = LocalAppColors.current.statusLateFg
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                // Bottom Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStepIndex > 0) {
                        OutlinedButton(
                            onClick = { currentStepIndex-- },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Geri", fontSize = 13.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Button(
                        onClick = {
                            if (isLastStep) {
                                onDismiss()
                            } else {
                                currentStepIndex++
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = if (isLastStep) "Tamam, başlayalım" else "İleri",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        if (!isLastStep) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
}
