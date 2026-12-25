package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.MonthlyEmployeeSummary
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH_LANDSCAPE = 842
    private const val PAGE_HEIGHT_LANDSCAPE = 595

    private const val PAGE_WIDTH_PORTRAIT = 595
    private const val PAGE_HEIGHT_PORTRAIT = 842

    /**
     * Generates a multi-page A4 Landscape PDF for the Monthly Puantaj & Payroll report.
     */
    fun generateMonthlyPuantajPdf(
        context: Context,
        settings: CompanySettingsEntity,
        yearMonth: String,
        summaries: List<MonthlyEmployeeSummary>,
        authorName: String? = null
    ): File {
        val pdfDocument = PdfDocument()
        val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)
        val todayStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr-TR")).format(Date())

        val rowsPerPage = 11
        val totalPages = maxOf(1, (summaries.size + rowsPerPage - 1) / rowsPerPage)

        val totalPresentDays = summaries.sumOf { it.daysPresent }
        val totalAbsentDays = summaries.sumOf { it.daysAbsent }
        val totalLateMinutes = summaries.sumOf { it.totalLateMinutes }
        val totalOvertimeMinutes = summaries.sumOf { it.totalOvertimeMinutes }
        val totalBasePayroll = summaries.sumOf { it.salaryCalculation.baseSalary }
        val totalNetPayroll = summaries.sumOf { it.salaryCalculation.netPayableSalary }
        val totalDeductions = summaries.sumOf { it.salaryCalculation.totalDeductions }
        val totalHolidayExtra = summaries.sumOf { it.salaryCalculation.holidayExtraPay }

        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_LANDSCAPE, PAGE_HEIGHT_LANDSCAPE, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val isLastPage = pageIndex == totalPages - 1

            // 1. Draw Top Header Bar
            drawLandscapeHeader(
                canvas = canvas,
                paint = paint,
                companyName = settings.companyName,
                formattedMonth = formattedMonth,
                todayStr = todayStr,
                pageNumber = pageIndex + 1,
                totalPages = totalPages
            )

            // 2. On Page 1, draw KPI Summary Boxes
            var tableTopY = 70f
            if (pageIndex == 0) {
                drawKpiBoxes(
                    canvas = canvas,
                    paint = paint,
                    topY = 70f,
                    employeeCount = summaries.size,
                    totalPresentDays = totalPresentDays,
                    totalAbsentDays = totalAbsentDays,
                    totalOvertimeMinutes = totalOvertimeMinutes,
                    totalLateMinutes = totalLateMinutes,
                    totalNetPayroll = totalNetPayroll
                )
                tableTopY = 135f
            }

            // 3. Draw Table Header
            val tableBottomY = drawLandscapeTable(
                canvas = canvas,
                paint = paint,
                startY = tableTopY,
                summaries = summaries,
                pageIndex = pageIndex,
                rowsPerPage = rowsPerPage
            )

            // 4. On the Last Page, Draw Grand Totals and Signatures
            if (isLastPage) {
                drawTotalsAndSignatures(
                    canvas = canvas,
                    paint = paint,
                    startY = tableBottomY + 12f,
                    totalBasePayroll = totalBasePayroll,
                    totalHolidayExtra = totalHolidayExtra,
                    totalDeductions = totalDeductions,
                    totalNetPayroll = totalNetPayroll,
                    authorName = authorName ?: "Atölye Sorumlusu / İK",
                    companyName = settings.companyName
                )
            } else {
                // Draw bottom page note
                paint.color = Color.rgb(120, 140, 160)
                paint.textSize = 9f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                canvas.drawText("Puantaj listesi sonraki sayfada devam etmektedir...", 40f, PAGE_HEIGHT_LANDSCAPE - 25f, paint)
            }

            // Bottom brand footer
            paint.color = Color.rgb(160, 175, 190)
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("Tekstil Vardiya, Puantaj & Bordro Otomasyon Sistemi tarafından üretilmiştir.", 40f, PAGE_HEIGHT_LANDSCAPE - 12f, paint)
            val pageNumText = "Sayfa ${pageIndex + 1} / $totalPages"
            canvas.drawText(pageNumText, PAGE_WIDTH_LANDSCAPE - 40f - paint.measureText(pageNumText), PAGE_HEIGHT_LANDSCAPE - 12f, paint)

            pdfDocument.finishPage(page)
        }

        // Write to cache/reports file
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val sanitizedMonth = yearMonth.replace("-", "_")
        val outputFile = File(reportsDir, "Puantaj_Raporu_${sanitizedMonth}.pdf")
        
        val outputStream = FileOutputStream(outputFile)
        pdfDocument.writeTo(outputStream)
        outputStream.flush()
        outputStream.close()
        pdfDocument.close()

        return outputFile
    }

    /**
     * Generates a single A4 Portrait PDF for an Employee's Salary Slip (Ücret Pusulası).
     */
    fun generateSalarySlipPdf(
        context: Context,
        settings: CompanySettingsEntity,
        yearMonth: String,
        summary: MonthlyEmployeeSummary,
        authorName: String? = null
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PORTRAIT, PAGE_HEIGHT_PORTRAIT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val emp = summary.employee
        val calc = summary.salaryCalculation
        val formattedMonth = TimeUtils.formatYearMonthToDisplay(yearMonth)
        val todayStr = SimpleDateFormat("dd.MM.yyyy", Locale.forLanguageTag("tr-TR")).format(Date())

        // Header Background
        paint.color = Color.rgb(24, 43, 73)
        canvas.drawRect(0f, 0f, PAGE_WIDTH_PORTRAIT.toFloat(), 75f, paint)

        // Header Title
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 15f
        canvas.drawText(settings.companyName.uppercase(), 30f, 32f, paint)

        paint.textSize = 12f
        paint.color = Color.rgb(200, 225, 255)
        canvas.drawText("AYLIK ÜCRET PUSULASI & BORDRO BİLGİLENDİRME FORMU", 30f, 50f, paint)

        paint.textSize = 9.5f
        paint.color = Color.rgb(230, 235, 245)
        canvas.drawText("4857 Sayılı İş Kanunu Madde 37 Uyarınca Düzenlenmiştir", 30f, 65f, paint)

        val dateText = "Dönem: $formattedMonth | Tarih: $todayStr"
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(dateText, PAGE_WIDTH_PORTRAIT - 30f - paint.measureText(dateText), 35f, paint)

        var curY = 95f

        // Employee Info Card Box
        paint.color = Color.rgb(245, 248, 252)
        val empCardRect = RectF(30f, curY, PAGE_WIDTH_PORTRAIT - 30f, curY + 75f)
        canvas.drawRoundRect(empCardRect, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(210, 222, 235)
        canvas.drawRoundRect(empCardRect, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        // Employee Info Text inside Box
        paint.color = Color.rgb(30, 41, 59)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 11.5f
        canvas.drawText("PERSONEL BİLGİLERİ", 45f, curY + 20f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 10f
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Adı Soyadı: ", 45f, curY + 40f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(emp.fullName, 115f, curY + 40f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Bölüm / Görev: ", 45f, curY + 60f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText("${emp.department} • ${emp.roleTitle}", 125f, curY + 60f, paint)

        // Right side of Employee Box
        val col2X = 310f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Hesap / Ücret Tipi: ", col2X, curY + 40f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(emp.salaryType.title, col2X + 105f, curY + 40f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Taban Ücret: ", col2X, curY + 60f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(13, 148, 136)
        canvas.drawText(TimeUtils.formatCurrency(emp.baseSalary), col2X + 75f, curY + 60f, paint)

        curY += 90f

        // Attendance Stats Grid Box
        paint.color = Color.rgb(241, 245, 249)
        val statsRect = RectF(30f, curY, PAGE_WIDTH_PORTRAIT - 30f, curY + 60f)
        canvas.drawRoundRect(statsRect, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawRoundRect(statsRect, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        // Attendance stats columns
        val statsItemWidth = (PAGE_WIDTH_PORTRAIT - 60f) / 4f
        drawSlipStatCol(canvas, paint, 30f, curY, statsItemWidth, "ÇALIŞILAN GÜN", "${summary.daysPresent} Gün", Color.rgb(22, 101, 52))
        drawSlipStatCol(canvas, paint, 30f + statsItemWidth, curY, statsItemWidth, "DEVAMSIZLIK", "${summary.daysAbsent} Gün", if (summary.daysAbsent > 0) Color.rgb(185, 28, 28) else Color.rgb(71, 85, 105))
        drawSlipStatCol(canvas, paint, 30f + statsItemWidth * 2, curY, statsItemWidth, "GEÇ KALMA", "${TimeUtils.formatMinutesToHours(summary.totalLateMinutes)} (${summary.daysLate} gün)", if (summary.daysLate > 0) Color.rgb(194, 65, 12) else Color.rgb(71, 85, 105))
        drawSlipStatCol(canvas, paint, 30f + statsItemWidth * 3, curY, statsItemWidth, "FAZLA MESAİ", TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes), if (summary.totalOvertimeMinutes > 0) Color.rgb(13, 148, 136) else Color.rgb(71, 85, 105))

        curY += 75f

        // Detailed Earnings and Deductions Table
        curY = drawSalarySlipBreakdown(canvas, paint, curY, summary)

        // Signatures Box
        val signY = PAGE_HEIGHT_PORTRAIT - 120f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(203, 213, 225)
        
        // Employer Signature Box
        val employerSignRect = RectF(30f, signY, (PAGE_WIDTH_PORTRAIT / 2f) - 10f, signY + 80f)
        canvas.drawRoundRect(employerSignRect, 6f, 6f, paint)

        // Employee Signature Box
        val employeeSignRect = RectF((PAGE_WIDTH_PORTRAIT / 2f) + 10f, signY, PAGE_WIDTH_PORTRAIT - 30f, signY + 80f)
        canvas.drawRoundRect(employeeSignRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(30, 41, 59)
        canvas.drawText("TEBLİĞ EDEN / İŞVEREN YETKİLİSİ", 45f, signY + 18f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(100, 116, 139)
        canvas.drawText("${settings.companyName} - Kaşe / İmza", 45f, signY + 34f, paint)

        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(30, 41, 59)
        canvas.drawText("TEBELLÜĞ EDEN / ÇALIŞAN", (PAGE_WIDTH_PORTRAIT / 2f) + 25f, signY + 18f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(100, 116, 139)
        canvas.drawText("${emp.fullName} - İmza", (PAGE_WIDTH_PORTRAIT / 2f) + 25f, signY + 34f, paint)
        canvas.drawText("Yukarıdaki hesap pusulasını eksiksiz teslim aldım.", (PAGE_WIDTH_PORTRAIT / 2f) + 25f, signY + 70f, paint)

        // Bottom footer
        paint.color = Color.rgb(148, 163, 184)
        paint.textSize = 8f
        canvas.drawText("Tekstil Atölye ve Fabrika Puantaj Sistemi ile elektronik olarak oluşturulmuştur.", 30f, PAGE_HEIGHT_PORTRAIT - 15f, paint)

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val sanitizedName = emp.fullName.replace(" ", "_").replace(Regex("[^a-zA-Z0-9_]"), "")
        val outputFile = File(reportsDir, "Maas_Pusulasi_${sanitizedName}_${yearMonth}.pdf")

        val outputStream = FileOutputStream(outputFile)
        pdfDocument.writeTo(outputStream)
        outputStream.flush()
        outputStream.close()
        pdfDocument.close()

        return outputFile
    }

    private fun drawLandscapeHeader(
        canvas: Canvas,
        paint: Paint,
        companyName: String,
        formattedMonth: String,
        todayStr: String,
        pageNumber: Int,
        totalPages: Int
    ) {
        // Dark blue top band
        paint.color = Color.rgb(15, 30, 54)
        canvas.drawRect(0f, 0f, PAGE_WIDTH_LANDSCAPE.toFloat(), 58f, paint)

        // Company Name
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 15f
        canvas.drawText(companyName.uppercase(), 40f, 26f, paint)

        // Subtitle
        paint.color = Color.rgb(186, 215, 248)
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("AYLIK PERSONEL PUANTAJ, DEVAMSIZLIK & BORDRO HESAPLAMA RAPORU", 40f, 44f, paint)

        // Right side info: Month badge & date
        paint.color = Color.rgb(13, 148, 136)
        val badgeRect = RectF(PAGE_WIDTH_LANDSCAPE - 260f, 12f, PAGE_WIDTH_LANDSCAPE - 40f, 46f)
        canvas.drawRoundRect(badgeRect, 6f, 6f, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 11.5f
        val periodText = "Dönem: $formattedMonth"
        canvas.drawText(periodText, PAGE_WIDTH_LANDSCAPE - 248f, 27f, paint)

        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(230, 250, 245)
        canvas.drawText("Rapor Tarihi: $todayStr", PAGE_WIDTH_LANDSCAPE - 248f, 40f, paint)
    }

    private fun drawKpiBoxes(
        canvas: Canvas,
        paint: Paint,
        topY: Float,
        employeeCount: Int,
        totalPresentDays: Int,
        totalAbsentDays: Int,
        totalOvertimeMinutes: Int,
        totalLateMinutes: Int,
        totalNetPayroll: Double
    ) {
        val totalWidth = PAGE_WIDTH_LANDSCAPE - 80f
        val boxWidth = totalWidth / 5f
        val boxHeight = 52f

        val items = listOf(
            Triple("TOPLAM PERSONEL", "$employeeCount Kişi", Color.rgb(30, 41, 59)),
            Triple("TOPLAM ÇALIŞMA", "$totalPresentDays Gün", Color.rgb(22, 101, 52)),
            Triple("DEVAMSIZLIK", "$totalAbsentDays Gün", if (totalAbsentDays > 0) Color.rgb(185, 28, 28) else Color.rgb(71, 85, 105)),
            Triple("FAZLA MESAİ", TimeUtils.formatMinutesToHours(totalOvertimeMinutes), Color.rgb(13, 148, 136)),
            Triple("TOPLAM MAAŞ BÜTÇESİ", TimeUtils.formatCurrency(totalNetPayroll), Color.rgb(30, 58, 138))
        )

        items.forEachIndexed { i, item ->
            val left = 40f + (i * boxWidth)
            val rect = RectF(left + 2f, topY, left + boxWidth - 4f, topY + boxHeight)

            // Background
            paint.color = Color.rgb(248, 250, 252)
            canvas.drawRoundRect(rect, 6f, 6f, paint)

            // Border
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            paint.color = Color.rgb(226, 232, 240)
            canvas.drawRoundRect(rect, 6f, 6f, paint)
            paint.style = Paint.Style.FILL

            // Label
            paint.color = Color.rgb(100, 116, 139)
            paint.textSize = 8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(item.first, left + 10f, topY + 18f, paint)

            // Value
            paint.color = item.third
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(item.second, left + 10f, topY + 38f, paint)
        }
    }

    private fun drawLandscapeTable(
        canvas: Canvas,
        paint: Paint,
        startY: Float,
        summaries: List<MonthlyEmployeeSummary>,
        pageIndex: Int,
        rowsPerPage: Int
    ): Float {
        val startX = 40f
        val tableWidth = PAGE_WIDTH_LANDSCAPE - 80f
        val headerHeight = 26f
        val rowHeight = 24f

        // Columns definition (Widths must sum to tableWidth = 762f)
        val colWidths = floatArrayOf(24f, 128f, 96f, 64f, 52f, 50f, 56f, 58f, 76f, 74f, 84f)
        val colHeaders = arrayOf(
            "#",
            "Personel Adı Soyadı",
            "Bölüm / Görev",
            "Ücret Tipi",
            "Çalışma",
            "Devamsız",
            "Geç Kalma",
            "Fazla Mesai",
            "Resmi Tatil Ek",
            "Kesintiler",
            "Net Ödenecek"
        )

        // Draw Table Header Row
        val headerRect = RectF(startX, startY, startX + tableWidth, startY + headerHeight)
        paint.color = Color.rgb(30, 41, 59)
        canvas.drawRoundRect(headerRect, 4f, 4f, paint)

        paint.color = Color.WHITE
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

        var curX = startX
        colHeaders.forEachIndexed { i, title ->
            val w = colWidths[i]
            val isRightAligned = i >= 4
            if (isRightAligned) {
                val textW = paint.measureText(title)
                canvas.drawText(title, curX + w - textW - 5f, startY + 17f, paint)
            } else {
                canvas.drawText(title, curX + 5f, startY + 17f, paint)
            }
            curX += w
        }

        // Draw Data Rows
        val startIndex = pageIndex * rowsPerPage
        val endIndex = minOf(summaries.size, startIndex + rowsPerPage)
        var curY = startY + headerHeight

        for (idx in startIndex until endIndex) {
            val s = summaries[idx]
            val emp = s.employee
            val calc = s.salaryCalculation
            val isEven = (idx % 2 == 0)

            // Row background
            paint.color = if (isEven) Color.rgb(255, 255, 255) else Color.rgb(248, 250, 252)
            canvas.drawRect(startX, curY, startX + tableWidth, curY + rowHeight, paint)

            // Row bottom line
            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 0.75f
            paint.style = Paint.Style.STROKE
            canvas.drawLine(startX, curY + rowHeight, startX + tableWidth, curY + rowHeight, paint)
            paint.style = Paint.Style.FILL

            curX = startX
            paint.textSize = 8.2f
            val textY = curY + 16f

            // 1. Index
            paint.color = Color.rgb(100, 116, 139)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("${idx + 1}", curX + 5f, textY, paint)
            curX += colWidths[0]

            // 2. Full Name
            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val nameText = if (emp.fullName.length > 18) emp.fullName.take(17) + "…" else emp.fullName
            canvas.drawText(nameText, curX + 5f, textY, paint)
            curX += colWidths[1]

            // 3. Department
            paint.color = Color.rgb(71, 85, 105)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val deptText = if (emp.department.length > 15) emp.department.take(14) + "…" else emp.department
            canvas.drawText(deptText, curX + 5f, textY, paint)
            curX += colWidths[2]

            // 4. Salary Type
            paint.color = Color.rgb(100, 116, 139)
            val typeText = if (emp.salaryType.title.length > 10) emp.salaryType.title.take(9) + "…" else emp.salaryType.title
            canvas.drawText(typeText, curX + 5f, textY, paint)
            curX += colWidths[3]

            // 5. Present Days
            paint.color = Color.rgb(22, 101, 52)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val presentStr = "${s.daysPresent} g"
            canvas.drawText(presentStr, curX + colWidths[4] - paint.measureText(presentStr) - 5f, textY, paint)
            curX += colWidths[4]

            // 6. Absent Days
            paint.color = if (s.daysAbsent > 0) Color.rgb(185, 28, 28) else Color.rgb(148, 163, 184)
            val absentStr = if (s.daysAbsent > 0) "${s.daysAbsent} g" else "-"
            canvas.drawText(absentStr, curX + colWidths[5] - paint.measureText(absentStr) - 5f, textY, paint)
            curX += colWidths[5]

            // 7. Late
            paint.color = if (s.daysLate > 0) Color.rgb(194, 65, 12) else Color.rgb(148, 163, 184)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val lateStr = if (s.daysLate > 0) TimeUtils.formatMinutesToHours(s.totalLateMinutes) else "-"
            canvas.drawText(lateStr, curX + colWidths[6] - paint.measureText(lateStr) - 5f, textY, paint)
            curX += colWidths[6]

            // 8. Overtime
            paint.color = if (s.totalOvertimeMinutes > 0) Color.rgb(13, 148, 136) else Color.rgb(148, 163, 184)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val otStr = if (s.totalOvertimeMinutes > 0) TimeUtils.formatMinutesToHours(s.totalOvertimeMinutes) else "-"
            canvas.drawText(otStr, curX + colWidths[7] - paint.measureText(otStr) - 5f, textY, paint)
            curX += colWidths[7]

            // 9. Official Holiday Extra Pay
            paint.color = if (calc.holidayExtraPay > 0) Color.rgb(61, 79, 214) else Color.rgb(148, 163, 184)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val holStr = if (calc.holidayExtraPay > 0) "+${TimeUtils.formatCurrency(calc.holidayExtraPay)}" else "-"
            canvas.drawText(holStr, curX + colWidths[8] - paint.measureText(holStr) - 5f, textY, paint)
            curX += colWidths[8]

            // 10. Deductions
            paint.color = if (calc.totalDeductions > 0) Color.rgb(185, 28, 28) else Color.rgb(148, 163, 184)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val dedStr = if (calc.totalDeductions > 0) "-${TimeUtils.formatCurrency(calc.totalDeductions)}" else "0,00 ₺"
            canvas.drawText(dedStr, curX + colWidths[9] - paint.measureText(dedStr) - 5f, textY, paint)
            curX += colWidths[9]

            // 11. Net Salary
            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val netStr = TimeUtils.formatCurrency(calc.netPayableSalary)
            canvas.drawText(netStr, curX + colWidths[10] - paint.measureText(netStr) - 5f, textY, paint)

            curY += rowHeight
        }

        return curY
    }

    private fun drawTotalsAndSignatures(
        canvas: Canvas,
        paint: Paint,
        startY: Float,
        totalBasePayroll: Double,
        totalHolidayExtra: Double,
        totalDeductions: Double,
        totalNetPayroll: Double,
        authorName: String,
        companyName: String
    ) {
        val startX = 40f
        val tableWidth = PAGE_WIDTH_LANDSCAPE - 80f

        // Grand Totals Summary Row
        val totalBoxRect = RectF(startX, startY, startX + tableWidth, startY + 28f)
        paint.color = Color.rgb(241, 245, 249)
        canvas.drawRoundRect(totalBoxRect, 4f, 4f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawRoundRect(totalBoxRect, 4f, 4f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("GENEL TOPLAMLAR:", startX + 12f, startY + 18f, paint)

        if (totalHolidayExtra > 0) {
            paint.color = Color.rgb(61, 79, 214)
            canvas.drawText("Resmi Tatil Ek: +${TimeUtils.formatCurrency(totalHolidayExtra)}", startX + 150f, startY + 18f, paint)
        }

        val totalDedText = "Kesintiler: -${TimeUtils.formatCurrency(totalDeductions)}"
        paint.color = Color.rgb(185, 28, 28)
        canvas.drawText(totalDedText, startX + 365f, startY + 18f, paint)

        val netTotalText = "GENEL NET ÖDENECEK: ${TimeUtils.formatCurrency(totalNetPayroll)}"
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val netTextW = paint.measureText(netTotalText)
        canvas.drawText(netTotalText, startX + tableWidth - netTextW - 12f, startY + 18f, paint)

        // Signatures area
        val signTopY = startY + 40f
        val signBoxWidth = 230f
        val signBoxHeight = 55f

        // Preparer box
        val prepRect = RectF(startX, signTopY, startX + signBoxWidth, signTopY + signBoxHeight)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawRoundRect(prepRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DÜZENLEYEN / PUANTÖR", startX + 10f, signTopY + 16f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(100, 116, 139)
        canvas.drawText(authorName, startX + 10f, signTopY + 30f, paint)
        canvas.drawText("İmza: _______________________", startX + 10f, signTopY + 46f, paint)

        // Approver Box
        val appRect = RectF(startX + tableWidth - signBoxWidth, signTopY, startX + tableWidth, signTopY + signBoxHeight)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawRoundRect(appRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ONAYLAYAN ŞİRKET YETKİLİSİ", startX + tableWidth - signBoxWidth + 10f, signTopY + 16f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(100, 116, 139)
        canvas.drawText(companyName, startX + tableWidth - signBoxWidth + 10f, signTopY + 30f, paint)
        canvas.drawText("Kaşe / İmza: ________________", startX + tableWidth - signBoxWidth + 10f, signTopY + 46f, paint)
    }

    private fun drawSlipStatCol(
        canvas: Canvas,
        paint: Paint,
        left: Float,
        topY: Float,
        width: Float,
        title: String,
        value: String,
        valueColor: Int
    ) {
        paint.color = Color.rgb(100, 116, 139)
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(title, left + 10f, topY + 18f, paint)

        paint.color = valueColor
        paint.textSize = 11.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(value, left + 10f, topY + 38f, paint)
    }

    private fun drawSalarySlipBreakdown(
        canvas: Canvas,
        paint: Paint,
        startY: Float,
        summary: MonthlyEmployeeSummary
    ): Float {
        val calc = summary.salaryCalculation
        val startX = 30f
        val width = PAGE_WIDTH_PORTRAIT - 60f
        var curY = startY

        // Table Header
        paint.color = Color.rgb(30, 41, 59)
        canvas.drawRoundRect(RectF(startX, curY, startX + width, curY + 24f), 4f, 4f, paint)

        paint.color = Color.WHITE
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("HESAP VE KAZANÇ KALEMLERİ", startX + 10f, curY + 16f, paint)
        val tutarHeader = "TUTAR (TL)"
        canvas.drawText(tutarHeader, startX + width - paint.measureText(tutarHeader) - 10f, curY + 16f, paint)

        curY += 24f

        val holidayLabelDays = if (calc.holidayWorkedDays % 1.0 == 0.0) {
            "${calc.holidayWorkedDays.toInt()}"
        } else {
            String.format(Locale("tr", "TR"), "%.1f", calc.holidayWorkedDays)
        }
        val rows = buildList {
            add(Pair("Taban / Hak Edilen Maaş", TimeUtils.formatCurrency(calc.baseSalary)))
            add(Pair("Fazla Mesai Kazancı (${TimeUtils.formatMinutesToHours(summary.totalOvertimeMinutes)})", "+ ${TimeUtils.formatCurrency(calc.overtimeEarnings)}"))
            if (calc.holidayWorkedDays > 0.0 || calc.holidayExtraPay > 0.0) {
                add(Pair("Resmi Tatil Ek Ücreti (md.47 • $holidayLabelDays gün)", "+ ${TimeUtils.formatCurrency(calc.holidayExtraPay)}"))
            }
            add(Pair("Devamsızlık Kesintisi (${summary.daysAbsent} gün)", "- ${TimeUtils.formatCurrency(calc.absenteeismDeduction)}"))
            add(Pair("Geç Kalma Kesintisi (${TimeUtils.formatMinutesToHours(summary.totalLateMinutes)})", "- ${TimeUtils.formatCurrency(calc.lateArrivalDeduction)}"))
            add(Pair("Erken Çıkış Kesintisi (${TimeUtils.formatMinutesToHours(summary.totalEarlyMinutes)})", "- ${TimeUtils.formatCurrency(calc.earlyLeaveDeduction)}"))
            add(Pair("Alınan Avans Kesintisi", "- ${TimeUtils.formatCurrency(calc.advancesDeduction)}"))
            add(Pair("Prim / Ek Kazanç", "+ ${TimeUtils.formatCurrency(calc.bonusAdditions)}"))
        }

        rows.forEachIndexed { i, row ->
            val isEven = (i % 2 == 0)
            paint.color = if (isEven) Color.rgb(255, 255, 255) else Color.rgb(248, 250, 252)
            canvas.drawRect(startX, curY, startX + width, curY + 22f, paint)

            paint.color = Color.rgb(226, 232, 240)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.5f
            canvas.drawLine(startX, curY + 22f, startX + width, curY + 22f, paint)
            paint.style = Paint.Style.FILL

            paint.color = Color.rgb(51, 65, 85)
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(row.first, startX + 10f, curY + 15f, paint)

            val isDeduction = row.second.startsWith("-")
            val isBonus = row.second.startsWith("+")
            paint.color = when {
                isDeduction -> Color.rgb(185, 28, 28)
                isBonus -> Color.rgb(13, 148, 136)
                else -> Color.rgb(15, 23, 42)
            }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val valText = row.second
            canvas.drawText(valText, startX + width - paint.measureText(valText) - 10f, curY + 15f, paint)

            curY += 22f
        }

        // Net Payable Highlight Box
        curY += 8f
        val netRect = RectF(startX, curY, startX + width, curY + 36f)
        paint.color = Color.rgb(240, 253, 250)
        canvas.drawRoundRect(netRect, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = Color.rgb(13, 148, 136)
        canvas.drawRoundRect(netRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(15, 118, 110)
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("NET ÖDENECEK TUTAR:", startX + 12f, curY + 23f, paint)

        paint.color = Color.rgb(13, 148, 136)
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val netStr = TimeUtils.formatCurrency(calc.netPayableSalary)
        canvas.drawText(netStr, startX + width - paint.measureText(netStr) - 12f, curY + 24f, paint)

        return curY + 50f
    }

    /**
     * Opens the generated PDF in an installed PDF reader.
     */
    fun openPdf(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "PDF Dosyasını Aç"))
        } catch (e: Exception) {
            Toast.makeText(context, "PDF Açılırken hata oluştu: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Sends the PDF as an email attachment with prefilled subject and body.
     */
    fun sendPdfByEmail(
        context: Context,
        file: File,
        subject: String,
        body: String,
        toEmail: String? = null
    ) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                if (!toEmail.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(toEmail))
                }
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(emailIntent, "E-Posta Uygulamasını Seçin")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "E-posta gönderilirken hata oluştu: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Shares the PDF file across apps (WhatsApp, Drive, Telegram, etc.)
     */
    fun sharePdf(context: Context, file: File, title: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, title)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Paylaşım yapılırken hata: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Kıdem ve İhbar Tazminatı Hesaplama Bilgilendirme PDF'i oluşturur.
     */
    fun generateSeverancePdf(
        context: Context,
        settings: CompanySettingsEntity,
        employeeName: String,
        department: String,
        result: SeveranceCalculator.SeveranceResult
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PORTRAIT, PAGE_HEIGHT_PORTRAIT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val todayStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr-TR")).format(Date())

        // Top banner
        paint.color = Color.rgb(61, 79, 214) // Denim Indigo
        canvas.drawRect(0f, 0f, PAGE_WIDTH_PORTRAIT.toFloat(), 76f, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 15f
        canvas.drawText(settings.companyName.ifBlank { "Tekstil Atölyesi" }.uppercase(Locale("tr", "TR")), 30f, 30f, paint)
        paint.textSize = 12f
        paint.color = Color.rgb(224, 227, 255)
        canvas.drawText("KIDEM VE İHBAR TAZMİNATI HESAPLAMA ÖZETİ", 30f, 50f, paint)
        paint.textSize = 9f
        canvas.drawText("Düzenleme Tarihi: $todayStr", 30f, 65f, paint)

        var y = 96f

        // Employee info card
        paint.color = Color.rgb(246, 245, 242)
        val infoRect = RectF(30f, y, PAGE_WIDTH_PORTRAIT - 30f, y + 84f)
        canvas.drawRoundRect(infoRect, 10f, 10f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(201, 199, 192)
        canvas.drawRoundRect(infoRect, 10f, 10f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(27, 28, 33)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("Personel: $employeeName", 44f, y + 22f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 10f
        paint.color = Color.rgb(74, 76, 87)
        canvas.drawText("Departman: ${department.ifBlank { "Genel" }}", 44f, y + 40f, paint)
        canvas.drawText(
            "İşe Giriş: ${result.startDate}   •   Çıkış: ${result.exitDate}",
            44f,
            y + 58f,
            paint
        )
        canvas.drawText(
            "Toplam Kıdem Süresi: ${result.serviceYears} Yıl ${result.serviceMonths} Ay ${result.serviceRemainingDays} Gün (${result.totalServiceDays} gün)",
            44f,
            y + 74f,
            paint
        )

        y += 102f

        fun drawSectionRows(title: String, rows: List<Pair<String, String>>) {
            paint.color = Color.rgb(30, 41, 59)
            canvas.drawRoundRect(RectF(30f, y, PAGE_WIDTH_PORTRAIT - 30f, y + 24f), 6f, 6f, paint)
            paint.color = Color.WHITE
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(title, 42f, y + 16f, paint)
            y += 24f

            rows.forEachIndexed { idx, (label, value) ->
                paint.color = if (idx % 2 == 0) Color.WHITE else Color.rgb(248, 250, 252)
                canvas.drawRect(30f, y, PAGE_WIDTH_PORTRAIT - 30f, y + 22f, paint)
                paint.color = Color.rgb(226, 232, 240)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.5f
                canvas.drawLine(30f, y + 22f, PAGE_WIDTH_PORTRAIT - 30f, y + 22f, paint)
                paint.style = Paint.Style.FILL

                paint.color = Color.rgb(51, 65, 85)
                paint.textSize = 9.5f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(label, 42f, y + 15f, paint)

                paint.color = if (value.startsWith("-")) Color.rgb(185, 28, 28) else Color.rgb(15, 23, 42)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(value, PAGE_WIDTH_PORTRAIT - 42f - paint.measureText(value), y + 15f, paint)
                y += 22f
            }
            y += 14f
        }

        drawSectionRows(
            "KIDEM TAZMİNATI HESABI (1475 md.14)",
            listOf(
                "Brüt Aylık Ücret" to TimeUtils.formatCurrency(result.grossMonthlySalary),
                "Kıdem Tazminatı Tavanı" to TimeUtils.formatCurrency(result.appliedCeiling),
                "Esas Alınan Tavan Sınırlı Ücret" to TimeUtils.formatCurrency(result.effectiveSeveranceBase),
                "Kıdem Hak Ediş Durumu" to if (result.isEligibleForSeverance) "Hak Kazanıldı (≥ 1 yıl)" else "1 yıldan az (0,00 ₺)",
                "Brüt Kıdem Tazminatı" to TimeUtils.formatCurrency(result.severanceGross),
                "Damga Vergisi (%0,759)" to "-${TimeUtils.formatCurrency(result.severanceStampTax)}",
                "Net Kıdem Tazminatı" to TimeUtils.formatCurrency(result.severanceNet)
            )
        )

        drawSectionRows(
            "İHBAR TAZMİNATI HESABI (4857 md.17)",
            listOf(
                "İhbar Süresi" to "${result.noticeWeeks} Hafta (${result.noticeDays} Gün)",
                "Brüt İhbar Tazminatı" to TimeUtils.formatCurrency(result.noticeGross),
                "Gelir Vergisi (%15)" to "-${TimeUtils.formatCurrency(result.noticeIncomeTax)}",
                "Damga Vergisi (%0,759)" to "-${TimeUtils.formatCurrency(result.noticeStampTax)}",
                "Net İhbar Tazminatı" to TimeUtils.formatCurrency(result.noticeNet)
            )
        )

        // Total Net box
        val totalRect = RectF(30f, y, PAGE_WIDTH_PORTRAIT - 30f, y + 48f)
        paint.color = Color.rgb(224, 227, 255)
        canvas.drawRoundRect(totalRect, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = Color.rgb(61, 79, 214)
        canvas.drawRoundRect(totalRect, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(14, 26, 107)
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TOPLAM NET TAZMİNAT TUTARI:", 44f, y + 29f, paint)
        val totalNetStr = TimeUtils.formatCurrency(result.totalNet)
        paint.textSize = 15f
        canvas.drawText(totalNetStr, PAGE_WIDTH_PORTRAIT - 44f - paint.measureText(totalNetStr), y + 30f, paint)

        y += 66f

        // Mandatory Disclaimer Banner
        val warnRect = RectF(30f, y, PAGE_WIDTH_PORTRAIT - 30f, y + 40f)
        paint.color = Color.rgb(255, 244, 229)
        canvas.drawRoundRect(warnRect, 6f, 6f, paint)
        paint.color = Color.rgb(146, 64, 14)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ÖNEMLİ NOT: ${SeveranceCalculator.DISCLAIMER_TEXT}", 44f, y + 24f, paint)

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val sanitizedName = employeeName.replace(" ", "_").replace(Regex("[^a-zA-Z0-9_]"), "")
        val outputFile = File(reportsDir, "Tazminat_Hesabi_${sanitizedName}.pdf")
        FileOutputStream(outputFile).use { fos ->
            pdfDocument.writeTo(fos)
            fos.flush()
        }
        pdfDocument.close()
        return outputFile
    }
}
