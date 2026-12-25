package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.ui.theme.LocalAppColors
import com.example.util.PdfReportGenerator
import com.example.util.TimeUtils
import java.io.File

@Composable
fun PuantajExportDialog(
    settings: CompanySettingsEntity,
    yearMonth: String,
    summaries: List<MonthlyEmployeeSummary>,
    userEmail: String? = null,
    authorName: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val c = LocalAppColors.current
    val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)
    val totalPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalPresentDays = summaries.sumOf { it.daysPresent }
    val totalAbsentDays = summaries.sumOf { it.daysAbsent }
    val totalOvertimeMinutes = summaries.sumOf { it.totalOvertimeMinutes }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: PDF, 1: E-posta
    var recipientEmail by remember { mutableStateOf(userEmail ?: "muhasebe@${settings.companyName.lowercase().replace(" ", "")}.com") }
    var emailSubject by remember { mutableStateOf("Aylık Puantaj ve Bordro Raporu ($formattedMonth) - ${settings.companyName}") }
    var emailNote by remember {
        mutableStateOf(
            "Sayın Yetkili,\n\n${settings.companyName} firmasına ait $formattedMonth dönemi personel puantaj çizelgesi, devamsızlık, fazla mesai ve net bordro hesaplamaları ekteki PDF raporunda sunulmuştur.\n\nBilgilerinize arz ederiz."
        )
    }

    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    fun getOrGeneratePdf(): File {
        val existing = generatedPdfFile
        if (existing != null && existing.exists()) return existing
        val created = PdfReportGenerator.generateMonthlyPuantajPdf(
            context = context,
            settings = settings,
            yearMonth = yearMonth,
            summaries = summaries,
            authorName = authorName
        )
        generatedPdfFile = created
        return created
    }

    fun copySummaryText() {
        val text = buildString {
            appendLine("📋 ${settings.companyName.uppercase()}")
            appendLine("🗓️ AY SONU PUANTAJ VE ÇALIŞMA RAPORU ($formattedMonth)")
            appendLine("==========================================")
            summaries.forEachIndexed { index, s ->
                val emp = s.employee
                appendLine("${index + 1}. ${emp.fullName} (${emp.department})")
                appendLine("   • Çalışılan: ${s.daysPresent} gün | Devamsız: ${s.daysAbsent} gün")
                if (s.totalOvertimeMinutes > 0) appendLine("   • Fazla Mesai: ${TimeUtils.formatMinutesToHours(s.totalOvertimeMinutes)}")
                appendLine("   💰 Net Ödenecek: ${TimeUtils.formatCurrency(s.salaryCalculation.netPayableSalary)}")
            }
            appendLine("💵 TOPLAM MAAŞ BÜTÇESİ: ${TimeUtils.formatCurrency(totalPayroll)}")
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Puantaj Özeti", text))
        Toast.makeText(context, "Puantaj metin özeti panoya kopyalandı!", Toast.LENGTH_SHORT).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(18.dp), color = c.primaryContainer, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = c.onPrimaryContainer, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Puantaj raporu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
                    Text("$formattedMonth · ${summaries.size} personel", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Kapat", tint = c.textSecondary)
                }
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Özet
                Surface(shape = RoundedCornerShape(20.dp), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            "A4 yatay, kaşe ve imzaya hazır resmi tablo",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow("Toplam çalışma", "$totalPresentDays gün")
                        KeyValueRow("Devamsızlık", "$totalAbsentDays gün", valueColor = if (totalAbsentDays > 0) c.statusAbsentFg else c.textPrimary)
                        KeyValueRow("Fazla mesai", TimeUtils.formatMinutesToHours(totalOvertimeMinutes))
                        KeyValueRow("Toplam maaş bütçesi", TimeUtils.formatCurrency(totalPayroll), valueColor = c.primary, emphasize = true)
                    }
                }

                // Sekmeler
                Surface(shape = RoundedCornerShape(18.dp), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ExportSegmentTab("PDF", Icons.Default.PictureAsPdf, selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                        ExportSegmentTab("E-posta", Icons.Default.Email, selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    }
                }

                if (selectedTab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val pdfFile = getOrGeneratePdf()
                                PdfReportGenerator.openPdf(context, pdfFile)
                                Toast.makeText(context, "PDF Raporu Açılıyor...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_pdf_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("PDF'i aç", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val pdfFile = getOrGeneratePdf()
                                PdfReportGenerator.sharePdf(context, pdfFile, "$formattedMonth Puantaj PDF Raporu")
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_pdf_btn"),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
                        ) {
                            Icon(Icons.Default.Share, null, tint = c.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Paylaş (WhatsApp, Drive…)", color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { copySummaryText() },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
                        ) {
                            Icon(Icons.Default.ContentCopy, null, tint = c.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Metin olarak kopyala", color = c.textPrimary, maxLines = 1)
                        }
                        Text(
                            "PDF boş görünürse Google Drive yerine başka bir PDF uygulamasıyla açın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = recipientEmail,
                            onValueChange = { recipientEmail = it },
                            label = { Text("Alıcı e-posta") },
                            placeholder = { Text("ornek@muhasebe.com") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailSubject,
                            onValueChange = { emailSubject = it },
                            label = { Text("Konu") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailNote,
                            onValueChange = { emailNote = it },
                            label = { Text("Mesaj") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val pdfFile = getOrGeneratePdf()
                                PdfReportGenerator.sendPdfByEmail(
                                    context = context,
                                    file = pdfFile,
                                    subject = emailSubject,
                                    body = emailNote,
                                    toEmail = recipientEmail
                                )
                                Toast.makeText(context, "E-Posta uygulaması açılıyor...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("send_email_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = c.primary),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("PDF ekli e-posta hazırla", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Kapat", color = c.textSecondary) }
        }
    )
}

@Composable
private fun ExportSegmentTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) c.surface else c.surfaceContainerLow,
        border = if (selected) BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent) else null,
        modifier = modifier.height(40.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = if (selected) c.primary else c.textSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) c.textPrimary else c.textSecondary,
                maxLines = 1
            )
        }
    }
}
