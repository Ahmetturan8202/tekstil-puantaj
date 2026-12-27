package com.example.ui.screens

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import com.example.ui.theme.LocalAppColors

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BatchOutputEntity
import com.example.data.model.ExpenseCategories
import com.example.data.model.ExpenseEntity
import com.example.data.model.IncomeCategories
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.data.model.JobBatchWithProgress
import com.example.data.model.MonthlyFinancialSummary
import com.example.data.model.ProfitComparisonAnalysis
import com.example.data.model.TrendDirection
import com.example.ui.components.AddIncomeDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.ReceiveBatchPaymentDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPurpleBg
import com.example.ui.theme.AccentPurpleFg
import com.example.ui.theme.BackgroundSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentBorder
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateBorder
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceSleek
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextMutedSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.util.NumberFormatUtils
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TimeUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionProfitScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    // Parça başı maliyet: ayın güncel giderleri / üretilen adet (canlı hesaplanır)
    val summary by viewModel.monthlyFinancialSummary.collectAsStateWithLifecycle()
    val allBatches by viewModel.batchesWithProgress.collectAsStateWithLifecycle()
    val planned = allBatches.filter { !it.isCompleted }.sumOf { it.batch.targetQuantity }
    val live = com.example.ui.components.LivePieceCostBase(summary.totalAllExpenses, summary.totalPiecesProducedThisMonth, planned)
    androidx.compose.runtime.CompositionLocalProvider(com.example.ui.components.LocalLivePieceCost provides live) {
        ProductionProfitScreenContent(viewModel, modifier)
    }
}

@Composable
private fun ProductionProfitScreenContent(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val batchesWithProgress by viewModel.batchesWithProgress.collectAsStateWithLifecycle()
    val incomes by viewModel.incomesForMonth.collectAsStateWithLifecycle()
    val expenses by viewModel.expensesForMonth.collectAsStateWithLifecycle()
    val financialSummary by viewModel.monthlyFinancialSummary.collectAsStateWithLifecycle()
    val profitAnalysis by viewModel.profitComparisonAnalysis.collectAsStateWithLifecycle()

    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Partiler, 1: Gelirler, 2: Giderler, 3: Finans & Kâr

    // Dialog state holders
    var showAddBatchDialog by remember { mutableStateOf(false) }
    var editingBatch by remember { mutableStateOf<JobBatchEntity?>(null) }
    var receivingPaymentBatch by remember { mutableStateOf<JobBatchWithProgress?>(null) }
    var outputLoggingBatch by remember { mutableStateOf<JobBatchWithProgress?>(null) }
    var viewingOutputsBatch by remember { mutableStateOf<JobBatchWithProgress?>(null) }
    var showAddIncomeDialog by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<IncomeEntity?>(null) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    // Üst kısım (başlık, ay, sekmeler) liste kaydırılınca yukarı kayar, geri kaydırınca geri gelir
    var headerHeight by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var headerOffset by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val headerScroll = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): androidx.compose.ui.geometry.Offset {
                val next = (headerOffset + available.y).coerceIn(-headerHeight.toFloat(), 0f)
                val used = next - headerOffset
                headerOffset = next
                return androidx.compose.ui.geometry.Offset(0f, used)
            }
        }
    }
    Column(
        modifier = modifier.fillMaxSize()
            .nestedScroll(headerScroll)
            .clipToBounds()
    ) {
      Column(
        Modifier.layout { measurable, constraints ->
            val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
            if (headerHeight != p.height) headerHeight = p.height
            val off = kotlin.math.round(headerOffset).toInt()
            layout(p.width, (p.height + off).coerceAtLeast(0)) { p.place(0, off) }
        }
      ) {
        // Başlık + ay seçici + segmentli alt sekmeler
        com.example.ui.components.ScreenHeader(title = "Fason ve gider", subtitle = "Gelen işler, gelir, gider ve kâr", help = "Fason: başka firmadan aldığınız işlerdir (parti).\n\n• Yeni bir iş gelince parti olarak ekleyin, kaç adet ve kaç liradan olduğunu yazın.\n• Her gün ne kadar ürettiğinizi girin.\n• Firmadan para aldıkça gelir olarak kaydedin.\n• Kira, elektrik gibi masrafları gider olarak ekleyin.\n\nUygulama ayın sonunda ne kadar kâr ettiğinizi hesaplar.")
        com.example.ui.components.PeriodSwitcher(
            label = TimeUtils.formatYearMonthToDisplay(selectedYearMonth),
            onPrevious = { viewModel.goToPreviousMonth() },
            onNext = { viewModel.goToNextMonth() },
            previousDescription = "Önceki Ay",
            nextDescription = "Sonraki Ay",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        val subTabs = listOf(
            Triple("İşler", Icons.Default.PrecisionManufacturing, 0),
            Triple("Gelir (${incomes.size})", Icons.Default.Payments, 1),
            Triple("Gider (${expenses.size})", Icons.Default.ReceiptLong, 2),
            Triple("Kâr", Icons.Default.Analytics, 3)
        )
        val segColors = com.example.ui.theme.LocalAppColors.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(segColors.surfaceContainer, RoundedCornerShape(20.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            subTabs.forEach { (label, icon, index) ->
                val sel = selectedSubTab == index
                Surface(
                    onClick = { selectedSubTab = index },
                    shape = RoundedCornerShape(16.dp),
                    color = if (sel) segColors.surface else Color.Transparent,
                    shadowElevation = if (sel) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (sel) segColors.primary else segColors.textSecondary)
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = if (sel) segColors.textPrimary else segColors.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
      }

        // Sub-Tab Content
        when (selectedSubTab) {
            0 -> BatchesTabContent(
                batches = batchesWithProgress,
                onAddBatch = { showAddBatchDialog = true },
                onEditBatch = { editingBatch = it.batch },
                onLogOutput = { outputLoggingBatch = it },
                onViewOutputs = { viewingOutputsBatch = it },
                onReceivePayment = { receivingPaymentBatch = it },
                onDeleteBatch = { viewModel.deleteBatch(it.batch.id) },
                onToggleStatus = { batch ->
                    val nextStatus = if (batch.batch.status == "COMPLETED") "ACTIVE" else "COMPLETED"
                    viewModel.updateBatchStatus(batch.batch, nextStatus)
                }
            )
            1 -> IncomesTabContent(
                incomes = incomes,
                batches = batchesWithProgress.map { it.batch },
                totalIncome = financialSummary.totalActualIncome,
                onAddIncome = { showAddIncomeDialog = true },
                onEditIncome = { editingIncome = it },
                onDeleteIncome = { viewModel.deleteIncome(it.id) }
            )
            2 -> ExpensesTabContent(
                expenses = expenses,
                totalExpense = financialSummary.totalFactoryExpenses,
                onAddExpense = { showAddExpenseDialog = true },
                onEditExpense = { editingExpense = it },
                onDeleteExpense = { viewModel.deleteExpense(it.id, it.title) }
            )
            3 -> FinancialProfitTabContent(
                financialSummary = financialSummary,
                profitAnalysis = profitAnalysis,
                selectedYearMonth = selectedYearMonth,
                onGoToExpenses = { selectedSubTab = 2 },
                onGoToIncomes = { selectedSubTab = 1 },
                onGoToBatches = { selectedSubTab = 0 }
            )
        }
    }

    // Dialog 1: Add/Edit Job Batch Dialog
    if (showAddBatchDialog || editingBatch != null) {
        AddEditJobBatchDialog(
            batchToEdit = editingBatch,
            onDismiss = {
                showAddBatchDialog = false
                editingBatch = null
            },
            onSave = { batch ->
                viewModel.addOrUpdateBatch(batch)
                showAddBatchDialog = false
                editingBatch = null
            }
        )
    }

    // Dialog: Receive Payment from Batch Dialog
    receivingPaymentBatch?.let { batchProgress ->
        ReceiveBatchPaymentDialog(
            batchWithProgress = batchProgress,
            onDismiss = { receivingPaymentBatch = null },
            onConfirmPayment = { amount, date, method, note ->
                viewModel.receiveBatchPayment(
                    batch = batchProgress.batch,
                    amount = amount,
                    paymentDate = date,
                    paymentMethod = method,
                    note = note,
                    onComplete = { receivingPaymentBatch = null }
                )
            }
        )
    }

    // Dialog: Add / Edit Income Dialog
    if (showAddIncomeDialog || editingIncome != null) {
        AddIncomeDialog(
            initialIncome = editingIncome,
            batches = batchesWithProgress.map { it.batch },
            selectedYearMonth = selectedYearMonth,
            onDismiss = {
                showAddIncomeDialog = false
                editingIncome = null
            },
            onSaveIncome = { title, amount, category, date, method, batchId, note ->
                val ym = if (date.length >= 7) date.take(7) else selectedYearMonth
                val client = batchId?.let { bId -> batchesWithProgress.find { it.batch.id == bId }?.batch?.clientName }
                val income = IncomeEntity(
                    id = editingIncome?.id ?: 0L,
                    title = title,
                    amount = amount,
                    category = category,
                    date = date,
                    yearMonth = ym,
                    batchId = batchId,
                    clientName = client,
                    paymentMethod = method,
                    note = note
                )
                viewModel.addOrUpdateIncome(income)
                showAddIncomeDialog = false
                editingIncome = null
            }
        )
    }

    // Dialog 2: Add Daily Output Dialog
    outputLoggingBatch?.let { batchProgress ->
        AddDailyOutputDialog(
            batchProgress = batchProgress,
            onDismiss = { outputLoggingBatch = null },
            onSaveOutput = { qty, date, note ->
                viewModel.addBatchOutput(
                    batchId = batchProgress.batch.id,
                    quantity = qty,
                    date = date,
                    note = note
                )
                outputLoggingBatch = null
            }
        )
    }

    // Dialog 3: View Batch Past Outputs Dialog
    viewingOutputsBatch?.let { batchProgress ->
        ViewBatchOutputsDialog(
            batchProgress = batchProgress,
            onDismiss = { viewingOutputsBatch = null },
            onDeleteOutput = { outputId ->
                viewModel.deleteBatchOutput(outputId)
            }
        )
    }

    // Dialog 4: Add/Edit Factory Expense Dialog
    if (showAddExpenseDialog || editingExpense != null) {
        AddEditExpenseDialog(
            expenseToEdit = editingExpense,
            currentYearMonth = selectedYearMonth,
            onDismiss = {
                showAddExpenseDialog = false
                editingExpense = null
            },
            onSave = { expense ->
                viewModel.addOrUpdateExpense(expense)
                showAddExpenseDialog = false
                editingExpense = null
            }
        )
    }
}

// -------------------------------------------------------------
// TAB 1: BATCHES & DAILY PRODUCTION (FASON PARTİLER & GÜNLÜK HEDEF)
// -------------------------------------------------------------
@Composable
fun BatchesTabContent(
    batches: List<JobBatchWithProgress>,
    onAddBatch: () -> Unit,
    onEditBatch: (JobBatchWithProgress) -> Unit,
    onLogOutput: (JobBatchWithProgress) -> Unit,
    onViewOutputs: (JobBatchWithProgress) -> Unit,
    onReceivePayment: (JobBatchWithProgress) -> Unit,
    onDeleteBatch: (JobBatchWithProgress) -> Unit,
    onToggleStatus: (JobBatchWithProgress) -> Unit
) {
    val activeBatches = batches.filter { it.batch.status == "ACTIVE" }
    val completedBatches = batches.filter { it.batch.status == "COMPLETED" }

    var filterActiveOnly by remember { mutableStateOf(false) }

    val displayedBatches = if (filterActiveOnly) activeBatches else batches

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary KPI Banner
        item {
            val totalBatchRevenue = batches.sumOf { it.totalRevenue }
            val totalEarnedRevenue = batches.sumOf { it.earnedRevenue }
            val totalCollected = batches.sumOf { it.totalCollected }
            val totalRemainingPayment = (totalBatchRevenue - totalCollected).coerceAtLeast(0.0)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gelen işlerin özeti",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${activeBatches.size} Aktif",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusPresentFg,
                                modifier = Modifier
                                    .background(StatusPresentBg, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${completedBatches.size} Bitti",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMutedSleek,
                                modifier = Modifier
                                    .background(SurfaceVariantSleek, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Order Value
                        KpiBox(
                            title = "İşlerin tutarı",
                            value = String.format(Locale("tr", "TR"), "%,.0f ₺", totalBatchRevenue),
                            icon = Icons.Default.Payments,
                            bgColor = PrimaryContainerSleek.copy(alpha = 0.5f),
                            fgColor = PrimarySleek,
                            modifier = Modifier.weight(1f)
                        )
                        // Total Collected
                        KpiBox(
                            title = "Alınan para",
                            value = String.format(Locale("tr", "TR"), "%,.0f ₺", totalCollected),
                            icon = Icons.Default.CheckCircle,
                            bgColor = StatusPresentBg,
                            fgColor = StatusPresentFg,
                            modifier = Modifier.weight(1f)
                        )
                        // Remaining Balance to collect
                        KpiBox(
                            title = "Alınacak para",
                            value = String.format(Locale("tr", "TR"), "%,.0f ₺", totalRemainingPayment),
                            icon = Icons.Default.HourglassTop,
                            bgColor = StatusLateBg,
                            fgColor = StatusLateFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Action Bar: Add Batch Button & Filter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAddBatch,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.testTag("add_batch_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Yeni iş ekle", fontWeight = FontWeight.Bold)
                }

                FilterChip(
                    selected = filterActiveOnly,
                    onClick = { filterActiveOnly = !filterActiveOnly },
                    label = { Text(if (filterActiveOnly) "Devam edenler" else "Tüm işler") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryContainerSleek,
                        selectedLabelColor = PrimarySleek
                    )
                )
            }
        }

        if (displayedBatches.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.PrecisionManufacturing,
                    title = "Henüz kayıtlı parti iş bulunmuyor.",
                    description = "Fason işinizi, birim fiyatını ve teslim tarihini kaydederek günlük üretim ve kârlılığı takip edebilirsiniz.",
                    actionLabel = "Yeni iş ekle",
                    onActionClick = onAddBatch,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(displayedBatches, key = { it.batch.id }) { batchProgress ->
                JobBatchCard(
                    batchProgress = batchProgress,
                    onEdit = { onEditBatch(batchProgress) },
                    onLogOutput = { onLogOutput(batchProgress) },
                    onViewOutputs = { onViewOutputs(batchProgress) },
                    onReceivePayment = { onReceivePayment(batchProgress) },
                    onDelete = { onDeleteBatch(batchProgress) },
                    onToggleStatus = { onToggleStatus(batchProgress) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun JobBatchCard(
    batchProgress: JobBatchWithProgress,
    onEdit: () -> Unit,
    onLogOutput: () -> Unit,
    onViewOutputs: () -> Unit,
    onReceivePayment: () -> Unit,
    onDelete: () -> Unit,
    onToggleStatus: () -> Unit
) {
    val batch = batchProgress.batch
    val isCompleted = batchProgress.isCompleted

    val statusBg = if (isCompleted) StatusPresentBg else if (batchProgress.daysRemaining < 0) StatusAbsentBg else StatusLateBg
    val statusFg = if (isCompleted) StatusPresentFg else if (batchProgress.daysRemaining < 0) StatusAbsentFg else StatusLateFg
    val statusBorder = if (isCompleted) StatusPresentBorder else if (batchProgress.daysRemaining < 0) StatusAbsentBorder else StatusLateBorder

    val totalRev = batchProgress.totalRevenue
    val collected = batchProgress.totalCollected
    val remainingToCollect = (totalRev - collected).coerceAtLeast(0.0)
    val isFullyPaid = collected >= totalRev && totalRev > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("batch_card_${batch.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Batch Code, Client Name & Deadline Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = batch.batchCode,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek,
                            modifier = Modifier
                                .background(PrimaryContainerSleek, RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = batch.clientName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = batch.itemName,
                        fontSize = 13.sp,
                        color = TextSecondarySleek,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Deadline Status Badge
                Surface(
                    color = statusBg,
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(1.dp, statusBorder)
                ) {
                    Text(
                        text = batchProgress.deadlineStatusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pricing & Quantity Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundSleek, MaterialTheme.shapes.small)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Toplam Parti", fontSize = 11.sp, color = TextMutedSleek)
                    Text(
                        "${String.format(Locale("tr", "TR"), "%,d", batch.targetQuantity)} Adet",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                }
                Column {
                    Text("Fason Fiyatı", fontSize = 11.sp, color = TextMutedSleek)
                    Text(
                        "${String.format(Locale("tr", "TR"), "%.2f", batch.unitPrice)} ₺ / adet",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Toplam Gelir", fontSize = 11.sp, color = TextMutedSleek)
                    Text(
                        String.format(Locale("tr", "TR"), "%,.0f ₺", batchProgress.totalRevenue),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            com.example.ui.components.LivePieceCostRow(
                unitPrice = batch.unitPrice,
                quantity = (batch.targetQuantity - batchProgress.totalProduced).coerceAtLeast(0).let { if (it == 0) batch.targetQuantity else it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar & Percentage
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Üretilen: ${String.format(Locale("tr", "TR"), "%,d", batchProgress.totalProduced)} / ${String.format(Locale("tr", "TR"), "%,d", batch.targetQuantity)} adet",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondarySleek
                    )
                    Text(
                        text = "%${String.format(Locale("tr", "TR"), "%.1f", batchProgress.completionPercentage * 100f)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) StatusPresentFg else PrimarySleek
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { batchProgress.completionPercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (isCompleted) StatusPresentFg else PrimarySleek,
                    trackColor = OutlineVariantSleek
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // CRITICAL FEATURE: Daily Target Calculation Banner
            if (!isCompleted) {
                Surface(
                    color = AccentPurpleBg.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, AccentPurpleFg.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = AccentPurpleFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Termine Yetişmek İçin Günlük Hedef:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AccentPurpleFg
                                )
                                Text(
                                    text = "${String.format(Locale("tr", "TR"), "%,d", batchProgress.requiredDailyOutput)} Adet / Gün",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentPurpleFg
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Kalan Adet", fontSize = 10.sp, color = TextMutedSleek)
                            Text(
                                "${String.format(Locale("tr", "TR"), "%,d", batchProgress.remainingQuantity)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Payment Collection Status Box
            Surface(
                color = if (isFullyPaid) StatusPresentBg.copy(alpha = 0.4f) else PrimaryContainerSleek.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, if (isFullyPaid) StatusPresentBorder else OutlineVariantSleek),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isFullyPaid) Icons.Default.CheckCircle else Icons.Default.Payments,
                                contentDescription = null,
                                tint = if (isFullyPaid) StatusPresentFg else PrimarySleek,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFullyPaid) "Ödeme Tamamlandı" else "Tahsilat Durumu",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFullyPaid) StatusPresentFg else PrimarySleek
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tahsil Edilen: ${String.format(Locale("tr", "TR"), "%,.0f ₺", collected)} / ${String.format(Locale("tr", "TR"), "%,.0f ₺", totalRev)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimarySleek
                        )
                    }

                    if (!isFullyPaid) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Alınacak para", fontSize = 10.sp, color = TextMutedSleek)
                            Text(
                                text = String.format(Locale("tr", "TR"), "%,.0f ₺", remainingToCollect),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusLateFg
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Tier 1: Ödeme Al & Çıktı Ekle (Spacious, Side-by-side, No Text Wrap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ödeme Al (Tahsilat) Button
                Button(
                    onClick = onReceivePayment,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ödeme Al",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Çıktı Ekle (Günlük Üretim) Button
                Button(
                    onClick = onLogOutput,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Çıktı Ekle",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons Tier 2: Output Logs, Edit, Delete, Toggle Complete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View Outputs Log Button
                OutlinedButton(
                    onClick = onViewOutputs,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(1.dp, OutlineSleek),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Default.FormatListNumbered,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = TextSecondarySleek
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Üretim Geçmişi",
                        fontSize = 11.5.sp,
                        color = TextSecondarySleek,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Edit Batch Button
                Surface(
                    onClick = onEdit,
                    shape = MaterialTheme.shapes.extraSmall,
                    color = PrimaryContainerSleek.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Parti Düzenle",
                            tint = PrimarySleek,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Delete Batch Button
                Surface(
                    onClick = onDelete,
                    shape = MaterialTheme.shapes.extraSmall,
                    color = StatusAbsentBg,
                    border = BorderStroke(1.dp, StatusAbsentBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Parti Sil",
                            tint = StatusAbsentFg,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: INCOMES LIST & ENTRY (GELİRLER VE TAHSİLATLAR)
// -------------------------------------------------------------
@Composable
fun IncomesTabContent(
    incomes: List<IncomeEntity>,
    batches: List<JobBatchEntity>,
    totalIncome: Double,
    onAddIncome: () -> Unit,
    onEditIncome: (IncomeEntity) -> Unit,
    onDeleteIncome: (IncomeEntity) -> Unit
) {
    val batchMap = remember(batches) { batches.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Income Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Bu ay alınan para", fontSize = 12.sp, color = TextMutedSleek)
                        Text(
                            text = String.format(Locale("tr", "TR"), "%,.0f ₺", totalIncome),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusPresentFg
                        )
                        Text(
                            text = "${incomes.size} kayıt",
                            fontSize = 11.sp,
                            color = TextSecondarySleek
                        )
                    }

                    Button(
                        onClick = onAddIncome,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentFg),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("add_income_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gelir ekle", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        if (incomes.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.Payments,
                    title = "Bu aya ait kaydedilmiş gelir bulunmuyor.",
                    description = "Fason partilerinden aldığınız ödemeleri veya harici diğer gelirleri ekleyip takip edebilirsiniz.",
                    actionLabel = "Gelir Ekle",
                    onActionClick = onAddIncome,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(incomes, key = { it.id }) { income ->
                val associatedBatch = income.batchId?.let { batchMap[it] }
                IncomeItemCard(
                    income = income,
                    associatedBatch = associatedBatch,
                    onEdit = { onEditIncome(income) },
                    onDelete = { onDeleteIncome(income) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun IncomeItemCard(
    income: IncomeEntity,
    associatedBatch: JobBatchEntity?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = income.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusPresentFg,
                        modifier = Modifier
                            .background(StatusPresentBg, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = income.date,
                        fontSize = 11.sp,
                        color = TextMutedSleek
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = income.paymentMethod,
                        fontSize = 10.sp,
                        color = TextSecondarySleek,
                        modifier = Modifier
                            .background(SurfaceVariantSleek, RoundedCornerShape(6.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = income.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )

                if (associatedBatch != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "📦 Parti: ${associatedBatch.batchCode} - ${associatedBatch.clientName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimarySleek
                    )
                }

                if (!income.note.isNullOrBlank()) {
                    Text(
                        text = income.note,
                        fontSize = 11.sp,
                        color = TextSecondarySleek,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format(Locale("tr", "TR"), "+%,.0f ₺", income.amount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatusPresentFg
                )

                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Geliri Düzenle", tint = PrimarySleek, modifier = Modifier.size(18.dp))
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Geliri Sil", tint = StatusAbsentFg, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: FINANCIAL & NET PROFIT ANALYSIS (FİNANS & AYLIK NET KÂR)
// -------------------------------------------------------------
@Composable
fun FinancialProfitTabContent(
    financialSummary: MonthlyFinancialSummary,
    profitAnalysis: ProfitComparisonAnalysis,
    selectedYearMonth: String,
    onGoToExpenses: () -> Unit,
    onGoToIncomes: () -> Unit,
    onGoToBatches: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Main Net Profit Highlight Card
        val isProfitPositive = financialSummary.netProfit >= 0
        val profitColor = if (isProfitPositive) StatusPresentFg else StatusAbsentFg
        val profitBg = if (isProfitPositive) StatusPresentBg else StatusAbsentBg
        val profitBorder = if (isProfitPositive) StatusPresentBorder else StatusAbsentBorder

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, if (isProfitPositive) PrimarySleek.copy(alpha = 0.5f) else StatusAbsentBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} - Bu ayın hesabı",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondarySleek
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Net Profit Amount Display
                Surface(
                    color = profitBg,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, profitBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (financialSummary.netProfit < 0) "BU AY ZARAR" else "BU AY KALAN KÂR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = profitColor,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format(Locale("tr", "TR"), "%,.0f ₺", financialSummary.netProfit),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = profitColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kâr oranı: %${String.format(Locale("tr", "TR"), "%.1f", financialSummary.profitMarginPercentage)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = profitColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Breakdown: Fason Geliri vs Tahsil Edilen vs Toplam Giderler
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Revenue (Tahsil Edilen Gelir)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onGoToIncomes() },
                        color = BackgroundSleek,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = StatusPresentFg, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Alınan para", fontSize = 11.sp, color = TextMutedSleek)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale("tr", "TR"), "%,.0f ₺", financialSummary.totalActualIncome),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusPresentFg
                            )
                            Text(
                                text = "İşlerin tutarı: ${String.format(Locale("tr", "TR"), "%,.0f ₺", financialSummary.totalProductionRevenue)}",
                                fontSize = 10.sp,
                                color = TextMutedSleek
                            )
                        }
                    }

                    // Total Expenses
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onGoToExpenses() },
                        color = BackgroundSleek,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = StatusAbsentFg, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Toplam Giderler", fontSize = 11.sp, color = TextMutedSleek)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale("tr", "TR"), "%,.0f ₺", financialSummary.totalAllExpenses),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusAbsentFg
                            )
                            Text(
                                text = "Maaşlar + Giderler",
                                fontSize = 10.sp,
                                color = TextMutedSleek
                            )
                        }
                    }
                }
            }
        }

        // CRITICAL REQUIREMENT: Comparative Profit Analytics (Geçen Aya ve Ortalamaya Göre Kıyaslama)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = PrimarySleek,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Geçen Ay & Ortalama Kıyaslama Analizi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Comparison Boxes Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Box 1: Geçen Aya Göre Değişim
                    val prevPct = profitAnalysis.profitChangePercentage
                    val isUp = prevPct != null && prevPct > 0

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = if (isUp) StatusPresentBg.copy(alpha = 0.6f) else StatusLateBg.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (isUp) StatusPresentBorder else StatusLateBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Geçen Aya Göre", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextSecondarySleek)
                            Spacer(modifier = Modifier.height(4.dp))
                            if (prevPct != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = if (isUp) StatusPresentFg else StatusAbsentFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${if (isUp) "+" else ""}%${String.format(Locale("tr", "TR"), "%.1f", prevPct)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isUp) StatusPresentFg else StatusAbsentFg
                                    )
                                }
                                Text(
                                    text = "Geçen Ay: ${String.format(Locale("tr", "TR"), "%,.0f ₺", profitAnalysis.previousMonthProfit ?: 0.0)}",
                                    fontSize = 10.sp,
                                    color = TextMutedSleek
                                )
                            } else {
                                Text("İlk Ay Verisi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                            }
                        }
                    }

                    // Box 2: Genel Ortalamaya Göre Durum
                    val avgPct = profitAnalysis.comparisonToAveragePercentage
                    val isAvgPositive = avgPct != null && avgPct >= 0

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = if (isAvgPositive) PrimaryContainerSleek.copy(alpha = 0.6f) else StatusLateBg.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (isAvgPositive) PrimarySleek.copy(alpha = 0.3f) else StatusLateBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Genel Ortalamaya Göre", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextSecondarySleek)
                            Spacer(modifier = Modifier.height(4.dp))
                            if (avgPct != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isAvgPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = if (isAvgPositive) PrimarySleek else StatusLateFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${if (isAvgPositive) "+" else ""}%${String.format(Locale("tr", "TR"), "%.1f", avgPct)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isAvgPositive) PrimarySleek else StatusLateFg
                                    )
                                }
                                Text(
                                    text = "Ort. Kâr: ${String.format(Locale("tr", "TR"), "%,.0f ₺", profitAnalysis.averageHistoricalProfit)}",
                                    fontSize = 10.sp,
                                    color = TextMutedSleek
                                )
                            } else {
                                Text("Hesaplanıyor", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Smart AI / Expert Analysis Message Card
                Surface(
                    color = AccentPurpleBg.copy(alpha = 0.4f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, AccentPurpleFg.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = AccentPurpleFg,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = profitAnalysis.analysisSummaryMessage,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = AccentPurpleFg,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Cost Structure Breakdown (Maliyet Detay Dağılımı)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Maliyet ve Gider Dağılımı",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                    TextButton(onClick = onGoToExpenses) {
                        Text("Giderleri Yönet >", fontSize = 12.sp, color = PrimarySleek, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Payroll Row
                CostRowItem(
                    title = "Henüz ödenmemiş maaşlar",
                    amount = (financialSummary.totalAllExpenses - financialSummary.totalFactoryExpenses).coerceAtLeast(0.0),
                    total = financialSummary.totalAllExpenses,
                    categoryColor = PrimarySleek
                )

                HorizontalDivider(color = OutlineVariantSleek, modifier = Modifier.padding(vertical = 8.dp))

                // Workshop Expenses Row
                CostRowItem(
                    title = "Atölye / Fabrika İşletme Giderleri",
                    amount = financialSummary.totalFactoryExpenses,
                    total = financialSummary.totalAllExpenses,
                    categoryColor = AccentOrange
                )

                // Category Breakdowns
                if (financialSummary.expenseBreakdownByCategory.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Gider Kategorileri:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMutedSleek)
                    Spacer(modifier = Modifier.height(4.dp))

                    financialSummary.expenseBreakdownByCategory.forEach { (cat, amt) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• $cat", fontSize = 12.sp, color = TextSecondarySleek)
                            Text(
                                String.format(Locale("tr", "TR"), "%,.0f ₺", amt),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimarySleek
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun CostRowItem(
    title: String,
    amount: Double,
    total: Double,
    categoryColor: Color
) {
    val percentage = if (total > 0) (amount / total).toFloat() else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimarySleek)
            Text(
                String.format(Locale("tr", "TR"), "%,.0f ₺", amount),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimarySleek
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { percentage.coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = categoryColor,
                trackColor = OutlineVariantSleek
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "%${String.format(Locale("tr", "TR"), "%.1f", percentage * 100f)}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondarySleek
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 3: WORKSHOP EXPENSES LIST & ENTRY (İŞLETME GİDERLERİ)
// -------------------------------------------------------------
@Composable
fun ExpensesTabContent(
    expenses: List<ExpenseEntity>,
    totalExpense: Double,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Bu ayki giderler", fontSize = 12.sp, color = TextMutedSleek)
                        Text(
                            text = String.format(Locale("tr", "TR"), "%,.0f ₺", totalExpense),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusAbsentFg
                        )
                        Text(
                            text = "${expenses.size} kayıt",
                            fontSize = 11.sp,
                            color = TextSecondarySleek
                        )
                    }

                    Button(
                        onClick = onAddExpense,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("add_expense_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gider Ekle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (expenses.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "Bu aya ait kaydedilmiş gider bulunmuyor.",
                    description = "Kira, elektrik, iplik/aksesuar veya yemekhane gibi harcamalarınızı ekleyerek net kârınızı hesaplayabilirsiniz.",
                    actionLabel = "Gider Ekle",
                    onActionClick = onAddExpense,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(expenses, key = { it.id }) { expense ->
                ExpenseItemCard(
                    expense = expense,
                    onEdit = { onEditExpense(expense) },
                    onDelete = { onDeleteExpense(expense) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun ExpenseItemCard(
    expense: ExpenseEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceSleek),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = expense.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek,
                        modifier = Modifier
                            .background(PrimaryContainerSleek, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (expense.isRecurring) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = LocalAppColors.current.statusLeaveBg,
                            border = BorderStroke(1.dp, LocalAppColors.current.statusLeaveBorder)
                        ) {
                            Text(
                                text = "🔁 Her Ay Sabit",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LocalAppColors.current.statusLeaveFg,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = expense.date.split("-").let { p -> if (p.size == 3) "${p[2]}.${p[1]}.${p[0]}" else expense.date },
                    fontSize = 11.sp,
                    color = TextMutedSleek,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = expense.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )

                if (!expense.note.isNullOrBlank()) {
                    Text(
                        text = expense.note,
                        fontSize = 11.sp,
                        color = TextSecondarySleek,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format(Locale("tr", "TR"), "-%,.0f ₺", expense.amount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatusAbsentFg
                )

                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Gideri Düzenle", tint = PrimarySleek, modifier = Modifier.size(18.dp))
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Gideri Sil", tint = StatusAbsentFg, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOG 1: ADD / EDIT JOB BATCH DIALOG (YENİ PARTİ İŞ EKLEME)
// -------------------------------------------------------------
@Composable
fun AddEditJobBatchDialog(
    batchToEdit: JobBatchEntity?,
    onDismiss: () -> Unit,
    onSave: (JobBatchEntity) -> Unit
) {
    var batchCode by remember { mutableStateOf(batchToEdit?.batchCode ?: "PRT-${SimpleDateFormat("yyyy-MM", Locale.US).format(System.currentTimeMillis())}-${(100..999).random()}") }
    var clientName by remember { mutableStateOf(batchToEdit?.clientName ?: "") }
    var itemName by remember { mutableStateOf(batchToEdit?.itemName ?: "") }
    var targetQuantityStr by remember { mutableStateOf(batchToEdit?.targetQuantity?.toString() ?: "") }
    var unitPriceStr by remember { mutableStateOf(batchToEdit?.unitPrice?.toString() ?: "") }
    var startDate by remember { mutableStateOf(batchToEdit?.startDate ?: TimeUtils.getTodayDateString()) }
    var deadlineDate by remember {
        mutableStateOf(
            batchToEdit?.deadlineDate ?: run {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, 14)
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            }
        )
    }
    var note by remember { mutableStateOf(batchToEdit?.note ?: "") }
    var status by remember { mutableStateOf(batchToEdit?.status ?: "ACTIVE") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(top = 20.dp, bottom = 40.dp)
                .verticalScroll(rememberScrollState()),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (batchToEdit == null) "Yeni Fason Parti Ekle" else "Parti Bilgilerini Düzenle",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextMutedSleek)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = batchCode,
                    onValueChange = { batchCode = it },
                    label = { Text("Parti / İş Emri No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Müşteri / Marka (Örn. Zara, LCW)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Model / Ürün Adı (Örn. Polo Yaka T-Shirt)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetQuantityStr,
                        onValueChange = { targetQuantityStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Toplam Adet") },
                        visualTransformation = com.example.util.ThousandsTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitPriceStr,
                        onValueChange = { v -> val s = v.replace(',', '.').filter { it.isDigit() || it == '.' }; if (s.count { it == '.' } <= 1) unitPriceStr = s },
                        label = { Text("Fason Birim (₺)") },
                        visualTransformation = com.example.util.ThousandsTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Estimated Total Calculation Box
                val qty = targetQuantityStr.toIntOrNull() ?: 0
                val price = unitPriceStr.toDoubleOrNull() ?: 0.0
                if (qty > 0 && price > 0) {
                    Surface(
                        color = StatusPresentBg,
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bu işten alınacak toplam para: ${String.format(Locale("tr", "TR"), "%,.2f ₺", qty * price)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusPresentFg,
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                com.example.ui.components.LivePieceCostRow(unitPrice = price, quantity = qty, showExplanation = true, extraPlanned = if (batchToEdit == null) qty else 0)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Başlangıç (YYYY-AA-GG)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deadlineDate,
                        onValueChange = { deadlineDate = it },
                        label = { Text("Teslim Tarihi (Termin)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Açıklama / Kumaş & Beden Notları") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                errorMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = msg, color = StatusAbsentFg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("İptal")
                    }
                    Button(
                        onClick = {
                            if (clientName.isBlank() || itemName.isBlank()) {
                                errorMessage = "Lütfen müşteri adı ve ürün modelini giriniz."
                                return@Button
                            }
                            val targetQty = targetQuantityStr.toIntOrNull()
                            if (targetQty == null || targetQty <= 0) {
                                errorMessage = "Lütfen geçerli bir toplam adet giriniz."
                                return@Button
                            }
                            val unitPrice = unitPriceStr.toDoubleOrNull()
                            if (unitPrice == null || unitPrice <= 0) {
                                errorMessage = "Lütfen geçerli bir fason birim fiyatı giriniz."
                                return@Button
                            }

                            val batch = JobBatchEntity(
                                id = batchToEdit?.id ?: 0L,
                                batchCode = batchCode.ifBlank { "PRT-001" },
                                clientName = clientName.trim(),
                                itemName = itemName.trim(),
                                targetQuantity = targetQty,
                                unitPrice = unitPrice,
                                startDate = startDate.ifBlank { TimeUtils.getTodayDateString() },
                                deadlineDate = deadlineDate.ifBlank { TimeUtils.getTodayDateString() },
                                status = status,
                                note = note.ifBlank { null }
                            )
                            onSave(batch)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("Kaydet", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOG 2: ADD DAILY OUTPUT LOG DIALOG (GÜNLÜK ÇIKTI GİRİŞİ)
// -------------------------------------------------------------
@Composable
fun AddDailyOutputDialog(
    batchProgress: JobBatchWithProgress,
    onDismiss: () -> Unit,
    onSaveOutput: (quantity: Int, date: String, note: String?) -> Unit
) {
    var quantityStr by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(TimeUtils.getTodayDateString()) }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Günlük Üretim Çıktısı", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        Text("${batchProgress.batch.batchCode} - ${batchProgress.batch.clientName}", fontSize = 12.sp, color = TextMutedSleek)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextMutedSleek)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Target Requirement Helper
                Surface(
                    color = AccentPurpleBg.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.extraSmall,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bugünkü Günlük Hedef:", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AccentPurpleFg)
                        Text(
                            "${String.format(Locale("tr", "TR"), "%,d", batchProgress.requiredDailyOutput)} Adet",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPurpleFg
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Üretim Tarihi (YYYY-AA-GG)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Bugün Çıkan Adet") },
                    visualTransformation = com.example.util.ThousandsTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Increment Chips (+100, +250, +500)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(50, 100, 250, 500).forEach { inc ->
                        OutlinedButton(
                            onClick = {
                                val cur = quantityStr.toIntOrNull() ?: 0
                                quantityStr = (cur + inc).toString()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 10.dp)
                        ) {
                            Text("+$inc", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Bant / Vardiya Notu (Opsiyonel)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, color = StatusAbsentFg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("İptal")
                    }
                    Button(
                        onClick = {
                            val qty = quantityStr.toIntOrNull()
                            if (qty == null || qty <= 0) {
                                errorMsg = "Lütfen 0'dan büyük geçerli bir adet giriniz."
                                return@Button
                            }
                            onSaveOutput(qty, date, note.ifBlank { null })
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("Ekle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOG 3: VIEW BATCH OUTPUTS LOGS (GEÇMİŞ ÇIKTI LİSTESİ)
// -------------------------------------------------------------
@Composable
fun ViewBatchOutputsDialog(
    batchProgress: JobBatchWithProgress,
    onDismiss: () -> Unit,
    onDeleteOutput: (Long) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxSize(0.7f),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Geçmiş Üretim Kayıtları", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimarySleek)
                        Text("${batchProgress.batch.batchCode} - Toplam: ${String.format(Locale("tr", "TR"), "%,d", batchProgress.totalProduced)} Adet", fontSize = 12.sp, color = TextMutedSleek)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextMutedSleek)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (batchProgress.outputs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Bu partiye ait henüz günlük çıktı kaydı girilmemiş.", fontSize = 13.sp, color = TextMutedSleek)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(batchProgress.outputs, key = { it.id }) { output ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = BackgroundSleek,
                                shape = MaterialTheme.shapes.extraSmall,
                                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(output.outputDate, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextMutedSleek)
                                        Text(
                                            "${String.format(Locale("tr", "TR"), "%,d", output.quantity)} Adet Çıktı",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimarySleek
                                        )
                                        if (!output.note.isNullOrBlank()) {
                                            Text(output.note, fontSize = 11.sp, color = TextSecondarySleek)
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteOutput(output.id) }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = StatusAbsentFg, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text("Tamam", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOG 4: ADD / EDIT WORKSHOP EXPENSE (GİDER EKLEME / DÜZENLEME)
// -------------------------------------------------------------
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseDialog(
    expenseToEdit: ExpenseEntity?,
    currentYearMonth: String,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    var title by remember { mutableStateOf(expenseToEdit?.title ?: "") }
    var selectedCategory by remember { mutableStateOf(expenseToEdit?.category ?: ExpenseCategories.ALL.first()) }
    var amountStr by remember { mutableStateOf(expenseToEdit?.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(expenseToEdit?.date ?: TimeUtils.getTodayDateString()) }
    var isRecurring by remember { mutableStateOf(expenseToEdit?.isRecurring ?: false) }
    var note by remember { mutableStateOf(expenseToEdit?.note ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = SurfaceSleek)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expenseToEdit == null) "İşletme Gideri Ekle" else "Gideri Düzenle",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimarySleek
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = TextMutedSleek)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // GİDER TÜRÜ SEÇİMİ: TEK SEFERLİK vs HER AY TEKRARLAYAN
                Text("Gider Tipi / Tekrarlama Durumu", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMutedSleek)
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tek Seferlik Card
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isRecurring = false },
                        shape = MaterialTheme.shapes.small,
                        color = if (!isRecurring) PrimaryContainerSleek else BackgroundSleek,
                        border = BorderStroke(1.5.dp, if (!isRecurring) PrimarySleek else OutlineVariantSleek)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "🏷️ Tek Seferlik",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isRecurring) PrimarySleek else TextPrimarySleek
                            )
                            Text(
                                "Sadece bu aya özel",
                                fontSize = 10.sp,
                                color = TextMutedSleek
                            )
                        }
                    }

                    // Her Ay Tekrarla Card
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isRecurring = true },
                        shape = MaterialTheme.shapes.small,
                        color = if (isRecurring) LocalAppColors.current.statusLeaveBg else BackgroundSleek,
                        border = BorderStroke(1.5.dp, if (isRecurring) LocalAppColors.current.primary else OutlineVariantSleek)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "🔁 Her Ay Tekrarla",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRecurring) LocalAppColors.current.statusLeaveFg else TextPrimarySleek
                            )
                            Text(
                                "Sabit kira, aidat vb.",
                                fontSize = 10.sp,
                                color = TextMutedSleek
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Gider Başlığı (Örn. Fabrika Kirası, Elektrik)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Kategori Seçimi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMutedSleek)
                Spacer(modifier = Modifier.height(4.dp))

                // Kategori çipleri: FlowRow ile satıra sığmayan çip alt satıra iner (sıkışma yok)
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategories.ALL.forEach { cat ->
                        val isSel = cat == selectedCategory
                        Surface(
                            onClick = { selectedCategory = cat },
                            color = if (isSel) PrimaryContainerSleek else BackgroundSleek,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isSel) PrimarySleek else OutlineVariantSleek)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) PrimarySleek else TextSecondarySleek,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { v -> val s = v.replace(',', '.').filter { it.isDigit() || it == '.' }; if (s.count { it == '.' } <= 1) amountStr = s },
                    label = { Text("Tutar (₺)") },
                    visualTransformation = com.example.util.ThousandsTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tarih (YYYY-AA-GG)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Açıklama / Fatura No (Opsiyonel)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, color = StatusAbsentFg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("İptal")
                    }
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                errorMsg = "Lütfen gider başlığını yazınız."
                                return@Button
                            }
                            val amt = amountStr.toDoubleOrNull()
                            if (amt == null || amt <= 0) {
                                errorMsg = "Lütfen geçerli bir tutar giriniz."
                                return@Button
                            }

                            val ym = if (date.length >= 7) date.take(7) else currentYearMonth

                            val expense = ExpenseEntity(
                                id = expenseToEdit?.id ?: 0L,
                                title = title.trim(),
                                category = selectedCategory,
                                amount = amt,
                                date = date.ifBlank { TimeUtils.getTodayDateString() },
                                yearMonth = ym,
                                isRecurring = isRecurring,
                                note = note.ifBlank { null }
                            )
                            onSave(expense)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySleek),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text("Kaydet", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// HELPER COMPONENTS
// -------------------------------------------------------------
@Composable
fun KpiBox(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fgColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = title,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                color = fgColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
