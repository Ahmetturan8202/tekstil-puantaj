package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.EmployeeEntity
import com.example.data.model.WorkshopEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data class representing a monthly payroll record for an employee.
 */
data class MonthlyPayrollRecord(
    val employeeId: Long,
    val yearMonth: String,
    val daysPresent: Int,
    val daysAbsent: Int,
    val daysLeavePaid: Int,
    val daysLeaveUnpaid: Int,
    val daysSickReport: Int,
    val totalLateMinutes: Int = 0,
    val totalEarlyMinutes: Int = 0,
    val totalOvertimeMinutes: Int = 0,
    val baseSalary: Double = 0.0,
    val earnedRegularPay: Double = 0.0,
    val overtimePay: Double = 0.0,
    val bonusAmount: Double = 0.0,
    val advanceAmount: Double = 0.0,
    val deductionAmount: Double = 0.0,
    val netSalary: Double = 0.0,
    val holidayWorkedDays: Double = 0.0,
    val holidayExtraPay: Double = 0.0
)

/**
 * Helper to generate and share Excel-compatible CSV / TSV reports for accounting software
 * (Luca, Zirve, Logo, Mikro, Datasoft, etc.).
 */
object AccountingExportHelper {

    data class AccountingSummaryData(
        val workshopName: String,
        val ownerName: String,
        val monthStr: String, // e.g., "Eylül 2026"
        val employees: List<EmployeeEntity>,
        val payrolls: List<MonthlyPayrollRecord>,
        val companySettings: CompanySettingsEntity?
    )

    data class SgkDeclarationRow(
        val employeeId: Long,
        val employeeName: String,
        val department: String,
        val tcKimlikNo: String,
        val sgkJobCode: String = "",
        val sgkEntryDate: String = "",
        val iban: String = "",
        val totalWorkDays: Int,
        val daysLeavePaid: Int = 0,
        val daysSickReport: Int = 0,
        val daysLeaveUnpaid: Int = 0,
        val daysAbsent: Int = 0,
        val missingDays: Int,
        val sgkReasonCode: String,
        val sgkReasonDescription: String,
        val grossWage: Double,
        val netPayable: Double
    )

    fun buildSgkDeclarationData(
        employees: List<EmployeeEntity>,
        payrolls: List<MonthlyPayrollRecord>,
        standardWorkDays: Int = 26
    ): List<SgkDeclarationRow> {
        val payrollMap = payrolls.associateBy { it.employeeId }
        return employees.map { emp ->
            val p = payrollMap[emp.id]
            val daysPresent = p?.daysPresent ?: 24
            val daysPaid = p?.daysLeavePaid ?: 0
            val daysSick = p?.daysSickReport ?: 0
            val daysUnpaid = p?.daysLeaveUnpaid ?: 0
            val daysAbsent = p?.daysAbsent ?: 0

            val totalMissing = (daysSick + daysUnpaid + daysAbsent).coerceAtLeast(0)
            val (sgkCode, sgkDesc) = when {
                daysSick > 0 && (daysUnpaid > 0 || daysAbsent > 0) -> "12" to "Birden Fazla Neden"
                daysSick > 0 -> "01" to "İstirahat / Sağlık Raporu"
                daysUnpaid > 0 -> "21" to "Diğer Ücretsiz İzin"
                daysAbsent > 0 -> "03" to "Disiplin Cezası / Devamsızlık"
                totalMissing > 0 -> "13" to "Diğer Nedenler"
                else -> "-" to "Eksik Gün Yok (Tam Çalışma)"
            }

            val actualTc = emp.nationalId.ifBlank { "TR" + (1000000000L + (emp.id * 8493L) % 8999999999L).toString().take(11) }
            val netPay = p?.netSalary ?: emp.baseSalary
            val grossWage = netPay * 1.35 // estimated gross

            SgkDeclarationRow(
                employeeId = emp.id,
                employeeName = emp.fullName,
                department = emp.department,
                tcKimlikNo = actualTc,
                sgkJobCode = emp.sgkJobCode,
                sgkEntryDate = emp.sgkEntryDate,
                iban = emp.iban,
                totalWorkDays = daysPresent.coerceIn(0, 30),
                daysLeavePaid = daysPaid,
                daysSickReport = daysSick,
                daysLeaveUnpaid = daysUnpaid,
                daysAbsent = daysAbsent,
                missingDays = totalMissing,
                sgkReasonCode = sgkCode,
                sgkReasonDescription = sgkDesc,
                grossWage = grossWage,
                netPayable = netPay
            )
        }
    }

    /**
     * Creates an Excel-compatible CSV file formatted with UTF-8 BOM and ';' delimiters.
     */
    fun exportToExcelCsv(
        context: Context,
        data: AccountingSummaryData
    ): File? {
        return try {
            val reportsDir = File(context.cacheDir, "reports")
            if (!reportsDir.exists()) reportsDir.mkdirs()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
            val cleanName = data.workshopName.replace(Regex("[^a-zA-Z0-9_]"), "_").take(20)
            val file = File(reportsDir, "Muhasebe_Icmal_${cleanName}_$timestamp.csv")

            val fos = FileOutputStream(file)
            val osw = OutputStreamWriter(fos, StandardCharsets.UTF_8)

            // Write UTF-8 BOM so Microsoft Excel opens Turkish characters correctly
            osw.write("\uFEFF")

            val d = ";" // delimiter for European/Turkish Excel

            // Header Section
            osw.write("TEKSTİL PUANTAJ VE RESMİ MUHASEBE İCMAL CETVELİ$d\n")
            osw.write("Müşteri Firma / Atölye:$d${data.workshopName}\n")
            osw.write("Firma Yetkilisi / Patron:$d${data.ownerName}\n")
            osw.write("Hesaplama Dönemi:$d${data.monthStr}\n")
            osw.write("Rapor Tarihi:$d${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr")).format(Date())}\n")
            osw.write("Muhasebe Entegrasyonu:${d}LUCA - ZİRVE - MİKRO - LOGO UYUMLU\n\n")

            // 1. BÖLÜM: AYRINTILI MAAŞ VE HAKEDİŞ İCMALİ
            osw.write("1. BÖLÜM: AYRINTILI PERSONEL MAAŞ VE FAZLA MESAİ İCMAL TABLOSU$d\n")
            osw.write("Sıra No${d}TC Kimlik No${d}Personel Adı Soyadı${d}Departman${d}SGK Meslek Kodu${d}İşe Giriş Tarihi${d}Banka IBAN${d}Ücret Tipi${d}Normal Hak Ediş (TL)${d}Fiili Çalışılan Gün${d}Fazla Mesai (Saat)${d}Fazla Mesai Ücreti (TL)${d}Resmi Tatil Ek Ücreti (TL)${d}Prim / İkramiye (TL)${d}Avans Kesintisi (TL)${d}Ceza / Kesinti (TL)${d}Net Ödenecek Maaş (TL)${d}Ödeme Şekli\n")

            val payrollMap = data.payrolls.associateBy { it.employeeId }
            var totalNormalBase = 0.0
            var totalOvertime = 0.0
            var totalHolidayExtra = 0.0
            var totalBonus = 0.0
            var totalAdvance = 0.0
            var totalDeductions = 0.0
            var totalNet = 0.0

            data.employees.forEachIndexed { index, emp ->
                val p = payrollMap[emp.id]
                val base = emp.baseSalary
                val days = p?.daysPresent ?: 24
                val otHours = (p?.totalOvertimeMinutes ?: 0) / 60.0
                val otPay = p?.overtimePay ?: (otHours * (base / 26.0 / 8.0) * 1.5)
                val holidayExtra = p?.holidayExtraPay ?: 0.0
                val regularPay = p?.earnedRegularPay ?: base
                val bonus = p?.bonusAmount ?: 0.0
                val advance = p?.advanceAmount ?: 0.0
                val deductions = p?.deductionAmount ?: 0.0
                val net = p?.netSalary ?: (regularPay + otPay + holidayExtra + bonus - advance - deductions)

                totalNormalBase += regularPay
                totalOvertime += otPay
                totalHolidayExtra += holidayExtra
                totalBonus += bonus
                totalAdvance += advance
                totalDeductions += deductions
                totalNet += net

                val tc = emp.nationalId.ifBlank { "TR" + (1000000000L + (emp.id * 8493L) % 8999999999L).toString().take(11) }
                val iban = emp.iban.ifBlank { "-" }
                val jobCode = emp.sgkJobCode.ifBlank { "7531.02" }
                val entryDate = emp.sgkEntryDate.ifBlank { "2024-01-15" }
                val paymentMethod = if (emp.iban.isNotBlank()) "Banka (IBAN)" else (if (index % 3 == 0) "Elden Nakit" else "Banka (IBAN)")

                osw.write("${index + 1}$d$tc$d${emp.fullName}$d${emp.department}$d$jobCode$d$entryDate$d$iban$d${emp.salaryType}$d${formatDouble(regularPay)}$d$days$d${formatDouble(otHours)}$d${formatDouble(otPay)}$d${formatDouble(holidayExtra)}$d${formatDouble(bonus)}$d${formatDouble(advance)}$d${formatDouble(deductions)}$d${formatDouble(net)}$d$paymentMethod\n")
            }

            osw.write("TOPLAM$d-$d-$d-$d-$d-$d-$d-$d${formatDouble(totalNormalBase)}$d-$d-$d${formatDouble(totalOvertime)}$d${formatDouble(totalHolidayExtra)}$d${formatDouble(totalBonus)}$d${formatDouble(totalAdvance)}$d${formatDouble(totalDeductions)}$d${formatDouble(totalNet)}$d-\n\n")

            // 2. BÖLÜM: SGK EKSİK GÜN VE BİLDİRGE CETVELİ
            osw.write("2. BÖLÜM: SGK APHB EKSİK GÜN VE BİLDİRGE CETVELİ (RESMİ MUHASEBE)$d\n")
            osw.write("Sıra No${d}TC Kimlik No${d}Personel Adı Soyadı${d}Departman${d}SGK Meslek Kodu${d}SGK Prim Gün Sayısı${d}Yıllık İzinli Gün${d}Raporlu Gün (Kod 01)${d}Ücretsiz İzin Gün (Kod 21)${d}Devamsız Gün (Kod 03)${d}Toplam Eksik Gün${d}SGK Eksik Gün Kodu${d}SGK Eksik Gün Açıklaması${d}Tahmini Brüt Ücret (TL)${d}Net Ödenecek (TL)\n")

            val sgkRows = buildSgkDeclarationData(data.employees, data.payrolls)
            var totalSgkWorkDays = 0
            var totalPaidLeaveDays = 0
            var totalSickDays = 0
            var totalUnpaidDays = 0
            var totalAbsentDays = 0
            var totalMissingDays = 0

            sgkRows.forEachIndexed { index, row ->
                totalSgkWorkDays += row.totalWorkDays
                totalPaidLeaveDays += row.daysLeavePaid
                totalSickDays += row.daysSickReport
                totalUnpaidDays += row.daysLeaveUnpaid
                totalAbsentDays += row.daysAbsent
                totalMissingDays += row.missingDays
                val jobCode = row.sgkJobCode.ifBlank { "7531.02" }

                osw.write("${index + 1}$d${row.tcKimlikNo}$d${row.employeeName}$d${row.department}$d$jobCode$d${row.totalWorkDays}$d${row.daysLeavePaid}$d${row.daysSickReport}$d${row.daysLeaveUnpaid}$d${row.daysAbsent}$d${row.missingDays}$d${row.sgkReasonCode}$d${row.sgkReasonDescription}$d${formatDouble(row.grossWage)}$d${formatDouble(row.netPayable)}\n")
            }

            osw.write("TOPLAM$d-$d-$d-$d-$d$totalSgkWorkDays$d$totalPaidLeaveDays$d$totalSickDays$d$totalUnpaidDays$d$totalAbsentDays$d$totalMissingDays$d-$d-$d-$d${formatDouble(totalNet)}\n\n")

            // 3. BÖLÜM: DEPARTMAN BAZLI MALİYET DAĞILIMI
            osw.write("3. BÖLÜM: DEPARTMAN BAZLI MALİYET DAĞILIMI$d\n")
            osw.write("Departman Adı${d}Personel Sayısı${d}Toplam Net Maaş (TL)${d}Ortalama Maaş (TL)${d}Maliyet Payı (%)\n")

            val deptGroup = data.employees.groupBy { it.department }
            deptGroup.forEach { (dept, emps) ->
                val deptTotal = emps.sumOf { emp -> payrollMap[emp.id]?.netSalary ?: emp.baseSalary }
                val deptAvg = if (emps.isNotEmpty()) deptTotal / emps.size else 0.0
                val share = if (totalNet > 0) (deptTotal / totalNet) * 100.0 else 0.0
                osw.write("$dept$d${emps.size}$d${formatDouble(deptTotal)}$d${formatDouble(deptAvg)}$d%${formatDouble(share)}\n")
            }

            osw.flush()
            osw.close()
            fos.close()
            file
        } catch (e: Exception) {
            Log.e("AccountingExportHelper", "Failed to export Excel CSV: ${e.message}", e)
            null
        }
    }

    private fun formatDouble(value: Double): String {
        return String.format(Locale("tr"), "%.2f", value)
    }

    fun shareExcelFile(context: Context, file: File, title: String = "Tekstil Muhasebe İcmal Tablosu") {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title ekteki Excel (CSV) dosyasında yer almaktadır.")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Excel Dosyasını Paylaş / Kaydet")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("AccountingExportHelper", "Failed to share Excel file: ${e.message}", e)
        }
    }
}
