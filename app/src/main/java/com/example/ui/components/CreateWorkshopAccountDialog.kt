package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeBorder
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateWorkshopAccountDialog(
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit,
    onAccountCreated: (email: String, name: String) -> Unit
) {
    val context = LocalContext.current
    var isSubmitting by remember { mutableStateOf(false) }

    // 1. Firma & Sahip Bilgileri
    var companyName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }

    // 2. Departmanlar (Çoklu Seçim)
    val availableDepartments = remember {
        listOf(
            "Kesimhane",
            "Dikiş Hattı",
            "Overlok",
            "İlik & Düğme",
            "Ütü & Paket",
            "Kalite Kontrol",
            "Modelhane",
            "Sevkiyat & Depo"
        )
    }
    val selectedDepartments = remember {
        mutableStateListOf(
            "Kesimhane",
            "Dikiş Hattı",
            "Overlok",
            "Ütü & Paket",
            "Kalite Kontrol"
        )
    }

    // 3. Çalışan Sayısı
    var staffScale by remember { mutableStateOf("10-25 Kişi") }
    val staffScaleOptions = remember { listOf("1-10 Kişi", "10-25 Kişi", "25-50 Kişi", "50+ Kişi") }

    // 4. Mesai & Puantaj Ayarları
    var shiftStartTime by remember { mutableStateOf("08:30") }
    var shiftEndTime by remember { mutableStateOf("18:30") }
    var lunchBreakMinutes by remember { mutableStateOf("60") }
    var gracePeriodMinutes by remember { mutableStateOf("5") }
    var overtimeMultiplier by remember { mutableStateOf("1.5") }
    var workDaysOption by remember { mutableStateOf("1,2,3,4,5,6") } // Pzt-Cmt

    // 5. Resmi Fatura & Vergi Bilgileri
    var taxOffice by remember { mutableStateOf("Merter V.D.") }
    var taxNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // 6. Yetkili Usta (Puantör) Bilgisi
    var foremanName by remember { mutableStateOf("") }
    var foremanEmail by remember { mutableStateOf("") }
    var foremanPhone by remember { mutableStateOf("") }

    // 7. Örnek Veri
    var loadSampleData by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, PrimarySleek.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 12.dp)
                .testTag("create_workshop_account_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = PrimaryContainerSleek,
                        border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.4f)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Factory,
                                contentDescription = null,
                                tint = PrimarySleek,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Yeni Atölye Hesabı Oluştur",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }
                        Text(
                            "Tüm tekstil, mesai ve personel yapınızı tek seferde tanımlayın",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek,
                            fontSize = 11.5.sp
                        )
                    }
                }

                // 40-Day Trial Guarantee Badge
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = GoldBadgeBg,
                    border = BorderStroke(1.dp, GoldBadgeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldBadgeFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "🎁 Kayıt olduğunuz anda 40 Günlük Ücretsiz Tam Sürüm Lisansı başlar.",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldBadgeFg,
                            fontSize = 12.sp
                        )
                    }
                }

                // SECTION 1: Firma & Yetkili Bilgileri
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "1. Firma & Yetkili Bilgileri",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Atölye / Firma Ünvanı *") },
                        placeholder = { Text("Örn: Hilal Tekstil Konfeksiyon San. Tic.") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Factory, contentDescription = null, tint = PrimarySleek) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("Firma Sahibi / Yetkili Ad Soyad *") },
                        placeholder = { Text("Örn: Ahmet Turan") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimarySleek) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Google / E-posta *") },
                            placeholder = { Text("ornek@gmail.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Telefon") },
                            placeholder = { Text("0532 123 4567") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Password and Confirm Password Fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Hesap Şifresi *") },
                            placeholder = { Text("Güçlü bir şifre girin") },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimarySleek) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "Gizle" else "Göster",
                                        tint = TextSecondarySleek
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Şifre Tekrarı *") },
                            placeholder = { Text("Şifreyi onaylayın") },
                            singleLine = true,
                            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimarySleek) },
                            trailingIcon = {
                                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                    Icon(
                                        if (showConfirmPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showConfirmPassword) "Gizle" else "Göster",
                                        tint = TextSecondarySleek
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (password.isNotBlank() && confirmPassword.isNotBlank() && password != confirmPassword) {
                        Text(
                            text = "⚠️ Girdiğiniz şifreler eşleşmiyor, lütfen kontrol edin.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (password.isNotBlank() && password.length < 4) {
                        Text(
                            text = "⚠️ Şifre en az 4 karakter olmalıdır.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                // SECTION 2: Üretim Kolları & Departmanlar
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "2. Üretim Departmanları & Çalışan Sayısı",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )

                    Text(
                        "Atölyenizde bulunan aktif üretim kollarını seçin:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySleek
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        availableDepartments.forEach { dept ->
                            val isSelected = selectedDepartments.contains(dept)
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = if (isSelected) PrimaryContainerSleek else SurfaceVariantSleek,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.clickable {
                                    if (isSelected) {
                                        if (selectedDepartments.size > 1) selectedDepartments.remove(dept)
                                    } else {
                                        selectedDepartments.add(dept)
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = PrimarySleek,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = dept,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) OnPrimaryContainerSleek else TextPrimarySleek
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Ortalama Personel Sayısı:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySleek
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        staffScaleOptions.forEach { scale ->
                            val isSelected = staffScale == scale
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (isSelected) PrimarySleek else SurfaceVariantSleek,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) PrimarySleek else OutlineSleek.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { staffScale = scale }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = scale,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else TextPrimarySleek
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                // SECTION 3: Çalışma & Mesai Saatleri
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "3. Çalışma Saatleri & Fazla Mesai Parametreleri",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = shiftStartTime,
                            onValueChange = { shiftStartTime = it },
                            label = { Text("Başlangıç") },
                            placeholder = { Text("08:30") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = shiftEndTime,
                            onValueChange = { shiftEndTime = it },
                            label = { Text("Bitiş") },
                            placeholder = { Text("18:30") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = lunchBreakMinutes,
                            onValueChange = { lunchBreakMinutes = it },
                            label = { Text("Öğle Molası (Dk)") },
                            placeholder = { Text("60") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = gracePeriodMinutes,
                            onValueChange = { gracePeriodMinutes = it },
                            label = { Text("Tolerans (Dk)") },
                            placeholder = { Text("5") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (workDaysOption == "1,2,3,4,5,6") PrimaryContainerSleek else SurfaceVariantSleek,
                            border = BorderStroke(
                                1.dp,
                                if (workDaysOption == "1,2,3,4,5,6") PrimarySleek else OutlineSleek.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { workDaysOption = "1,2,3,4,5,6" }
                        ) {
                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "Pzt - Cmt (6 Gün)",
                                    fontSize = 12.sp,
                                    fontWeight = if (workDaysOption == "1,2,3,4,5,6") FontWeight.Bold else FontWeight.Normal,
                                    color = if (workDaysOption == "1,2,3,4,5,6") OnPrimaryContainerSleek else TextPrimarySleek
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (workDaysOption == "1,2,3,4,5") PrimaryContainerSleek else SurfaceVariantSleek,
                            border = BorderStroke(
                                1.dp,
                                if (workDaysOption == "1,2,3,4,5") PrimarySleek else OutlineSleek.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { workDaysOption = "1,2,3,4,5" }
                        ) {
                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "Pzt - Cum (5 Gün)",
                                    fontSize = 12.sp,
                                    fontWeight = if (workDaysOption == "1,2,3,4,5") FontWeight.Bold else FontWeight.Normal,
                                    color = if (workDaysOption == "1,2,3,4,5") OnPrimaryContainerSleek else TextPrimarySleek
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                // SECTION 4: Yetkili Atölye Ustası (Puantör) - Opsiyonel
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "4. Yetkili Atölye Ustası / Bant Şefi (Opsiyonel)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )

                    Text(
                        "Ustanıza sadece yoklama yetkisi vererek maaş ve kâr verilerini gizli tutabilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondarySleek,
                        fontSize = 11.5.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = foremanName,
                            onValueChange = { foremanName = it },
                            label = { Text("Usta Adı Soyadı") },
                            placeholder = { Text("Mehmet Usta") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Engineering, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = foremanEmail,
                            onValueChange = { foremanEmail = it },
                            label = { Text("Usta E-Postası") },
                            placeholder = { Text("usta@tekstil.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.4f))

                // SECTION 5: Resmi Bordro / Vergi Bilgileri & Adres
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "5. Resmi Bordro & Fatura Bilgileri (Opsiyonel)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = taxOffice,
                            onValueChange = { taxOffice = it },
                            label = { Text("Vergi Dairesi") },
                            placeholder = { Text("Merter V.D.") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = PrimarySleek) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = taxNumber,
                            onValueChange = { taxNumber = it },
                            label = { Text("Vergi / T.C. No") },
                            placeholder = { Text("4820193810") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Atölye Adresi / Şehir") },
                        placeholder = { Text("Güngören / Merter / İstanbul") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimarySleek) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Sample data checkbox
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { loadSampleData = !loadSampleData }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = loadSampleData,
                            onCheckedChange = { loadSampleData = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimarySleek)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                "Örnek tekstil çalışanları ve fason parti yüklensin",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                "Uygulamayı hemen test etmeniz için örnek makineci, overlokçu ve fason modeller hazır gelir.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondarySleek,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("İptal")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            val finalEmail = email.trim().ifBlank {
                                val cleanOwner = ownerName.trim().lowercase().replace(" ", "")
                                if (cleanOwner.isNotBlank()) "$cleanOwner@gmail.com" else "tekstil@gmail.com"
                            }
                            val finalName = ownerName.trim().ifBlank { "Atölye Yetkilisi" }
                            val finalCompany = companyName.trim().ifBlank { "$finalName Tekstil Atölyesi" }

                            isSubmitting = true

                            viewModel.registerNewWorkshop(
                                companyName = finalCompany,
                                ownerName = finalName,
                                email = finalEmail,
                                password = password.trim(),
                                phone = phone.trim(),
                                departments = selectedDepartments.toList(),
                                workDaysOfWeek = workDaysOption,
                                shiftStartTime = shiftStartTime.trim().ifBlank { "08:30" },
                                shiftEndTime = shiftEndTime.trim().ifBlank { "18:30" },
                                lunchBreakMinutes = lunchBreakMinutes.toIntOrNull() ?: 60,
                                gracePeriodMinutes = gracePeriodMinutes.toIntOrNull() ?: 5,
                                overtimeMultiplier = overtimeMultiplier.toDoubleOrNull() ?: 1.5,
                                taxOffice = taxOffice.trim(),
                                taxNumber = taxNumber.trim(),
                                billingAddress = address.trim(),
                                foremanName = foremanName.trim(),
                                foremanEmail = foremanEmail.trim(),
                                foremanPhone = foremanPhone.trim(),
                                loadSampleData = loadSampleData,
                                onComplete = {
                                    isSubmitting = false
                                    onAccountCreated(finalEmail, finalName)
                                }
                            )
                        },
                        enabled = !isSubmitting && (companyName.isNotBlank() || ownerName.isNotBlank() || email.isNotBlank()) && (password.isBlank() || password == confirmPassword),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.small
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kaydediliyor...")
                        } else {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Atölyeyi Oluştur & Başla", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
