package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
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
    val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)
    val totalPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalPresentDays = summaries.sumOf { it.daysPresent }
    val totalAbsentDays = summaries.sumOf { it.daysAbsent }
    val totalOvertimeMinutes = summaries.sumOf { it.totalOvertimeMinutes }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: PDF İndir & Paylaş, 1: E-Posta Gönder
    var recipientEmail by remember { mutableStateOf(userEmail ?: "muhasebe@${settings.companyName.lowercase().replace(" ", "")}.com") }
    var emailSubject by remember { mutableStateOf("Aylık Puantaj ve Bordro Raporu ($formattedMonth) - ${settings.companyName}") }
    var emailNote by remember {
        mutableStateOf(
            "Sayın Yetkili,\n\n${settings.companyName} firmasına ait $formattedMonth dönemi personel puantaj çizelgesi, devamsızlık, fazla mesai ve net bordro hesaplamaları ekteki PDF raporunda sunulmuştur.\n\nBilgilerinize arz ederiz."
        )
    }

    // Lazy generation of PDF File
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    fun getOrGeneratePdf(): File {
        val existing = generatedPdfFile
        if (existing != null && existing.exists()) {
            return existing
        }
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryContainerSleek,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = PrimarySleek,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Puantaj PDF & Rapor",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "$formattedMonth • ${summaries.size} Personel",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextSecondarySleek)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // PDF Summary Card
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "A4 Yatay Resmi Puantaj Belgesi",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = StatusPresentBg
                            ) {
                                Text(
                                    text = "PDF FORMATI",
                                    color = StatusPresentFg,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "Personel devamsızlıkları, gecikme ve erken çıkış kesintileri, fazla mesai saatleri ve net ödenecek maaşların kaşe/imzaya hazır resmi tablosu.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = TextSecondarySleek
                        )

                        HorizontalDivider(color = OutlineSleek.copy(alpha = 0.3f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Toplam Çalışma", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
                                Text("$totalPresentDays Gün", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                            }
                            Column {
                                Text("Fazla Mesai", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
                                Text(TimeUtils.formatMinutesToHours(totalOvertimeMinutes), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimarySleek)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Toplam Maaş Bütçesi", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek, fontSize = 10.sp)
                                Text(TimeUtils.formatCurrency(totalPayroll), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = PrimarySleek)
                            }
                        }
                    }
                }

                // Tab Switcher (0: İndir / Paylaş, 1: E-Posta)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceVariantSleek,
                    modifier = Modifier.clip(MaterialTheme.shapes.small)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("PDF İndir & Paylaş", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("E-Posta Gönder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                if (selectedTab == 0) {
                    // PDF Download / Open / Share Actions
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val pdfFile = getOrGeneratePdf()
                                PdfReportGenerator.openPdf(context, pdfFile)
                                Toast.makeText(context, "PDF Raporu Açılıyor...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_pdf_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PDF Raporunu Aç / İndir", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val pdfFile = getOrGeneratePdf()
                                PdfReportGenerator.sharePdf(context, pdfFile, "$formattedMonth Puantaj PDF Raporu")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("share_pdf_btn"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PDF'yi Paylaş (WhatsApp, Drive vb.)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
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
                                val clip = ClipData.newPlainText("Puantaj Özeti", text)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Puantaj metin özeti panoya kopyalandı!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Metin Olarak Panoya Kopyala", fontSize = 12.5.sp)
                        }
                    }
                } else {
                    // Email Sending Form
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = recipientEmail,
                            onValueChange = { recipientEmail = it },
                            label = { Text("Alıcı E-Posta Adresi") },
                            placeholder = { Text("ornek@muhasebe.com") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = emailSubject,
                            onValueChange = { emailSubject = it },
                            label = { Text("Konu") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = emailNote,
                            onValueChange = { emailNote = it },
                            label = { Text("E-Posta Mesajı") },
                            minLines = 3,
                            maxLines = 5,
                            shape = MaterialTheme.shapes.small,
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_email_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("E-Posta Gönder (PDF Ekli)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat", color = TextSecondarySleek)
            }
        }
    )
}
