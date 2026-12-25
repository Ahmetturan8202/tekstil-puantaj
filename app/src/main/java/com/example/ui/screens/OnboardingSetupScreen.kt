package com.example.ui.screens

import com.example.ui.theme.LocalAppColors

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeBorder
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSleek
import com.example.ui.theme.TextMutedSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingSetupScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pendingUser by viewModel.pendingGoogleUser.collectAsStateWithLifecycle()
    val targetOnboardingRole by viewModel.targetOnboardingRole.collectAsStateWithLifecycle()

    var selectedRole by remember(targetOnboardingRole) { mutableStateOf(targetOnboardingRole) }

    // Common Profile Fields
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    // Patron Fields
    var companyName by remember { mutableStateOf("") }
    var taxOffice by remember { mutableStateOf("Merter Vergi Dairesi") }
    var taxNumber by remember { mutableStateOf("") }
    var sgkNumber by remember { mutableStateOf("") }
    var fullAddress by remember { mutableStateOf("") }
    var shiftStartTime by remember { mutableStateOf("08:30") }
    var shiftEndTime by remember { mutableStateOf("18:30") }
    val selectedWorkDays = remember { mutableStateListOf(1, 2, 3, 4, 5, 6) }
    var loadSampleData by remember { mutableStateOf(false) }

    // Foreman (Usta) Fields
    var foremanTcNumber by remember { mutableStateOf("") }
    var foremanDepartment by remember { mutableStateOf("Dikim Şefi") }
    var foremanWorkshopOwnerEmail by remember { mutableStateOf("") }

    // Accountant (Muhasebeci) Fields
    var accountantChamberId by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Prefill name if available from Google Account
    LaunchedEffect(pendingUser) {
        if (fullName.isBlank() && !pendingUser?.displayName.isNullOrBlank()) {
            fullName = pendingUser?.displayName ?: ""
        }
    }

    val daysOfWeek = listOf(
        1 to "Pzt",
        2 to "Sal",
        3 to "Çar",
        4 to "Per",
        5 to "Cum",
        6 to "Cmt",
        7 to "Paz"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryContainerSleek.copy(alpha = 0.6f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .testTag("onboarding_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Banner
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SurfaceCard,
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryContainerSleek,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Factory,
                                    contentDescription = null,
                                    tint = PrimarySleek,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = StatusPresentBg,
                            border = BorderStroke(1.dp, StatusPresentBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = StatusPresentFg,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Google İle Doğrulandı",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusPresentFg
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Yeni Hesap Kurulumu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "Tekstil Puantaj Sistemine hoş geldiniz. Sistemi kullanabilmek için rolünüzü seçin ve zorunlu kayıt formunu eksiksiz doldurun.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek,
                            lineHeight = 18.sp
                        )
                    }

                    // Authenticated Google User Info Card
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PrimarySleek,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (pendingUser?.displayName ?: "U").take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pendingUser?.displayName ?: "Yeni Kullanıcı",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = pendingUser?.email ?: "",
                                    fontSize = 11.5.sp,
                                    color = TextSecondarySleek
                                )
                            }
                        }
                    }
                }
            }

            // Step 1: Mandatory Role Selection
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimarySleek,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("1", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "Zorunlu Rol Seçimi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                    }

                    Text(
                        text = "Sisteme hangi rolde kayıt olacağınızı seçin. Seçtiğiniz role özgü gerekli form açılacaktır.",
                        fontSize = 12.sp,
                        color = TextSecondarySleek
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoleOptionCard(
                            title = "1- Atölye Sahibi (Patron)",
                            badge = "Tam Yetki",
                            description = "Atölye yönetimi, personel, puantaj, maaş hesaplama, fason parti ve kasa takibi.",
                            icon = Icons.Default.Factory,
                            isSelected = selectedRole == UserRole.PATRON,
                            tag = "onboarding_role_patron",
                            onClick = { selectedRole = UserRole.PATRON; validationError = null }
                        )

                        RoleOptionCard(
                            title = "2- Yetkili Usta (Şef)",
                            badge = "Yoklama Modu",
                            description = "Sadece günlük personel yoklaması, mesai saatleri ve eksik gün (izin/rapor) girişi.",
                            icon = Icons.Default.Engineering,
                            isSelected = selectedRole == UserRole.USTA,
                            tag = "onboarding_role_usta",
                            onClick = { selectedRole = UserRole.USTA; validationError = null }
                        )

                        RoleOptionCard(
                            title = "3- Mali Müşavir (Muhasebeci)",
                            badge = "Müşavir Paneli",
                            description = "Resmi muhasebe icmalleri, SGK eksik gün dökümleri, IBAN/özlük dosyaları ve Excel ihracı.",
                            icon = Icons.Default.AccountBalance,
                            isSelected = selectedRole == UserRole.MUHASEBECI,
                            tag = "onboarding_role_muhasebeci",
                            onClick = { selectedRole = UserRole.MUHASEBECI; validationError = null }
                        )
                    }
                }
            }

            // Step 2: Role-Specific Mandatory Form
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PrimarySleek,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("2", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = when (selectedRole) {
                                UserRole.PATRON -> "Atölye & İşletme Kayıt Formu (* Zorunlu)"
                                UserRole.USTA -> "Yetkili Usta Kayıt Formu (* Zorunlu)"
                                UserRole.MUHASEBECI -> "Mali Müşavir Kayıt Formu (* Zorunlu)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                    }

                    // Common: Full Name & Phone
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Ad Soyad *") },
                        placeholder = { Text("Örn: Mehmet Karaca") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        shape = MaterialTheme.shapes.small,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySleek,
                            unfocusedBorderColor = OutlineSleek
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_fullname_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("İletişim Telefon Numarası *") },
                        placeholder = { Text("Örn: 0532 123 45 67") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = MaterialTheme.shapes.small,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySleek,
                            unfocusedBorderColor = OutlineSleek
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_phone_input")
                    )

                    // ROLE-SPECIFIC DETAILED FIELDS
                    when (selectedRole) {
                        UserRole.PATRON -> {
                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Atölye / Firma Adı *") },
                                placeholder = { Text("Örn: Karaca Tekstil Konfeksiyon Ltd.") },
                                leadingIcon = { Icon(Icons.Default.Factory, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_company_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = taxOffice,
                                    onValueChange = { taxOffice = it },
                                    label = { Text("Vergi Dairesi *") },
                                    placeholder = { Text("Örn: Merter VD") },
                                    leadingIcon = { Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = taxNumber,
                                    onValueChange = { taxNumber = it },
                                    label = { Text("Vergi / TC No *") },
                                    placeholder = { Text("10 veya 11 hane") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("onboarding_tax_number_input")
                                )
                            }

                            OutlinedTextField(
                                value = sgkNumber,
                                onValueChange = { sgkNumber = it },
                                label = { Text("SGK İşyeri Sicil Numarası *") },
                                placeholder = { Text("Örn: 2 1420 01 01 1234567 034 05-00") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_sgk_number_input")
                            )

                            OutlinedTextField(
                                value = fullAddress,
                                onValueChange = { fullAddress = it },
                                label = { Text("Atölye Açık Adresi (İlçe / İl) *") },
                                placeholder = { Text("Örn: Güngören / İstanbul") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_address_input")
                            )

                            // Vardiya & Çalışma Düzeni
                            HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                            Text("Haftalık Çalışma Günleri:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                daysOfWeek.forEach { (dayInt, dayLabel) ->
                                    val isSelected = selectedWorkDays.contains(dayInt)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) selectedWorkDays.remove(dayInt) else selectedWorkDays.add(dayInt)
                                        },
                                        label = { Text(dayLabel, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PrimarySleek,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = shiftStartTime,
                                    onValueChange = { shiftStartTime = it },
                                    label = { Text("Başlangıç Saati") },
                                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = shiftEndTime,
                                    onValueChange = { shiftEndTime = it },
                                    label = { Text("Bitiş Saati") },
                                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Temiz Veritabanı Seçimi
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (loadSampleData) GoldBadgeBg else PrimaryContainerSleek.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, if (loadSampleData) GoldBadgeBorder else OutlineSleek.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (loadSampleData) "Örnek Demo Veriler Yüklensin" else "Tamamen Temiz & Boş Başla",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (loadSampleData) GoldBadgeFg else TextPrimarySleek
                                        )
                                        Text(
                                            text = if (loadSampleData) "Deneme amaçlı örnek dikiş personelleri ve fason işler yüklenir." else "Veritabanı sıfır başlar, gerçek personellerinizi kendiniz girersiniz.",
                                            fontSize = 11.sp,
                                            color = TextSecondarySleek
                                        )
                                    }
                                    Switch(
                                        checked = loadSampleData,
                                        onCheckedChange = { loadSampleData = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = PrimarySleek
                                        ),
                                        modifier = Modifier.testTag("onboarding_sample_data_switch")
                                    )
                                }
                            }
                        }

                        UserRole.USTA -> {
                            OutlinedTextField(
                                value = foremanTcNumber,
                                onValueChange = { foremanTcNumber = it },
                                label = { Text("TC Kimlik Numarası *") },
                                placeholder = { Text("11 haneli TC kimlik no") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_usta_tc_input")
                            )

                            OutlinedTextField(
                                value = foremanDepartment,
                                onValueChange = { foremanDepartment = it },
                                label = { Text("Atölyedeki Görevi / Bölümü *") },
                                placeholder = { Text("Örn: Dikim Şefi, Kesim Şefi, Bant Sorumlusu") },
                                leadingIcon = { Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_usta_department_input")
                            )

                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Bağlı Olduğu Atölye / Firma Adı *") },
                                placeholder = { Text("Örn: Hilal Tekstil Konfeksiyon") },
                                leadingIcon = { Icon(Icons.Default.Factory, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_usta_company_input")
                            )

                            OutlinedTextField(
                                value = foremanWorkshopOwnerEmail,
                                onValueChange = { foremanWorkshopOwnerEmail = it },
                                label = { Text("Atölye Sahibi (Patron) E-Posta Adresi *") },
                                placeholder = { Text("Örn: patron@gmail.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_usta_owner_email_input")
                            )
                        }

                        UserRole.MUHASEBECI -> {
                            OutlinedTextField(
                                value = accountantChamberId,
                                onValueChange = { accountantChamberId = it },
                                label = { Text("SMMM Ruhsat / Oda Sicil No *") },
                                placeholder = { Text("Örn: İSMMMO - 34567") },
                                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_accountant_chamber_input")
                            )

                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Müşavirlik Bürosu / Ünvan *") },
                                placeholder = { Text("Örn: Karaca Mali Müşavirlik & Denetim") },
                                leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_accountant_company_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = taxOffice,
                                    onValueChange = { taxOffice = it },
                                    label = { Text("Vergi Dairesi *") },
                                    placeholder = { Text("Örn: Kadıköy VD") },
                                    leadingIcon = { Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = taxNumber,
                                    onValueChange = { taxNumber = it },
                                    label = { Text("Vergi / TC No *") },
                                    placeholder = { Text("10 veya 11 hane") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = MaterialTheme.shapes.small,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("onboarding_accountant_tax_input")
                                )
                            }

                            OutlinedTextField(
                                value = fullAddress,
                                onValueChange = { fullAddress = it },
                                label = { Text("Büro Adresi (İlçe / İl) *") },
                                placeholder = { Text("Örn: Kadıköy / İstanbul") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_accountant_address_input")
                            )
                        }
                    }

                    // Validation Error Alert
                    if (validationError != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = LocalAppColors.current.statusAbsentBg,
                            border = BorderStroke(1.dp, LocalAppColors.current.statusAbsentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.statusAbsentFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = validationError ?: "",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LocalAppColors.current.statusAbsentFg
                                )
                            }
                        }
                    }
                }
            }

            // Completion Action Button
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        // STRICT VALIDATION
                        if (fullName.trim().isBlank()) {
                            validationError = "Lütfen Adınızı ve Soyadınızı giriniz."
                            return@Button
                        }
                        if (phone.trim().isBlank()) {
                            validationError = "Lütfen iletişim telefon numaranızı giriniz."
                            return@Button
                        }

                        when (selectedRole) {
                            UserRole.PATRON -> {
                                if (companyName.trim().isBlank()) {
                                    validationError = "Lütfen Atölye / Firma Adını giriniz."
                                    return@Button
                                }
                                if (taxOffice.trim().isBlank() || taxNumber.trim().isBlank()) {
                                    validationError = "Lütfen Vergi Dairesi ve Vergi / TC Numaranızı giriniz."
                                    return@Button
                                }
                                if (sgkNumber.trim().isBlank()) {
                                    validationError = "Lütfen SGK İşyeri Sicil Numaranızı giriniz."
                                    return@Button
                                }
                                if (fullAddress.trim().isBlank()) {
                                    validationError = "Lütfen Atölye Açık Adresini giriniz."
                                    return@Button
                                }
                            }
                            UserRole.USTA -> {
                                if (foremanTcNumber.trim().isBlank()) {
                                    validationError = "Lütfen TC Kimlik Numaranızı giriniz."
                                    return@Button
                                }
                                if (foremanDepartment.trim().isBlank()) {
                                    validationError = "Lütfen Atölyedeki Görevinizi / Bölümünüzü belirtiniz."
                                    return@Button
                                }
                                if (companyName.trim().isBlank()) {
                                    validationError = "Lütfen Bağlı Olduğunuz Atölye Adını giriniz."
                                    return@Button
                                }
                                if (foremanWorkshopOwnerEmail.trim().isBlank() || !foremanWorkshopOwnerEmail.contains("@")) {
                                    validationError = "Lütfen Atölye Sahibi (Patron) E-Posta Adresini geçerli formatta giriniz."
                                    return@Button
                                }
                            }
                            UserRole.MUHASEBECI -> {
                                if (accountantChamberId.trim().isBlank()) {
                                    validationError = "Lütfen SMMM Ruhsat / Oda Sicil Numaranızı giriniz."
                                    return@Button
                                }
                                if (companyName.trim().isBlank()) {
                                    validationError = "Lütfen Müşavirlik Bürosu Ünvanını giriniz."
                                    return@Button
                                }
                                if (taxOffice.trim().isBlank() || taxNumber.trim().isBlank()) {
                                    validationError = "Lütfen Vergi Dairesi ve Vergi / TC Numaranızı giriniz."
                                    return@Button
                                }
                                if (fullAddress.trim().isBlank()) {
                                    validationError = "Lütfen Büro Adresinizi giriniz."
                                    return@Button
                                }
                            }
                        }

                        validationError = null
                        isSubmitting = true
                        val workDaysStr = selectedWorkDays.sorted().joinToString(",")

                        viewModel.completeOnboarding(
                            role = selectedRole,
                            companyName = companyName.trim(),
                            phone = phone.trim(),
                            loadSampleData = loadSampleData,
                            fullName = fullName.trim(),
                            taxOffice = taxOffice.trim(),
                            taxNumber = taxNumber.trim(),
                            sgkNumber = sgkNumber.trim(),
                            fullAddress = fullAddress.trim(),
                            foremanDepartment = foremanDepartment.trim(),
                            foremanWorkshopOwnerEmail = foremanWorkshopOwnerEmail.trim().lowercase(),
                            accountantChamberId = accountantChamberId.trim(),
                            workDaysOfWeek = workDaysStr.ifBlank { "1,2,3,4,5,6" },
                            shiftStartTime = shiftStartTime,
                            shiftEndTime = shiftEndTime,
                            onComplete = {
                                isSubmitting = false
                                Toast.makeText(
                                    context,
                                    "Kayıt Başarıyla Tamamlandı! Hoş geldiniz.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_submit_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Kayıt Firestore'a Kaydediliyor...", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Hesabı Oluştur ve Sisteme Gir",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Logout / Change Account
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, OutlineSleek),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("onboarding_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = TextSecondarySleek,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Farklı Bir Google Hesabıyla Giriş Yap",
                        fontSize = 13.sp,
                        color = TextSecondarySleek,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    badge: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) PrimaryContainerSleek else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PrimarySleek else OutlineSleek.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isSelected) PrimarySleek else SurfaceSleek,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else PrimarySleek,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) OnPrimaryContainerSleek else TextPrimarySleek
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) PrimarySleek else GoldBadgeBg,
                        border = BorderStroke(1.dp, if (isSelected) PrimarySleek else GoldBadgeBorder)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else GoldBadgeFg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 11.5.sp,
                    color = if (isSelected) OnPrimaryContainerSleek.copy(alpha = 0.85f) else TextSecondarySleek,
                    lineHeight = 16.sp
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Seçildi",
                    tint = PrimarySleek,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
