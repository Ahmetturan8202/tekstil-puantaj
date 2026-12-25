package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.EmployeeEntity
import com.example.ui.theme.CardShape
import com.example.ui.theme.DialogShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape
import com.example.util.PdfReportGenerator
import com.example.util.SeveranceCalculator
import com.example.util.TimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SeveranceCalculatorDialog(
    employee: EmployeeEntity,
    settings: CompanySettingsEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appColors = LocalAppColors.current

    val defaultStartDate = employee.sgkEntryDate.ifBlank { employee.startDate }
        .ifBlank { TimeUtils.getTodayDateString() }

    var startDateText by remember(employee.id) { mutableStateOf(defaultStartDate) }
    var exitDateText by remember(employee.id) { mutableStateOf(TimeUtils.getTodayDateString()) }
    var grossSalaryText by remember(employee.id) { mutableStateOf(employee.baseSalary.toInt().toString()) }
    var ceilingText by remember(employee.id) { mutableStateOf(SeveranceCalculator.DEFAULT_SEVERANCE_CEILING_TL.toString()) }
    var severanceEligible by remember(employee.id) { mutableStateOf(true) }
    var noticePayIncluded by remember(employee.id) { mutableStateOf(true) }
    var isExportingPdf by remember { mutableStateOf(false) }

    val grossSalary = grossSalaryText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val ceiling = ceilingText.replace(",", ".").toDoubleOrNull() ?: SeveranceCalculator.DEFAULT_SEVERANCE_CEILING_TL

    val result = remember(startDateText, exitDateText, grossSalary, ceiling, severanceEligible, noticePayIncluded) {
        val raw = SeveranceCalculator.calculate(
            SeveranceCalculator.SeveranceInput(
                startDate = startDateText.trim(),
                exitDate = exitDateText.trim(),
                grossMonthlySalary = grossSalary,
                severanceCeiling = ceiling
            )
        )
        val effSevEligible = raw.isEligibleForSeverance && severanceEligible
        val sevGross = if (effSevEligible) raw.severanceGross else 0.0
        val sevStamp = if (effSevEligible) raw.severanceStampTax else 0.0
        val sevNet = if (effSevEligible) raw.severanceNet else 0.0
        val notWeeks = if (noticePayIncluded) raw.noticeWeeks else 0
        val notDays = if (noticePayIncluded) raw.noticeDays else 0
        val notGross = if (noticePayIncluded) raw.noticeGross else 0.0
        val notIncomeTax = if (noticePayIncluded) raw.noticeIncomeTax else 0.0
        val notStampTax = if (noticePayIncluded) raw.noticeStampTax else 0.0
        val notNet = if (noticePayIncluded) raw.noticeNet else 0.0
        raw.copy(
            isEligibleForSeverance = effSevEligible,
            severanceGross = sevGross,
            severanceStampTax = sevStamp,
            severanceNet = sevNet,
            noticeWeeks = notWeeks,
            noticeDays = notDays,
            noticeGross = notGross,
            noticeIncomeTax = notIncomeTax,
            noticeStampTax = notStampTax,
            noticeNet = notNet,
            totalGross = sevGross + notGross,
            totalNet = sevNet + notNet
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .testTag("severance_calculator_dialog"),
        shape = DialogShape,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = appColors.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = appColors.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Kıdem ve İhbar Tazminatı",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = appColors.textPrimary
                        )
                        Text(
                            text = "${employee.fullName} • ${employee.department}",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tazminat hesaplayıcıyı kapat",
                        tint = appColors.textSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Giriş Alanları
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDateText,
                        onValueChange = { startDateText = it },
                        label = { Text("İşe Giriş (YYYY-AA-GG)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("severance_start_date_input")
                    )
                    OutlinedTextField(
                        value = exitDateText,
                        onValueChange = { exitDateText = it },
                        label = { Text("Çıkış Tarihi (YYYY-AA-GG)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("severance_exit_date_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = grossSalaryText,
                        onValueChange = { grossSalaryText = it },
                        label = { Text("Brüt Maaş (₺)") },
                        supportingText = { Text("Kartta net ise brüte çevirin") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("severance_gross_salary_input")
                    )
                    OutlinedTextField(
                        value = ceilingText,
                        onValueChange = { ceilingText = it },
                        label = { Text("Kıdem Tavanı (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("severance_ceiling_input")
                    )
                }

                // Hak Sahipliği Anahtarları
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.surfaceContainerLow,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kıdem Tazminatı Hakkı Var",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "İşveren feshi veya haklı neden (1475 md.14)",
                                style = MaterialTheme.typography.labelSmall,
                                color = appColors.textSecondary
                            )
                        }
                        Switch(
                            checked = severanceEligible,
                            onCheckedChange = { severanceEligible = it }
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = appColors.outlineVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "İhbar Tazminatı Dahil Et",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.textPrimary
                            )
                            Text(
                                text = "Bildirim süresi verilmediyse (4857 md.17)",
                                style = MaterialTheme.typography.labelSmall,
                                color = appColors.textSecondary
                            )
                        }
                        Switch(
                            checked = noticePayIncluded,
                            onCheckedChange = { noticePayIncluded = it }
                        )
                    }
                }

                // Çalışma Süresi Kartı
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.primaryContainer.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Toplam Çalışma Süresi",
                                style = MaterialTheme.typography.labelSmall,
                                color = appColors.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${result.serviceYears} Yıl ${result.serviceMonths} Ay ${result.serviceRemainingDays} Gün (${result.totalServiceDays} Gün)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = appColors.onPrimaryContainer
                            )
                        }
                        StatusPill(
                            label = if (result.isEligibleForSeverance) "Kıdem Hak Eder" else "Kıdem < 1 Yıl",
                            fgColor = if (result.isEligibleForSeverance) appColors.statusPresentFg else appColors.statusLateFg,
                            bgColor = if (result.isEligibleForSeverance) appColors.statusPresentBg else appColors.statusLateBg
                        )
                    }
                }

                // Kıdem Tazminatı Detayı
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.surfaceContainerLow,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = "Kıdem Tazminatı (1475 md.14)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = appColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SeveranceRow("Esas Alınan Aylık Ücret", TimeUtils.formatCurrency(result.effectiveSeveranceBase), appColors.textPrimary)
                    if (result.appliedCeiling > 0.0 && result.grossMonthlySalary > result.appliedCeiling) {
                        Text(
                            text = "Brüt maaş kıdem tavanını aştığı için tavan uygulandı.",
                            style = MaterialTheme.typography.labelSmall,
                            color = appColors.statusLateFg
                        )
                    }
                    SeveranceRow("Brüt Kıdem Tazminatı", TimeUtils.formatCurrency(result.severanceGross), appColors.textPrimary)
                    SeveranceRow("Damga Vergisi (%0,759)", "-${TimeUtils.formatCurrency(result.severanceStampTax)}", appColors.statusAbsentFg)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = appColors.outlineVariant)
                    SeveranceRow("Net Kıdem Tazminatı", TimeUtils.formatCurrency(result.severanceNet), appColors.primary, isBold = true)
                }

                // İhbar Tazminatı Detayı
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.surfaceContainerLow,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = "İhbar Tazminatı (4857 md.17)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = appColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SeveranceRow("İhbar Süresi", "${result.noticeWeeks} Hafta (${result.noticeDays} Gün)", appColors.textPrimary)
                    SeveranceRow("Brüt İhbar Tazminatı", TimeUtils.formatCurrency(result.noticeGross), appColors.textPrimary)
                    SeveranceRow("Gelir Vergisi (%15)", "-${TimeUtils.formatCurrency(result.noticeIncomeTax)}", appColors.statusAbsentFg)
                    SeveranceRow("Damga Vergisi (%0,759)", "-${TimeUtils.formatCurrency(result.noticeStampTax)}", appColors.statusAbsentFg)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = appColors.outlineVariant)
                    SeveranceRow("Net İhbar Tazminatı", TimeUtils.formatCurrency(result.noticeNet), appColors.primary, isBold = true)
                }

                // Toplam Net Tazminat
                AppCard(
                    shape = CardShape,
                    containerColor = appColors.tertiaryContainer,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOPLAM NET TAZMİNAT",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = appColors.onTertiaryContainer
                        )
                        Text(
                            text = TimeUtils.formatCurrency(result.totalNet),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = appColors.onTertiaryContainer
                        )
                    }
                }

                // Zorunlu Yasal Bilgilendirme Metni
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = appColors.statusLateBg,
                    border = BorderStroke(1.dp, appColors.statusLateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = appColors.statusLateFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = SeveranceCalculator.DISCLAIMER_TEXT,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = appColors.statusLateFg
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isExportingPdf = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val pdfFile = PdfReportGenerator.generateSeverancePdf(
                                context = context,
                                settings = settings,
                                employeeName = employee.fullName,
                                department = employee.department,
                                result = result
                            )
                            withContext(Dispatchers.Main) {
                                isExportingPdf = false
                                PdfReportGenerator.sharePdf(
                                    context = context,
                                    file = pdfFile,
                                    title = "${employee.fullName} - Kıdem ve İhbar Tazminatı Hesaplama Raporu"
                                )
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                isExportingPdf = false
                                Toast.makeText(context, "PDF oluşturulamadı: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                enabled = !isExportingPdf && result.totalServiceDays >= 0,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                modifier = Modifier.testTag("severance_export_pdf_btn")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isExportingPdf) "Hazırlanıyor..." else "PDF Oluştur & Paylaş",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat", color = appColors.textSecondary)
            }
        }
    )
}

@Composable
private fun SeveranceRow(
    label: String,
    value: String,
    valueColor: Color,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = LocalAppColors.current.textSecondary
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
