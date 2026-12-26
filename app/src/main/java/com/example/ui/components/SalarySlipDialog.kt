package com.example.ui.components

import com.example.ui.theme.LocalAppColors

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.SalaryAdjustmentEntity
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.PdfReportGenerator
import com.example.util.TimeUtils

@Composable
fun SalarySlipDialog(
    summary: MonthlyEmployeeSummary,
    settings: CompanySettingsEntity,
    yearMonth: String,
    onDismiss: () -> Unit,
    onDeleteAdjustment: ((SalaryAdjustmentEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val calc = summary.salaryCalculation
    val emp = summary.employee

    fun buildSlipText(): String = buildString {
            appendLine("📋 ${settings.companyName.uppercase()}")
            appendLine("🗓️ DÖNEM: ${TimeUtils.formatYearMonthToDisplay(yearMonth)}")
            appendLine("===============================")
            appendLine("👤 Personel: ${emp.fullName}")
            appendLine("🏢 Bölüm: ${emp.department} - ${emp.roleTitle}")
            appendLine("💼 Ücret Türü: ${emp.salaryType.title}")
            appendLine("💵 Taban Maaş: ${TimeUtils.formatCurrency(calc.baseSalary)}")
            appendLine("-------------------------------")
            appendLine("✅ Çalışılan Gün: ${summary.daysPresent} gün")
            appendLine("❌ Devamsızlık: ${summary.daysAbsent} gün (-${TimeUtils.formatCurrency(calc.absenteeismDeduction)})")
            if (summary.daysLate > 0) {
                appendLine("⏰ Geç Kalma: ${summary.daysLate} gün / ${TimeUtils.formatMinutesToHours(summary.totalLateMinutes)} (-${TimeUtils.formatCurrency(calc.lateArrivalDeduction)})")
            }
            if (summary.daysEarlyLeave > 0) {
                appendLine("🚪 Erken Çıkış: ${summary.daysEarlyLeave} gün / ${TimeUtils.formatMinutesToHours(summary.totalEarlyMinutes)} (-${TimeUtils.formatCurrency(calc.earlyLeaveDeduction)})")
            }
            if (summary.totalOvertimeMinutes > 0) {
                appendLine("⚡ Fazla Mesai: ${TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes)} (+${TimeUtils.formatCurrency(calc.overtimeEarnings)})")
            }
            if (calc.holidayExtraPay > 0) {
                appendLine("🇹🇷 Resmi Tatil Ek Ücreti (${summary.holidayWorkedDays} gün): +${TimeUtils.formatCurrency(calc.holidayExtraPay)}")
            }
            if (calc.advancesDeduction > 0) {
                appendLine("💸 Kesilen Avans: -${TimeUtils.formatCurrency(calc.advancesDeduction)}")
            }
            if (calc.bonusAdditions > 0) {
                appendLine("🎁 Prim / Ek Ödeme: +${TimeUtils.formatCurrency(calc.bonusAdditions)}")
            }
            appendLine("===============================")
            appendLine("💰 NET ÖDENECEK: ${TimeUtils.formatCurrency(calc.netPayableSalary)}")
            appendLine("===============================")
            appendLine("Tarih: ${TimeUtils.getTodayDateString()}")
        }

    fun sendSlipToWhatsApp() {
        val d = emp.phone.filter { it.isDigit() }
        val number = when {
            d.startsWith("90") && d.length == 12 -> d
            d.startsWith("0") && d.length == 11 -> "9$d"
            d.length == 10 -> "90$d"
            else -> d
        }
        val ok = try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/$number?text=" + android.net.Uri.encode(buildSlipText())))
            )
            true
        } catch (e: Exception) { false }
        if (!ok) Toast.makeText(context, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
    }

    fun shareSalarySlip() {
        val text = buildSlipText()
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Maaş Pusulasını Paylaş")
        context.startActivity(shareIntent)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("salary_slip_dialog"),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = PrimarySleek,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Maaş Pusulası", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                }
                IconButton(onClick = { shareSalarySlip() }) {
                    Icon(Icons.Default.Share, contentDescription = "Paylaş", tint = PrimarySleek)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header card
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek,
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(emp.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnPrimaryContainerSleek)
                        Text("${emp.department} • ${emp.roleTitle}", style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dönem: ${TimeUtils.formatYearMonthToDisplay(yearMonth)}", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                            Text("Taban: ${TimeUtils.formatCurrency(calc.baseSalary)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = PrimarySleek)
                        }
                    }
                }

                // Days & Attendance Breakdown
                Text("Çalışma & Puantaj Detayları", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = TextPrimarySleek)

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantSleek),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DetailRow("Çalışılan Gün", "${summary.daysPresent} Gün", StatusPresentFg)
                        DetailRow("Devamsızlık (Gelmedi)", "${summary.daysAbsent} Gün", if (summary.daysAbsent > 0) StatusAbsentFg else TextSecondarySleek)
                        DetailRow("Geç Kalma", "${summary.daysLate} Gün (${TimeUtils.formatMinutesToHours(summary.totalLateMinutes)})", if (summary.daysLate > 0) StatusLateFg else TextSecondarySleek)
                        DetailRow("Erken Çıkış", "${summary.daysEarlyLeave} Gün (${TimeUtils.formatMinutesToHours(summary.totalEarlyMinutes)})", if (summary.daysEarlyLeave > 0) StatusEarlyFg else TextSecondarySleek)
                        if (summary.daysLeavePaid > 0) DetailRow("Ücretli İzin", "${summary.daysLeavePaid} Gün", PrimarySleek)
                        if (summary.daysLeaveUnpaid > 0) DetailRow("Ücretsiz İzin", "${summary.daysLeaveUnpaid} Gün", StatusAbsentFg)
                        if (summary.daysSickReport > 0) DetailRow("Raporlu / Sağlık", "${summary.daysSickReport} Gün", LocalAppColors.current.statusEarlyFg)
                        if (summary.totalOvertimeMinutes > 0) DetailRow("Fazla Mesai", TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes), PrimarySleek)
                    }
                }

                // Financial Calculation
                Text("Ücret & Kesinti Hesabı", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = TextPrimarySleek)

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DetailRow("Taban / Hak Edilen", TimeUtils.formatCurrency(calc.baseSalary), TextPrimarySleek)

                        if (calc.absenteeismDeduction > 0) {
                            DetailRow("Devamsızlık Kesintisi", "-${TimeUtils.formatCurrency(calc.absenteeismDeduction)}", StatusAbsentFg)
                        }
                        if (calc.unpaidLeaveDeduction > 0) {
                            DetailRow("Ücretsiz İzin Kesintisi", "-${TimeUtils.formatCurrency(calc.unpaidLeaveDeduction)}", StatusAbsentFg)
                        }
                        if (calc.lateArrivalDeduction > 0) {
                            DetailRow("Geç Kalma Kesintisi", "-${TimeUtils.formatCurrency(calc.lateArrivalDeduction)}", StatusLateFg)
                        }
                        if (calc.earlyLeaveDeduction > 0) {
                            DetailRow("Erken Çıkış Kesintisi", "-${TimeUtils.formatCurrency(calc.earlyLeaveDeduction)}", StatusEarlyFg)
                        }
                        if (calc.overtimeEarnings > 0) {
                            DetailRow("Fazla Mesai Kazancı (+%50)", "+${TimeUtils.formatCurrency(calc.overtimeEarnings)}", PrimarySleek)
                        }
                        if (calc.holidayExtraPay > 0 || summary.holidayWorkedDays > 0) {
                            DetailRow("Resmi Tatil Ek Ücreti (md.47)", "+${TimeUtils.formatCurrency(calc.holidayExtraPay)}", StatusPresentFg)
                        }
                        if (calc.advancesDeduction > 0) {
                            DetailRow("Avans Kesintisi", "-${TimeUtils.formatCurrency(calc.advancesDeduction)}", StatusAbsentFg)
                        }
                        if (calc.bonusAdditions > 0) {
                            DetailRow("Prim / Ek Ödeme", "+${TimeUtils.formatCurrency(calc.bonusAdditions)}", PrimarySleek)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = OutlineSleek.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("NET ÖDENECEK MAAŞ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = TextPrimarySleek)
                            Text(
                                TimeUtils.formatCurrency(calc.netPayableSalary),
                                fontWeight = FontWeight.Bold,
                                color = PrimarySleek,
                                fontSize = 17.sp
                            )
                        }
                    }
                }

                // Adjustments list (Avans / Prim list)
                if (summary.adjustments.isNotEmpty()) {
                    Text("Bu Ayın Ek Ödeme ve Avansları", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                    summary.adjustments.forEach { adj ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(adj.type.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
                                if (adj.note.isNotBlank()) {
                                    Text(adj.note, style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                                }
                            }
                            Text(
                                (if (adj.type.isDeduction) "-" else "+") + TimeUtils.formatCurrency(adj.amount),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (adj.type.isDeduction) StatusAbsentFg else PrimarySleek
                            )
                            if (onDeleteAdjustment != null) {
                                IconButton(
                                    onClick = { onDeleteAdjustment(adj) }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Ek ödemeyi veya avansı sil", tint = TextSecondarySleek, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                if (emp.phone.filter { it.isDigit() }.length >= 10) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { sendSlipToWhatsApp() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1FA855)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("slip_whatsapp_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${emp.fullName.substringBefore(' ')} adlı işçiye WhatsApp'tan gönder", fontSize = 13.sp, maxLines = 2)
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            val pdfFile = PdfReportGenerator.generateSalarySlipPdf(
                                context = context,
                                settings = settings,
                                yearMonth = yearMonth,
                                summary = summary
                            )
                            val subject = "Maaş Pusulası (${TimeUtils.formatYearMonthToDisplay(yearMonth)}) - ${emp.fullName}"
                            val body = "Sayın ${emp.fullName},\n\n${settings.companyName} bünyesinde ${TimeUtils.formatYearMonthToDisplay(yearMonth)} dönemine ait hesaplanan maaş pusulanız ekte bilgilerinize sunulmuştur.\n\nNet Ödenecek: ${TimeUtils.formatCurrency(calc.netPayableSalary)}"
                            PdfReportGenerator.sendPdfByEmail(context, pdfFile, subject, body)
                            Toast.makeText(context, "E-Posta uygulaması açılıyor...", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Hata: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("E-Posta", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        try {
                            val pdfFile = PdfReportGenerator.generateSalarySlipPdf(
                                context = context,
                                settings = settings,
                                yearMonth = yearMonth,
                                summary = summary
                            )
                            PdfReportGenerator.openPdf(context, pdfFile)
                            Toast.makeText(context, "PDF Açılıyor...", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Hata: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF İndir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Kapat", color = TextSecondarySleek) }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

