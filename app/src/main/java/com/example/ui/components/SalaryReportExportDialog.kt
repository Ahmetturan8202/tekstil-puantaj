package com.example.ui.components

import com.example.ui.theme.LocalAppColors

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.ExcelReportGenerator
import com.example.util.NumberFormatUtils
import com.example.util.PdfReportGenerator
import com.example.util.TimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SalaryReportExportDialog(
    settings: CompanySettingsEntity,
    yearMonth: String,
    summaries: List<MonthlyEmployeeSummary>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)

    var isGeneratingPdf by remember { mutableStateOf(false) }
    var isGeneratingExcel by remember { mutableStateOf(false) }

    val totalNetPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
    val totalAdvances = summaries.sumOf { it.salaryCalculation.advancesDeduction }
    val totalPresentDays = summaries.sumOf { it.daysPresent }
    val totalOvertimeMinutes = summaries.sumOf { it.totalOvertimeMinutes }

    AlertDialog(
        onDismissRequest = {
            if (!isGeneratingPdf && !isGeneratingExcel) onDismiss()
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PrimaryContainerSleek, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            tint = PrimarySleek,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Rapor Çıktısı Al",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "$formattedMonth İcmal & Puantaj",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_export_dialog_btn")
                ) {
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
                // Info Banner
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = settings.companyName.ifBlank { "Atölye Puantaj" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = "${summaries.size} Personel",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimarySleek
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Toplam Net Bütçe:",
                                fontSize = 12.sp,
                                color = TextSecondarySleek
                            )
                            Text(
                                text = NumberFormatUtils.formatCurrency(totalNetPayroll),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LocalAppColors.current.tertiary
                            )
                        }
                        if (totalAdvances > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Toplam Kesilen Avans:",
                                    fontSize = 11.5.sp,
                                    color = TextSecondarySleek
                                )
                                Text(
                                    text = NumberFormatUtils.formatCurrency(totalAdvances),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalAppColors.current.accentAmber
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.3f))

                // OPTION 1: RESMİ PDF RAPORU
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, LocalAppColors.current.statusAbsentFg.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(LocalAppColors.current.statusAbsentBg, MaterialTheme.shapes.extraSmall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.statusAbsentFg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Resmi PDF Bordro Raporu",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = "A4 Yatay Tablo, Kaşe/İmza Alanlı Resmi Belge",
                                    fontSize = 11.sp,
                                    color = TextSecondarySleek
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                isGeneratingPdf = true
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        val pdfFile = PdfReportGenerator.generateMonthlyPuantajPdf(
                                            context = context,
                                            settings = settings,
                                            yearMonth = yearMonth,
                                            summaries = summaries
                                        )
                                        withContext(Dispatchers.Main) {
                                            isGeneratingPdf = false
                                            PdfReportGenerator.sharePdf(
                                                context = context,
                                                file = pdfFile,
                                                title = "${settings.companyName} $formattedMonth Maaş ve Puantaj Raporu (PDF)"
                                            )
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            isGeneratingPdf = false
                                            Toast.makeText(context, "PDF oluşturulamadı: ${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isGeneratingPdf && !isGeneratingExcel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_share_pdf_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.statusAbsentFg),
                            shape = MaterialTheme.shapes.small
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("PDF Hazırlanıyor...", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("PDF Oluştur & Paylaş (WhatsApp/E-Posta)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // OPTION 2: RESMİ EXCEL (XLSX) TABLOSU
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, LocalAppColors.current.tertiary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(LocalAppColors.current.statusPresentBg, MaterialTheme.shapes.extraSmall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.TableView,
                                    contentDescription = null,
                                    tint = LocalAppColors.current.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Resmi Excel (XLSX) Tablosu",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = TextPrimarySleek
                                )
                                Text(
                                    text = "Apache POI ile Puantaj, Mesai, Avans ve Maaş Tablosu",
                                    fontSize = 11.sp,
                                    color = TextSecondarySleek
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                isGeneratingExcel = true
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        val excelFile = ExcelReportGenerator.generateMonthlyPuantajExcel(
                                            context = context,
                                            settings = settings,
                                            yearMonth = yearMonth,
                                            summaries = summaries
                                        )
                                        withContext(Dispatchers.Main) {
                                            isGeneratingExcel = false
                                            ExcelReportGenerator.shareExcel(
                                                context = context,
                                                file = excelFile,
                                                title = "${settings.companyName} $formattedMonth Maaş ve Puantaj İcmali (Excel)"
                                            )
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            isGeneratingExcel = false
                                            Toast.makeText(context, "Excel oluşturulamadı: ${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isGeneratingPdf && !isGeneratingExcel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_share_excel_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.tertiary),
                            shape = MaterialTheme.shapes.small
                        ) {
                            if (isGeneratingExcel) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Excel Hazırlanıyor...", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Excel (XLSX) Oluştur & Paylaş (WhatsApp)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("dismiss_export_dialog_btn")
            ) {
                Text("Kapat", fontWeight = FontWeight.Medium)
            }
        },
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.testTag("salary_report_export_dialog")
    )
}
