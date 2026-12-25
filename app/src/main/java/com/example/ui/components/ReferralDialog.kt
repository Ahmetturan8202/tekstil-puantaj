package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import com.example.ui.theme.LocalAppColors

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.TrialManager

/**
 * Full-featured Referral (Davet Kodu) System Dialog
 * "10 Kişi Davet Et, 3 Ay Ücretsiz Sürüm Kazan"
 */
@Composable
fun ReferralDialog(
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.referralProfile.collectAsStateWithLifecycle()
    val friends by viewModel.referralFriends.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()

    var showEnterCodeSection by remember { mutableStateOf(false) }
    var enteredCodeInput by remember { mutableStateOf("") }
    var enteredCodeStatusMessage by remember { mutableStateOf<String?>(null) }
    var isSubmittingCode by remember { mutableStateOf(false) }

    var showAddFriendManualDialog by remember { mutableStateOf(false) }
    var manualFriendName by remember { mutableStateOf("") }
    var manualWorkshopName by remember { mutableStateOf("") }
    var manualPhone by remember { mutableStateOf("") }

    val trialManager = remember { TrialManager() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .testTag("referral_system_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Sleek Gradient Header
                Surface(
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    LocalAppColors.current.onPrimaryContainer,
                                    LocalAppColors.current.primary,
                                    LocalAppColors.current.primary
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.accentAmber,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Davet Kodu & 3 Ay Hediye",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    "10 Atölye Davet Et = 3 Ay Ücretsiz Lisans",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. PROMINENT USER REFERRAL CODE CARD
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        border = BorderStroke(1.5.dp, LocalAppColors.current.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "ÖZEL DAVET KODUNUZ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.textMuted,
                                letterSpacing = 1.sp
                            )

                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = LocalAppColors.current.statusLeaveBg,
                                border = BorderStroke(1.5.dp, LocalAppColors.current.primary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = profile.referralCode,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LocalAppColors.current.onPrimaryContainer,
                                        letterSpacing = 1.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { viewModel.copyReferralCodeToClipboard(context, profile.referralCode) },
                                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                            shape = MaterialTheme.shapes.extraSmall,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("copy_referral_code_button")
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Kopyala", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }

                            // Share Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.shareReferralCode(context, profile.referralCode) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_referral_whatsapp_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp ile Paylaş", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.shareReferralCode(context, profile.referralCode) },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(0.7f)
                                ) {
                                    Text("Diğer Paylaş", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // 2. PROGRESS TOWARDS 10 INVITES & REWARD CARD
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        border = BorderStroke(
                            1.5.dp,
                            if (profile.isTargetReached()) LocalAppColors.current.tertiary else LocalAppColors.current.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = null,
                                        tint = if (profile.isTargetReached()) LocalAppColors.current.tertiary else LocalAppColors.current.accentAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Davet İlerlemeniz",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimarySleek
                                    )
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (profile.isTargetReached()) LocalAppColors.current.statusPresentBg else LocalAppColors.current.statusLateBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (profile.isTargetReached()) LocalAppColors.current.statusPresentBorder else LocalAppColors.current.statusLateBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${profile.invitedCount} / ${profile.targetCount}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (profile.isTargetReached()) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusLateFg
                                        )
                                        Text(
                                            text = "Davet",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (profile.isTargetReached()) LocalAppColors.current.statusPresentFg else LocalAppColors.current.statusLateFg
                                        )
                                    }
                                }
                            }

                            // Progress Bar
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LinearProgressIndicator(
                                    progress = { profile.getProgressFraction() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = if (profile.isTargetReached()) LocalAppColors.current.tertiary else LocalAppColors.current.primary,
                                    trackColor = LocalAppColors.current.outlineVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("0", fontSize = 11.sp, color = TextSecondarySleek)
                                    Text("5 (Yarı Yol)", fontSize = 11.sp, color = TextSecondarySleek)
                                    Text("10 (3 Ay Hediye)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.tertiary)
                                }
                            }

                            // Description or Status Banner
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (profile.rewardClaimed) LocalAppColors.current.statusPresentBg
                                else if (profile.isTargetReached()) LocalAppColors.current.statusLeaveBg
                                else LocalAppColors.current.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (profile.rewardClaimed) Icons.Default.CheckCircle
                                        else if (profile.isTargetReached()) Icons.Default.Celebration
                                        else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (profile.rewardClaimed) LocalAppColors.current.tertiary
                                        else if (profile.isTargetReached()) LocalAppColors.current.primary
                                        else LocalAppColors.current.textMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = profile.getStatusDescription(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (profile.rewardClaimed) LocalAppColors.current.statusPresentFg
                                        else if (profile.isTargetReached()) LocalAppColors.current.statusLeaveFg
                                        else TextPrimarySleek
                                    )
                                }
                            }

                            // 🎁 BIG CLAIM REWARD BUTTON (When 10 invites reached)
                            if (profile.isTargetReached() && !profile.rewardClaimed) {
                                Button(
                                    onClick = {
                                        viewModel.claimThreeMonthsReferralReward { result ->
                                            Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("claim_referral_reward_button")
                                ) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "🎉 3 Aylık Ücretsiz Lisansı Aktif Et!",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else if (profile.rewardClaimed) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = LocalAppColors.current.statusPresentBg,
                                    border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Verified, contentDescription = null, tint = LocalAppColors.current.statusPresentFg)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                "3 Aylık Lisans Ödülü Kullanıldı",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = LocalAppColors.current.statusPresentFg
                                            )
                                            val subEnd = userAccount?.subscriptionEndTimestamp
                                            if (subEnd != null) {
                                                Text(
                                                    "Bitiş Tarihi: ${TrialManager.formatDate(subEnd)}",
                                                    fontSize = 11.5.sp,
                                                    color = LocalAppColors.current.statusPresentFg
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. "BİR DAVET KODUM VAR" (Enter someone else's code)
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainerLow),
                        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showEnterCodeSection = !showEnterCodeSection },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.ConfirmationNumber,
                                        contentDescription = null,
                                        tint = LocalAppColors.current.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Bir Davet Kodunuz Var mı?",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimarySleek
                                    )
                                }
                                Icon(
                                    imageVector = if (showEnterCodeSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondarySleek
                                )
                            }

                            if (profile.enteredReferralCode != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = LocalAppColors.current.statusLeaveBg,
                                    border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = LocalAppColors.current.primary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "'${profile.enteredReferralCode}' davet kodu kullanıldı (+14 gün deneme bonusu tanımlandı).",
                                            fontSize = 11.5.sp,
                                            color = LocalAppColors.current.statusLeaveFg
                                        )
                                    }
                                }
                            } else if (showEnterCodeSection) {
                                Text(
                                    "Arkadaşınızın davet kodunu girerek hesabınıza ekstra +14 gün deneme süresi kazanın.",
                                    fontSize = 11.5.sp,
                                    color = TextSecondarySleek
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = enteredCodeInput,
                                        onValueChange = {
                                            enteredCodeInput = it.uppercase().replace(" ", "")
                                            enteredCodeStatusMessage = null
                                        },
                                        placeholder = { Text("Örn: TEKSTIL-1234", fontSize = 12.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                        shape = MaterialTheme.shapes.extraSmall,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("enter_referral_code_input")
                                    )

                                    Button(
                                        onClick = {
                                            if (enteredCodeInput.isBlank()) {
                                                enteredCodeStatusMessage = "Lütfen bir kod girin!"
                                                return@Button
                                            }
                                            isSubmittingCode = true
                                            viewModel.enterReferralCode(enteredCodeInput) { res ->
                                                isSubmittingCode = false
                                                enteredCodeStatusMessage = res.message
                                                if (res.isSuccess) {
                                                    Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.primary),
                                        shape = MaterialTheme.shapes.extraSmall,
                                        modifier = Modifier.testTag("submit_referral_code_button")
                                    ) {
                                        Text("Kullan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                enteredCodeStatusMessage?.let { statusMsg ->
                                    Text(
                                        text = statusMsg,
                                        fontSize = 11.5.sp,
                                        color = if (statusMsg.contains("Tebrikler")) LocalAppColors.current.tertiary else LocalAppColors.current.statusAbsentFg
                                    )
                                }
                            }
                        }
                    }

                    // 4. INVITED FRIENDS & WORKSHOPS LIST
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        Icons.Default.PeopleAlt,
                                        contentDescription = null,
                                        tint = PrimarySleek,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Davet Ettiğiniz Atölyeler (${friends.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimarySleek
                                    )
                                }

                                // Quick Test Simulation Button
                                OutlinedButton(
                                    onClick = {
                                        viewModel.addQuickTestInvite { res ->
                                            Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = MaterialTheme.shapes.extraSmall,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("add_test_invite_button")
                                ) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Test daveti", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                            }

                            if (friends.isEmpty()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = SurfaceVariantSleek,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.GroupAdd,
                                            contentDescription = null,
                                            tint = TextSecondarySleek,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Henüz davet ettiğiniz kimse yok.",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextSecondarySleek
                                        )
                                        Text(
                                            "Yukarıdaki kodunuzu WhatsApp'tan paylaşarak hemen başlayın!",
                                            fontSize = 11.sp,
                                            color = TextSecondarySleek
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    friends.forEach { friend ->
                                        ReferralFriendRowItem(
                                            friend = friend,
                                            onDelete = { viewModel.deleteReferralFriend(friend.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. HOW IT WORKS (3 STEPS EXPLAINER)
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.surfaceContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "💡 Nasıl Çalışır?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = LocalAppColors.current.textSecondary
                            )
                            ReferralStepRow(
                                stepNumber = "1",
                                title = "Kodunuzu Paylaşın",
                                desc = "Size özel davet kodunu tekstilci ve atölye sahibi meslektaşlarınıza gönderin."
                            )
                            ReferralStepRow(
                                stepNumber = "2",
                                title = "Arkadaşınız Kaydolsun",
                                desc = "Arkadaşınız uygulamayı indirip kodunuzla kaydolduğunda sayacınız anında artar."
                            )
                            ReferralStepRow(
                                stepNumber = "3",
                                title = "3 Ay Ücretsiz Lisans Kazanın",
                                desc = "10 başarılı davete ulaştığınızda 6.000 TL değerinde 3 Aylık Tam Lisans hediye edilir!"
                            )
                        }
                    }
                }

                // Bottom Close Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Kapat", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferralFriendRowItem(
    friend: ReferralFriendEntity,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = LocalAppColors.current.surfaceContainerLow,
        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = LocalAppColors.current.statusLeaveBg,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (friend.workshopName.take(1)).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = LocalAppColors.current.statusLeaveFg,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = friend.workshopName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimarySleek,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${friend.friendName} • ${friend.inviteDate}",
                        fontSize = 11.sp,
                        color = TextSecondarySleek
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = LocalAppColors.current.statusPresentBg,
                border = BorderStroke(1.dp, LocalAppColors.current.statusPresentBorder)
            ) {
                Text(
                    text = "✓ Aktif",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalAppColors.current.statusPresentFg
                )
            }
        }
    }
}

@Composable
private fun ReferralStepRow(
    stepNumber: String,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = LocalAppColors.current.primary,
            modifier = Modifier.size(20.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(stepNumber, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimarySleek)
            Text(desc, fontSize = 11.sp, color = TextSecondarySleek)
        }
    }
}
