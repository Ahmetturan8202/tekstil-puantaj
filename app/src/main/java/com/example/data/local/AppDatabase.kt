package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.BuildConfig
import com.example.data.model.AdjustmentType
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchOutputEntity
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.DiscountType
import com.example.data.model.EmployeeEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.PromoCodeEntity
import com.example.data.model.PromoUsageType
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import com.example.data.model.SalaryAdjustmentEntity
import com.example.data.model.SalaryPaymentRecordEntity
import com.example.data.model.SalaryType
import com.example.data.model.UserAccountEntity
import com.example.data.model.WorkshopEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromSalaryType(value: SalaryType): String = value.name

    @TypeConverter
    fun toSalaryType(value: String): SalaryType = try {
        SalaryType.valueOf(value)
    } catch (e: Exception) {
        SalaryType.MONTHLY
    }

    @TypeConverter
    fun fromAttendanceStatus(value: AttendanceStatus): String = value.name

    @TypeConverter
    fun toAttendanceStatus(value: String): AttendanceStatus = try {
        AttendanceStatus.valueOf(value)
    } catch (e: Exception) {
        AttendanceStatus.PRESENT
    }

    @TypeConverter
    fun fromAdjustmentType(value: AdjustmentType): String = value.name

    @TypeConverter
    fun toAdjustmentType(value: String): AdjustmentType = try {
        AdjustmentType.valueOf(value)
    } catch (e: Exception) {
        AdjustmentType.ADVANCE
    }

    @TypeConverter
    fun fromDiscountType(value: DiscountType): String = value.name

    @TypeConverter
    fun toDiscountType(value: String): DiscountType = try {
        DiscountType.valueOf(value)
    } catch (e: Exception) {
        DiscountType.PERCENTAGE
    }

    @TypeConverter
    fun fromPromoUsageType(value: PromoUsageType): String = value.name

    @TypeConverter
    fun toPromoUsageType(value: String): PromoUsageType = try {
        PromoUsageType.valueOf(value)
    } catch (e: Exception) {
        PromoUsageType.MULTI_USE
    }
}

@Database(
    entities = [
        EmployeeEntity::class,
        AttendanceEntity::class,
        CompanySettingsEntity::class,
        SalaryAdjustmentEntity::class,
        UserAccountEntity::class,
        PaymentTransactionEntity::class,
        JobBatchEntity::class,
        BatchOutputEntity::class,
        ExpenseEntity::class,
        PromoCodeEntity::class,
        WorkshopEntity::class,
        IncomeEntity::class,
        SalaryPaymentRecordEntity::class,
        ReferralProfileEntity::class,
        ReferralFriendEntity::class,
        AuditLogEntity::class
    ],
    version = 14,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun settingsDao(): SettingsDao
    abstract fun salaryAdjustmentDao(): SalaryAdjustmentDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun paymentTransactionDao(): PaymentTransactionDao
    abstract fun jobBatchDao(): JobBatchDao
    abstract fun batchOutputDao(): BatchOutputDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun promoCodeDao(): PromoCodeDao
    abstract fun workshopDao(): WorkshopDao
    abstract fun incomeDao(): IncomeDao
    abstract fun salaryPaymentRecordDao(): SalaryPaymentRecordDao
    abstract fun referralDao(): ReferralDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_13_14 = object : androidx.room.migration.Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE company_settings ADD COLUMN payExtraForHolidayWork INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE attendance ADD COLUMN isExplicitlyMarked INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "textile_attendance_db"
                )
                    .addMigrations(MIGRATION_13_14)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

suspend fun prepopulateDatabase(db: AppDatabase) {
    if (!BuildConfig.DEBUG) {
        return
    }
    val settingsDao = db.settingsDao()
    val employeeDao = db.employeeDao()
    val jobBatchDao = db.jobBatchDao()
    val batchOutputDao = db.batchOutputDao()
    val expenseDao = db.expenseDao()

    settingsDao.insertSettings(
        CompanySettingsEntity(
            id = 1,
            companyName = "Hilal Tekstil Konfeksiyon Ltd.",
            workDaysOfWeek = "1,2,3,4,5,6", // Mon-Sat
            shiftStartTime = "08:30",
            shiftEndTime = "18:30",
            lunchBreakMinutes = 60,
            gracePeriodMinutes = 5,
            overtimeMultiplier = 1.5,
            monthlyStandardWorkDays = 26,
            deductLateArrivals = true,
            deductEarlyLeaves = true
        )
    )

    val sampleEmployees = listOf(
        EmployeeEntity(
            fullName = "Ahmet Yılmaz",
            department = "Dikiş Hattı",
            roleTitle = "Usta Makineci (Düz Dikiş)",
            phone = "0532 100 2030",
            baseSalary = 28500.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2023-03-15",
            nationalId = "28475910248",
            sgkEntryDate = "2023-03-15",
            sgkJobCode = "7531.02",
            iban = "TR33 0006 1005 1234 5678 9012 01"
        ),
        EmployeeEntity(
            fullName = "Fatma Demir",
            department = "Dikiş Hattı",
            roleTitle = "Overlok Operatörü",
            phone = "0543 210 4050",
            baseSalary = 27000.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2023-06-01",
            nationalId = "19384729104",
            sgkEntryDate = "2023-06-01",
            sgkJobCode = "7531.05",
            iban = "TR56 0001 0023 9876 5432 1098 02"
        ),
        EmployeeEntity(
            fullName = "Mehmet Kaya",
            department = "Kesimhane",
            roleTitle = "Hızar Kesim Ustası",
            phone = "0555 333 4455",
            baseSalary = 31000.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2022-09-10",
            nationalId = "48291038475",
            sgkEntryDate = "2022-09-10",
            sgkJobCode = "7533.01",
            iban = "TR67 0006 2001 4567 8901 2345 03"
        ),
        EmployeeEntity(
            fullName = "Zeynep Çelik",
            department = "Ütü & Paket",
            roleTitle = "Paskaracı / Son Ütücü",
            phone = "0536 444 5566",
            baseSalary = 26000.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2024-01-15",
            nationalId = "37192840592",
            sgkEntryDate = "2024-01-15",
            sgkJobCode = "7532.03",
            iban = "TR12 0001 5001 2345 6789 0123 04"
        ),
        EmployeeEntity(
            fullName = "Mustafa Şahin",
            department = "Kalite Kontrol",
            roleTitle = "Son Kontrol Sorumlusu",
            phone = "0505 777 8899",
            baseSalary = 29500.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2022-11-20",
            nationalId = "59281047381",
            sgkEntryDate = "2022-11-20",
            sgkJobCode = "7531.09",
            iban = "TR89 0006 4000 8765 4321 0987 05"
        ),
        EmployeeEntity(
            fullName = "Elif Öztürk",
            department = "Modelhane",
            roleTitle = "Modelist / Kalıpçı",
            phone = "0530 999 0011",
            baseSalary = 36000.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2021-05-04",
            nationalId = "68291047293",
            sgkEntryDate = "2021-05-04",
            sgkJobCode = "7532.01",
            iban = "TR44 0006 7002 3456 7890 1234 06"
        ),
        EmployeeEntity(
            fullName = "Hasan Koç",
            department = "Depo & Sevkiyat",
            roleTitle = "Kumaş & Aksesuar Depocusu",
            phone = "0544 888 1234",
            baseSalary = 26500.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2023-08-12",
            nationalId = "20485917382",
            sgkEntryDate = "2023-08-12",
            sgkJobCode = "4321.01",
            iban = "TR76 0001 2003 4567 8901 2345 07"
        ),
        EmployeeEntity(
            fullName = "Ayşe Yıldız",
            department = "Dikiş Hattı",
            roleTitle = "Reçme & İlik Düğme",
            phone = "0538 555 6789",
            baseSalary = 27500.0,
            salaryType = SalaryType.MONTHLY,
            startDate = "2023-10-01",
            nationalId = "18392048572",
            sgkEntryDate = "2023-10-01",
            sgkJobCode = "7531.02",
            iban = "TR92 0006 2004 5678 9012 3456 08"
        )
    )

    employeeDao.insertEmployees(sampleEmployees)

    // Prepopulate Sample Batches (Fason Parti İşleri)
    val batch1Id = jobBatchDao.insertBatch(
        JobBatchEntity(
            batchCode = "PRT-2026-081",
            clientName = "Zara Tekstil",
            itemName = "Erkek Pike Polo Yaka T-Shirt",
            targetQuantity = 4500,
            unitPrice = 42.00,
            startDate = "2026-08-15",
            deadlineDate = "2026-09-10",
            status = "ACTIVE",
            note = "Lacivert ve Beyaz renk varyantı. Kalite toleransı %0.5."
        )
    )

    val batch2Id = jobBatchDao.insertBatch(
        JobBatchEntity(
            batchCode = "PRT-2026-082",
            clientName = "LCW İhracat",
            itemName = "Kadın Gabardin Kargo Pantolon",
            targetQuantity = 3200,
            unitPrice = 65.00,
            startDate = "2026-08-20",
            deadlineDate = "2026-09-05",
            status = "ACTIVE",
            note = "Taş yıkama ve fermuarlı cepler dahil fason dikim."
        )
    )

    val batch3Id = jobBatchDao.insertBatch(
        JobBatchEntity(
            batchCode = "PRT-2026-079",
            clientName = "Defacto Kids",
            itemName = "Çocuk Sweatshirt & Eşofman Takımı",
            targetQuantity = 2800,
            unitPrice = 48.00,
            startDate = "2026-08-01",
            deadlineDate = "2026-08-25",
            status = "COMPLETED",
            note = "Zamanında eksiksiz sevk edildi."
        )
    )

    // Prepopulate Batch Daily Outputs
    batchOutputDao.insertOutputs(
        listOf(
            BatchOutputEntity(batchId = batch1Id, outputDate = "2026-08-25", quantity = 350, note = "1. Bant seri üretime girdi"),
            BatchOutputEntity(batchId = batch1Id, outputDate = "2026-08-26", quantity = 420, note = "Dikiş hattı tam kapasite"),
            BatchOutputEntity(batchId = batch1Id, outputDate = "2026-08-27", quantity = 450, note = "Ütü pakete sevk"),
            BatchOutputEntity(batchId = batch1Id, outputDate = "2026-08-28", quantity = 480, note = "Günlük hedef aşıldı"),
            BatchOutputEntity(batchId = batch1Id, outputDate = "2026-08-29", quantity = 500, note = "Kontrol tamamlandı"),

            BatchOutputEntity(batchId = batch2Id, outputDate = "2026-08-24", quantity = 220, note = "Cepler ve fermuarlar takıldı"),
            BatchOutputEntity(batchId = batch2Id, outputDate = "2026-08-26", quantity = 300, note = "Hızar kesimden gelenler dikildi"),
            BatchOutputEntity(batchId = batch2Id, outputDate = "2026-08-28", quantity = 340, note = "Yıkamaya gönderildi"),

            BatchOutputEntity(batchId = batch3Id, outputDate = "2026-08-10", quantity = 1000, note = "1. Kısım sevkiyat"),
            BatchOutputEntity(batchId = batch3Id, outputDate = "2026-08-18", quantity = 1000, note = "2. Kısım sevkiyat"),
            BatchOutputEntity(batchId = batch3Id, outputDate = "2026-08-24", quantity = 800, note = "Son parti teslim edildi")
        )
    )

    // Prepopulate Sample Factory Expenses
    expenseDao.insertExpenses(
        listOf(
            ExpenseEntity(title = "Atölye & Fabrika Kirası", category = "Kira", amount = 45000.0, date = "2026-08-05", yearMonth = "2026-08", note = "Ağustos ayı ana bina kirası"),
            ExpenseEntity(title = "Sanayi Elektrik Faturası", category = "Elektrik & Enerji", amount = 24500.0, date = "2026-08-12", yearMonth = "2026-08", note = "Kompresör ve dikiş motorları tüketimi"),
            ExpenseEntity(title = "İplik, Tela & Aksesuar Alımı", category = "İplik & Aksesuar", amount = 18200.0, date = "2026-08-15", yearMonth = "2026-08", note = "Polo yaka dikiş iplikleri ve düğmeler"),
            ExpenseEntity(title = "Personel Öğle Yemeği & İkram", category = "Yemekhane", amount = 16800.0, date = "2026-08-20", yearMonth = "2026-08", note = "Aylık catering faturası"),
            ExpenseEntity(title = "Personel Servis Taşıma Bedeli", category = "Servis & Ulaşım", amount = 14000.0, date = "2026-08-22", yearMonth = "2026-08", note = "2 servis aracı aylık bedel"),
            ExpenseEntity(title = "Overlok & Reçme Makine Bakımı", category = "Makine Bakım & Onarım", amount = 6500.0, date = "2026-08-18", yearMonth = "2026-08", note = "İğne, lüper ve yağ değişimi"),
            ExpenseEntity(title = "Koli & Jelatin Ambalaj Malzemeleri", category = "Kırtasiye & Ambalaj", amount = 4800.0, date = "2026-08-14", yearMonth = "2026-08", note = "İhracat standart koli"),

            // Previous Month (2026-07) Expenses for historical comparison
            ExpenseEntity(title = "Atölye & Fabrika Kirası", category = "Kira", amount = 45000.0, date = "2026-07-05", yearMonth = "2026-07"),
            ExpenseEntity(title = "Sanayi Elektrik Faturası", category = "Elektrik & Enerji", amount = 22000.0, date = "2026-07-12", yearMonth = "2026-07"),
            ExpenseEntity(title = "İplik & Aksesuar", category = "İplik & Aksesuar", amount = 15000.0, date = "2026-07-15", yearMonth = "2026-07"),
            ExpenseEntity(title = "Yemekhane Catering", category = "Yemekhane", amount = 15500.0, date = "2026-07-20", yearMonth = "2026-07"),
            ExpenseEntity(title = "Personel Servisi", category = "Servis & Ulaşım", amount = 14000.0, date = "2026-07-22", yearMonth = "2026-07")
        )
    )

    // Prepopulate Sample Incomes & Batch Payments
    val incomeDao = db.incomeDao()
    incomeDao.insertIncomes(
        listOf(
            IncomeEntity(
                title = "Parti Tahsilatı: PRT-2026-081 (Zara Tekstil)",
                category = "Fason Parti Tahsilatı",
                amount = 80000.0,
                date = "2026-08-28",
                yearMonth = "2026-08",
                batchId = batch1Id,
                clientName = "Zara Tekstil",
                paymentMethod = "Banka / Havale",
                note = "1. Ara hakediş ödemesi hesaba geçti"
            ),
            IncomeEntity(
                title = "Parti Tahsilatı: PRT-2026-079 (Defacto Kids)",
                category = "Fason Parti Tahsilatı",
                amount = 134400.0,
                date = "2026-08-25",
                yearMonth = "2026-08",
                batchId = batch3Id,
                clientName = "Defacto Kids",
                paymentMethod = "Banka / Havale",
                note = "Parti teslimatı sonrası tam bakiye tahsil edildi"
            ),
            IncomeEntity(
                title = "Fire & Kırpıntı Kumaş Satışı",
                category = "Kumaş & Fire / Kırpıntı Satışı",
                amount = 18500.0,
                date = "2026-08-22",
                yearMonth = "2026-08",
                clientName = "Geri Dönüşüm Elyaf A.Ş.",
                paymentMethod = "Nakit",
                note = "Ağustos ayı kesimhane pamuklu penye kırpıntıları"
            )
        )
    )

    // Prepopulate Sample Promo Codes
    val promoCodeDao = db.promoCodeDao()
    promoCodeDao.insertPromoCodes(
        listOf(
            PromoCodeEntity(
                code = "YENIMUSTERI50",
                discountType = DiscountType.PERCENTAGE,
                discountValue = 50.0,
                usageType = PromoUsageType.SINGLE_USE,
                expiryDate = "2026-12-31",
                expiryTimestamp = System.currentTimeMillis() + (120L * 24 * 60 * 60 * 1000L),
                usageCount = 0,
                maxUses = 1,
                isActive = true,
                note = "Yeni kayıt olan tekstil atölyeleri için %50 indirim kodu"
            ),
            PromoCodeEntity(
                code = "TEKSTIL2026",
                discountType = DiscountType.PERCENTAGE,
                discountValue = 20.0,
                usageType = PromoUsageType.MULTI_USE,
                expiryDate = "2026-12-31",
                expiryTimestamp = System.currentTimeMillis() + (120L * 24 * 60 * 60 * 1000L),
                usageCount = 14,
                maxUses = null,
                isActive = true,
                note = "Genel tekstil fuarı ve dernek kampanyası (%20 indirim)"
            ),
            PromoCodeEntity(
                code = "PATRON1000",
                discountType = DiscountType.FIXED_TL,
                discountValue = 1000.0,
                usageType = PromoUsageType.MULTI_USE,
                expiryDate = "2026-10-30",
                expiryTimestamp = System.currentTimeMillis() + (60L * 24 * 60 * 60 * 1000L),
                usageCount = 5,
                maxUses = null,
                isActive = true,
                note = "1.000 TL Net indirim promosyonu"
            ),
            PromoCodeEntity(
                code = "MERTER30",
                discountType = DiscountType.PERCENTAGE,
                discountValue = 30.0,
                usageType = PromoUsageType.MULTI_USE,
                expiryDate = "2026-11-15",
                expiryTimestamp = System.currentTimeMillis() + (75L * 24 * 60 * 60 * 1000L),
                usageCount = 8,
                maxUses = null,
                isActive = true,
                note = "Merter & Güngören esnafı özel %30 kuponu"
            )
        )
    )

    // Prepopulate Registered Customer Workshops (Atölyeler & Müşteriler)
    val workshopDao = db.workshopDao()
    val now = System.currentTimeMillis()
    workshopDao.insertWorkshops(
        listOf(
            WorkshopEntity(
                workshopName = "Hilal Tekstil Konfeksiyon Ltd.",
                ownerName = "Ahmet Turan",
                ownerEmail = "turanahmet8202@gmail.com",
                ownerPhone = "0532 100 2030",
                registeredStaffCount = 48,
                departmentCount = 6,
                fullAddress = "Merter Tekstil Merkezi, Fatih Cad. No:28 Kat:3, Güngören / İstanbul",
                cityDistrict = "Güngören / İstanbul",
                licenseStatus = "ACTIVE_PAID",
                licensePlanName = "12 Aylık Yıllık Kurumsal",
                licenseEndTimestamp = now + (310L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "Bugün, 09:42",
                monthlyProductionPieces = 42500,
                monthlyTotalRevenue = 840000.0,
                monthlyExpenses = 145000.0,
                monthlyStaffSalaries = 385000.0,
                monthlyFasonIncome = 190000.0,
                monthlyFasonExpense = 75000.0,
                activeFasonJobsCount = 6,
                fasonDetailsSummary = "4 Parti Nakış & Baskı (Tamamlanıyor), 2 Parti İlik-Düğme",
                latitude = 41.0182,
                longitude = 28.8924,
                firstUsageTimestamp = now - (320L * 24 * 60 * 60 * 1000L), // ~11 aydır kullanıyor
                totalPlatformSpent = 36000.0, // Toplam 36.000 TL harcadı
                totalPaidTransactionsCount = 3,
                foremanEmail = "usta@hilaltekstil.com",
                accountantEmail = ""
            ),
            WorkshopEntity(
                workshopName = "Karaca Triko & Örgü Atölyesi",
                ownerName = "Mustafa Karaca",
                ownerEmail = "mustafa.karaca@karacatriko.com",
                ownerPhone = "0544 321 8899",
                registeredStaffCount = 26,
                departmentCount = 4,
                fullAddress = "Güngören Sanayi Mah. Çamlıca Sok. No:14 Kat:2, Güngören / İstanbul",
                cityDistrict = "Güngören / İstanbul",
                licenseStatus = "ACTIVE_PAID",
                licensePlanName = "3 Aylık Avantaj Paketi",
                licenseEndTimestamp = now + (72L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "Bugün, 08:30",
                monthlyProductionPieces = 18000,
                monthlyTotalRevenue = 380000.0,
                monthlyExpenses = 62000.0,
                monthlyStaffSalaries = 195000.0,
                monthlyFasonIncome = 70000.0,
                monthlyFasonExpense = 32000.0,
                activeFasonJobsCount = 3,
                fasonDetailsSummary = "2 Parti Dış Yıkama & Kurutma, 1 Parti Remayöz",
                latitude = 41.0210,
                longitude = 28.8890,
                firstUsageTimestamp = now - (195L * 24 * 60 * 60 * 1000L), // ~6.5 aydır kullanıyor
                totalPlatformSpent = 16000.0,
                totalPaidTransactionsCount = 3,
                foremanEmail = "karaca.usta@gmail.com",
                accountantEmail = ""
            ),
            WorkshopEntity(
                workshopName = "Ege Moda & Fason Dikim Evi",
                ownerName = "Selin Aydın",
                ownerEmail = "selin@egemodadikim.com",
                ownerPhone = "0555 777 4411",
                registeredStaffCount = 34,
                departmentCount = 5,
                fullAddress = "Işıkkent Ayakkabıcılar & Tekstilciler Çarşısı No:102, Bornova / İzmir",
                cityDistrict = "Bornova / İzmir",
                licenseStatus = "ACTIVE_PAID",
                licensePlanName = "12 Aylık Yıllık Kurumsal",
                licenseEndTimestamp = now + (240L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "Dün, 18:15",
                monthlyProductionPieces = 29000,
                monthlyTotalRevenue = 520000.0,
                monthlyExpenses = 94000.0,
                monthlyStaffSalaries = 245000.0,
                monthlyFasonIncome = 135000.0,
                monthlyFasonExpense = 48000.0,
                activeFasonJobsCount = 5,
                fasonDetailsSummary = "3 Parti Dış Fason Ceket Dikimi, 2 Parti Lazer Kesim",
                latitude = 38.4350,
                longitude = 27.2100,
                firstUsageTimestamp = now - (280L * 24 * 60 * 60 * 1000L), // ~9 aydır kullanıyor
                totalPlatformSpent = 24000.0,
                totalPaidTransactionsCount = 2,
                foremanEmail = "sef.selin@egemoda.com",
                accountantEmail = ""
            ),
            WorkshopEntity(
                workshopName = "Yıldız Penye & Dikiş Sanayi",
                ownerName = "Halil Yıldız",
                ownerEmail = "halil.yildiz@yildizpenye.net",
                ownerPhone = "0533 888 1234",
                registeredStaffCount = 18,
                departmentCount = 3,
                fullAddress = "Demirtaş Organize Sanayi Bölgesi (DOSAB) Gül Sok. No:7, Osmangazi / Bursa",
                cityDistrict = "Osmangazi / Bursa",
                licenseStatus = "ACTIVE_TRIAL",
                licensePlanName = "40 Günlük Deneme",
                licenseEndTimestamp = now + (28L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "Bugün, 07:55",
                monthlyProductionPieces = 12500,
                monthlyTotalRevenue = 210000.0,
                monthlyExpenses = 42000.0,
                monthlyStaffSalaries = 115000.0,
                monthlyFasonIncome = 45000.0,
                monthlyFasonExpense = 20000.0,
                activeFasonJobsCount = 2,
                fasonDetailsSummary = "1 Parti Baskı & Kurutma, 1 Parti Etiket Dikimi",
                latitude = 40.2310,
                longitude = 29.0820,
                firstUsageTimestamp = now - (12L * 24 * 60 * 60 * 1000L), // 12 gündür kullanıyor
                totalPlatformSpent = 0.0, // Henüz deneme sürümünde
                totalPaidTransactionsCount = 0,
                foremanEmail = "halil.usta@yildizpenye.net",
                accountantEmail = ""
            ),
            WorkshopEntity(
                workshopName = "Denizli Pamuklu Dokuma & Havlu",
                ownerName = "Bülent Erdem",
                ownerEmail = "bulent@denizlipamuklu.com",
                ownerPhone = "0530 654 3210",
                registeredStaffCount = 62,
                departmentCount = 7,
                fullAddress = "Sümer Mah. Dokumacılar Sitesi 3. Blok No:45, Merkezefendi / Denizli",
                cityDistrict = "Merkezefendi / Denizli",
                licenseStatus = "ACTIVE_PAID",
                licensePlanName = "12 Aylık Yıllık Kurumsal",
                licenseEndTimestamp = now + (350L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "Bugün, 09:10",
                monthlyProductionPieces = 58000,
                monthlyTotalRevenue = 1150000.0,
                monthlyExpenses = 210000.0,
                monthlyStaffSalaries = 520000.0,
                monthlyFasonIncome = 280000.0,
                monthlyFasonExpense = 95000.0,
                activeFasonJobsCount = 8,
                fasonDetailsSummary = "5 Parti Boyahane & Apre, 3 Parti Bordür Dikiş Fasonu",
                latitude = 37.7765,
                longitude = 29.0864,
                firstUsageTimestamp = now - (420L * 24 * 60 * 60 * 1000L), // 14 aydır kullanıyor
                totalPlatformSpent = 48000.0,
                totalPaidTransactionsCount = 4,
                foremanEmail = "dokuma.sef@denizlipamuklu.com",
                accountantEmail = ""
            ),
            WorkshopEntity(
                workshopName = "Zirve Gömlek & Kesim Atölyesi",
                ownerName = "Kadir Keskin",
                ownerEmail = "kadir@zirveatolyegomlek.com",
                ownerPhone = "0536 999 4433",
                registeredStaffCount = 15,
                departmentCount = 3,
                fullAddress = "Yeşilce Mah. Çelik Cad. No:19 Kat:1, Kağıthane / İstanbul",
                cityDistrict = "Kağıthane / İstanbul",
                licenseStatus = "EXPIRED",
                licensePlanName = "1 Aylık Standart Plan (Süresi Doldu)",
                licenseEndTimestamp = now - (3L * 24 * 60 * 60 * 1000L),
                lastActiveDate = "3 gün önce",
                monthlyProductionPieces = 9800,
                monthlyTotalRevenue = 145000.0,
                monthlyExpenses = 35000.0,
                monthlyStaffSalaries = 92000.0,
                monthlyFasonIncome = 25000.0,
                monthlyFasonExpense = 14000.0,
                activeFasonJobsCount = 1,
                fasonDetailsSummary = "1 Parti Yaka-Manşet Tela Presi",
                latitude = 41.0890,
                longitude = 28.9950,
                firstUsageTimestamp = now - (70L * 24 * 60 * 60 * 1000L), // 70 gündür kayıtlı
                totalPlatformSpent = 4000.0,
                totalPaidTransactionsCount = 2,
                foremanEmail = "kadir.kesimci@gmail.com",
                accountantEmail = ""
            )
        )
    )

    // Prepopulate referral profile and sample invited friends
    db.referralDao().insertOrUpdateProfile(
        ReferralProfileEntity(
            id = 1,
            referralCode = "TEKSTIL-8492",
            invitedCount = 2,
            targetCount = 10,
            rewardEarned = false,
            rewardClaimed = false,
            rewardDurationMonths = 3
        )
    )
    db.referralDao().insertReferralFriend(
        ReferralFriendEntity(
            friendName = "Ahmet Güneş",
            workshopName = "Güneş Konfeksiyon & Atölye",
            phoneOrEmail = "0532 *** **12",
            inviteDate = "2026-08-20",
            status = "Kayıt Oldu & Aktif",
            referralCodeUsed = "TEKSTIL-8492"
        )
    )
    db.referralDao().insertReferralFriend(
        ReferralFriendEntity(
            friendName = "Mustafa Çelik",
            workshopName = "Çelik Tekstil & Triko",
            phoneOrEmail = "mustafa@celiktriko.com",
            inviteDate = "2026-08-25",
            status = "Kayıt Oldu & Aktif",
            referralCodeUsed = "TEKSTIL-8492"
        )
    )
}

