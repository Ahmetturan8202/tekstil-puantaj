package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFColor
import org.apache.poi.xssf.usermodel.XSSFFont
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelReportGenerator {

    /**
     * Generates a fully styled, official Microsoft Excel (.xlsx) workbook
     * containing complete Puantaj (attendance/absenteeism/overtime) and
     * Financial (base salary, advances, deductions, net payable) records.
     */
    fun generateMonthlyPuantajExcel(
        context: Context,
        settings: CompanySettingsEntity,
        yearMonth: String,
        summaries: List<MonthlyEmployeeSummary>
    ): File {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Maaş ve Puantaj İcmali")

        // Helper fonts
        val titleFont = workbook.createFont().apply {
            bold = true
            fontHeightInPoints = 16.toShort()
            color = IndexedColors.WHITE.index
        }

        val subTitleFont = workbook.createFont().apply {
            bold = true
            fontHeightInPoints = 11.toShort()
            color = IndexedColors.WHITE.index
        }

        val headerFont = workbook.createFont().apply {
            bold = true
            fontHeightInPoints = 10.toShort()
            color = IndexedColors.WHITE.index
        }

        val dataFont = workbook.createFont().apply {
            fontHeightInPoints = 10.toShort()
        }

        val totalFont = workbook.createFont().apply {
            bold = true
            fontHeightInPoints = 11.toShort()
            color = IndexedColors.DARK_GREEN.index
        }

        // Title Style (Banner)
        val titleStyle = workbook.createCellStyle().apply {
            setFont(titleFont)
            fillForegroundColor = IndexedColors.DARK_GREEN.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
        }

        val subTitleStyle = workbook.createCellStyle().apply {
            setFont(subTitleFont)
            fillForegroundColor = IndexedColors.SEA_GREEN.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
        }

        // Header Style
        val headerStyle = workbook.createCellStyle().apply {
            setFont(headerFont)
            fillForegroundColor = IndexedColors.DARK_TEAL.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
        }

        // Normal Data Cell Styles
        val textCellStyle = workbook.createCellStyle().apply {
            setFont(dataFont)
            alignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.HAIR
            borderBottom = BorderStyle.HAIR
            borderLeft = BorderStyle.HAIR
            borderRight = BorderStyle.HAIR
        }

        val centerCellStyle = workbook.createCellStyle().apply {
            setFont(dataFont)
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.HAIR
            borderBottom = BorderStyle.HAIR
            borderLeft = BorderStyle.HAIR
            borderRight = BorderStyle.HAIR
        }

        val numberFormat = workbook.createDataFormat().getFormat("#,##0.00 ₺")

        val currencyCellStyle = workbook.createCellStyle().apply {
            setFont(dataFont)
            dataFormat = numberFormat
            alignment = HorizontalAlignment.RIGHT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.HAIR
            borderBottom = BorderStyle.HAIR
            borderLeft = BorderStyle.HAIR
            borderRight = BorderStyle.HAIR
        }

        // Total Row Style
        val totalLabelStyle = workbook.createCellStyle().apply {
            setFont(totalFont)
            fillForegroundColor = IndexedColors.LIGHT_TURQUOISE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.RIGHT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.MEDIUM
            borderBottom = BorderStyle.DOUBLE
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
        }

        val totalCurrencyStyle = workbook.createCellStyle().apply {
            setFont(totalFont)
            dataFormat = numberFormat
            fillForegroundColor = IndexedColors.LIGHT_TURQUOISE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.RIGHT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.MEDIUM
            borderBottom = BorderStyle.DOUBLE
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
        }

        val totalCenterStyle = workbook.createCellStyle().apply {
            setFont(totalFont)
            fillForegroundColor = IndexedColors.LIGHT_TURQUOISE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.MEDIUM
            borderBottom = BorderStyle.DOUBLE
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
        }

        var rowNum = 0

        // Row 0: Company Name Title
        val rowCompany = sheet.createRow(rowNum++)
        rowCompany.heightInPoints = 28f
        val cellComp = rowCompany.createCell(0)
        cellComp.setCellValue(settings.companyName.ifBlank { "TEKSTİL ATÖLYESİ" }.uppercase(Locale("tr", "TR")))
        cellComp.cellStyle = titleStyle

        // Row 1: Subtitle & Period
        val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)
        val todayStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date())
        val rowSub = sheet.createRow(rowNum++)
        rowSub.heightInPoints = 22f
        val cellSub = rowSub.createCell(0)
        cellSub.setCellValue("RESMİ AYLIK PUANTAJ VE MAAŞ İCMAL BORDROSU | DÖNEM: $formattedMonth | RAPOR: $todayStr")
        cellSub.cellStyle = subTitleStyle

        // Row 2: Empty Spacer
        sheet.createRow(rowNum++).heightInPoints = 8f

        // Row 3: Column Headers
        val headers = listOf(
            "No",
            "Personel Adı Soyadı",
            "T.C. Kimlik No",
            "Departman / Görev",
            "Geldiği Gün",
            "Devamsız (Gün)",
            "İzin/Rapor (Gün)",
            "Fazla Mesai (Saat)",
            "Resmi Tatil (Gün)",
            "Taban Maaş",
            "Mesai Kazancı",
            "Resmi Tatil Ek Ücreti",
            "Alınan Avans",
            "Kesintiler",
            "Net Ödenecek Maaş",
            "Ödeme Durumu"
        )

        val headerRow = sheet.createRow(rowNum++)
        headerRow.heightInPoints = 26f
        headers.forEachIndexed { index, headerText ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(headerText)
            cell.cellStyle = headerStyle
        }

        // Data Rows
        summaries.forEachIndexed { index, summary ->
            val dataRow = sheet.createRow(rowNum++)
            dataRow.heightInPoints = 20f

            // 0. No
            dataRow.createCell(0).apply {
                setCellValue((index + 1).toDouble())
                cellStyle = centerCellStyle
            }

            // 1. Personel Adı
            dataRow.createCell(1).apply {
                setCellValue(summary.employee.fullName)
                cellStyle = textCellStyle
            }

            // 2. TC Kimlik
            dataRow.createCell(2).apply {
                setCellValue(summary.employee.nationalId.ifBlank { "-" })
                cellStyle = centerCellStyle
            }

            // 3. Departman
            dataRow.createCell(3).apply {
                setCellValue(summary.employee.department.ifBlank { "Genel" })
                cellStyle = textCellStyle
            }

            // 4. Geldiği Gün
            dataRow.createCell(4).apply {
                setCellValue(summary.daysPresent.toDouble())
                cellStyle = centerCellStyle
            }

            // 5. Devamsız Gün
            dataRow.createCell(5).apply {
                setCellValue(summary.daysAbsent.toDouble())
                cellStyle = centerCellStyle
            }

            // 6. İzin / Rapor Gün
            dataRow.createCell(6).apply {
                val leaveDays = summary.daysLeavePaid + summary.daysSickReport + summary.daysLeaveUnpaid
                setCellValue(leaveDays.toDouble())
                cellStyle = centerCellStyle
            }

            // 7. Fazla Mesai Saat
            dataRow.createCell(7).apply {
                val hours = summary.totalOvertimeMinutes / 60.0
                setCellValue(String.format(Locale.US, "%.1f sa", hours))
                cellStyle = centerCellStyle
            }

            // 8. Resmi Tatil Çalışma Günü
            dataRow.createCell(8).apply {
                setCellValue(summary.salaryCalculation.holidayWorkedDays)
                cellStyle = centerCellStyle
            }

            // 9. Taban Maaş
            dataRow.createCell(9).apply {
                setCellValue(summary.salaryCalculation.baseSalary)
                cellStyle = currencyCellStyle
            }

            // 10. Mesai Kazancı
            dataRow.createCell(10).apply {
                setCellValue(summary.salaryCalculation.overtimeEarnings)
                cellStyle = currencyCellStyle
            }

            // 11. Resmi Tatil Ek Ücreti
            dataRow.createCell(11).apply {
                setCellValue(summary.salaryCalculation.holidayExtraPay)
                cellStyle = currencyCellStyle
            }

            // 12. Alınan Avans
            dataRow.createCell(12).apply {
                setCellValue(summary.salaryCalculation.advancesDeduction)
                cellStyle = currencyCellStyle
            }

            // 13. Kesintiler
            dataRow.createCell(13).apply {
                val otherDeductions = summary.salaryCalculation.totalDeductions - summary.salaryCalculation.advancesDeduction
                setCellValue(otherDeductions.coerceAtLeast(0.0))
                cellStyle = currencyCellStyle
            }

            // 14. Net Ödenecek Maaş
            dataRow.createCell(14).apply {
                setCellValue(summary.salaryCalculation.netPayableSalary)
                cellStyle = currencyCellStyle
            }

            // 15. Ödeme Durumu
            dataRow.createCell(15).apply {
                setCellValue(if (summary.isSalaryPaid) "ÖDENDİ" else "BEKLİYOR")
                cellStyle = centerCellStyle
            }
        }

        // Totals Row
        val totalRow = sheet.createRow(rowNum++)
        totalRow.heightInPoints = 25f

        totalRow.createCell(0).apply {
            setCellValue("")
            cellStyle = totalLabelStyle
        }

        totalRow.createCell(1).apply {
            setCellValue("GENEL TOPLAM (${summaries.size} Personel)")
            cellStyle = totalLabelStyle
        }

        totalRow.createCell(2).apply {
            setCellValue("")
            cellStyle = totalLabelStyle
        }

        totalRow.createCell(3).apply {
            setCellValue("")
            cellStyle = totalLabelStyle
        }

        // Toplam Gelinen Gün
        totalRow.createCell(4).apply {
            setCellValue(summaries.sumOf { it.daysPresent }.toDouble())
            cellStyle = totalCenterStyle
        }

        // Toplam Devamsız Gün
        totalRow.createCell(5).apply {
            setCellValue(summaries.sumOf { it.daysAbsent }.toDouble())
            cellStyle = totalCenterStyle
        }

        // Toplam İzin/Rapor
        totalRow.createCell(6).apply {
            val totalLeave = summaries.sumOf { it.daysLeavePaid + it.daysSickReport + it.daysLeaveUnpaid }
            setCellValue(totalLeave.toDouble())
            cellStyle = totalCenterStyle
        }

        // Toplam Fazla Mesai
        totalRow.createCell(7).apply {
            val totalOtHours = summaries.sumOf { it.totalOvertimeMinutes } / 60.0
            setCellValue(String.format(Locale.US, "%.1f sa", totalOtHours))
            cellStyle = totalCenterStyle
        }

        // Toplam Resmi Tatil Çalışma Günü
        totalRow.createCell(8).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.holidayWorkedDays })
            cellStyle = totalCenterStyle
        }

        // Toplam Taban Maaş
        totalRow.createCell(9).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.baseSalary })
            cellStyle = totalCurrencyStyle
        }

        // Toplam Mesai Kazancı
        totalRow.createCell(10).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.overtimeEarnings })
            cellStyle = totalCurrencyStyle
        }

        // Toplam Resmi Tatil Ek Ücreti
        totalRow.createCell(11).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.holidayExtraPay })
            cellStyle = totalCurrencyStyle
        }

        // Toplam Avanslar
        totalRow.createCell(12).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.advancesDeduction })
            cellStyle = totalCurrencyStyle
        }

        // Toplam Kesintiler
        totalRow.createCell(13).apply {
            val totalOtherDeductions = summaries.sumOf { it.salaryCalculation.totalDeductions - it.salaryCalculation.advancesDeduction }
            setCellValue(totalOtherDeductions.coerceAtLeast(0.0))
            cellStyle = totalCurrencyStyle
        }

        // Toplam Net Ödenecek Maaş
        totalRow.createCell(14).apply {
            setCellValue(summaries.sumOf { it.salaryCalculation.netPayableSalary })
            cellStyle = totalCurrencyStyle
        }

        totalRow.createCell(15).apply {
            val paidCount = summaries.count { it.isSalaryPaid }
            setCellValue("$paidCount/${summaries.size} Ödendi")
            cellStyle = totalCenterStyle
        }

        // Auto-fit column widths
        headers.indices.forEach { col ->
            sheet.autoSizeColumn(col)
            // Ensure minimum comfortable padding
            val currentWidth = sheet.getColumnWidth(col)
            sheet.setColumnWidth(col, maxOf(currentWidth + 1200, 3200))
        }

        // Save to file in cache directory
        val outputDir = File(context.cacheDir, "reports")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val safeMonth = yearMonth.replace("-", "_")
        val fileName = "Puantaj_Maas_Icmali_${safeMonth}.xlsx"
        val outputFile = File(outputDir, fileName)

        FileOutputStream(outputFile).use { fos ->
            workbook.write(fos)
        }
        workbook.close()

        return outputFile
    }

    /**
     * Shares the generated Excel (.xlsx) file via Android Intent.ACTION_SEND
     * to WhatsApp, Email, Drive, etc.
     */
    fun shareExcel(context: Context, file: File, title: String = "Maaş ve Puantaj İcmali (Excel)") {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title ekte yer almaktadır.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "$title Paylaş (WhatsApp, E-Posta)")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Excel paylaşılırken hata oluştu: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
