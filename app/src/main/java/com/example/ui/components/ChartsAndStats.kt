package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyAttendanceTrend
import com.example.data.model.DayOfWeekAbsenteeismStat
import com.example.data.model.MonthlySalaryOverview
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentPinkBg
import com.example.ui.theme.AccentPinkFg
import com.example.ui.theme.OnPrimaryContainerSleek
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.OutlineVariantSleek
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentBorder
import com.example.ui.theme.StatusAbsentFg
import com.example.ui.theme.StatusEarlyBg
import com.example.ui.theme.StatusEarlyFg
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusLateFg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentBorder
import com.example.ui.theme.StatusPresentFg
import com.example.ui.theme.SurfaceVariantSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.util.TimeUtils

@Composable
fun AttendanceRingGauge(
    percentage: Float,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    gaugeColor: Color = PrimarySleek,
    trackColor: Color = OutlineVariantSleek
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage.coerceIn(0f, 100f),
        animationSpec = tween(durationMillis = 800),
        label = "gauge_anim"
    )

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondarySleek
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(76.dp)
            ) {
                Canvas(modifier = Modifier.size(76.dp)) {
                    val strokeWidth = 7.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(diameter, diameter)

                    // Background Track
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active Arc
                    drawArc(
                        color = gaugeColor,
                        startAngle = -90f,
                        sweepAngle = (animatedPercentage / 100f) * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%${animatedPercentage.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = gaugeColor
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    count: Int,
    label: String,
    color: Color,
    bgColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DepartmentAttendanceBar(
    department: String,
    attendanceRate: Float,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        attendanceRate >= 90f -> StatusPresentFg
        attendanceRate >= 75f -> PrimarySleek
        else -> StatusAbsentFg
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = department,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimarySleek
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = barColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "%${attendanceRate.toInt()}",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (attendanceRate / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = OutlineVariantSleek
        )
    }
}

/**
 * Monthly Attendance & Absenteeism Trend Bar Chart
 */
@Composable
fun MonthlyAttendanceTrendChart(
    trends: List<DailyAttendanceTrend>,
    selectedYearMonth: String,
    modifier: Modifier = Modifier
) {
    var selectedDayTrend by remember(trends) {
        mutableStateOf(trends.firstOrNull { it.presentCount > 0 || it.absentCount > 0 } ?: trends.firstOrNull())
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = PrimarySleek,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Aylık Devamsızlık & Katılım Trendi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} Günlük Dağılımı",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = PrimaryContainerSleek,
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "${trends.size} Gün",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryContainerSleek
                    )
                }
            }

            // Interactive Day Selection Info Banner
            selectedDayTrend?.let { selected ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selected.dayOfMonth}. Gün (${selected.dayName})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                            Text(
                                text = if (selected.isWorkDay) "Mesai Günü" else "Tatil / Hafta Sonu",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected.isWorkDay) PrimarySleek else TextSecondarySleek
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusPresentBg,
                                border = BorderStroke(1.dp, StatusPresentBorder)
                            ) {
                                Text(
                                    text = "Geldi: ${selected.presentCount}",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusPresentFg
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusAbsentBg,
                                border = BorderStroke(1.dp, StatusAbsentBorder)
                            ) {
                                Text(
                                    text = "Gelmedi: ${selected.absentCount}",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusAbsentFg
                                )
                            }

                            if (selected.lateCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = StatusLateBg
                                ) {
                                    Text(
                                        text = "Geç: ${selected.lateCount}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusLateFg
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scrollable Daily Chart Bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                trends.forEach { trend ->
                    val isSelected = selectedDayTrend?.date == trend.date
                    val hasData = trend.presentCount > 0 || trend.absentCount > 0
                    val absentRate = if (trend.totalEmployees > 0) {
                        (trend.absentCount.toFloat() / trend.totalEmployees.toFloat()) * 100f
                    } else 0f

                    val barColor = when {
                        !trend.isWorkDay -> OutlineVariantSleek
                        !hasData -> OutlineVariantSleek.copy(alpha = 0.5f)
                        absentRate > 20f -> StatusAbsentFg
                        trend.lateCount > 0 || trend.earlyCount > 0 -> AccentAmber
                        else -> StatusPresentFg
                    }

                    val barFillHeightRatio = if (hasData && trend.totalEmployees > 0) {
                        (trend.presentCount.toFloat() / trend.totalEmployees.toFloat()).coerceIn(0.15f, 1f)
                    } else if (trend.isWorkDay) 0.08f else 0.05f

                    Column(
                        modifier = Modifier
                            .width(26.dp)
                            .clickable { selectedDayTrend = trend },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // Bar Column
                        Box(
                            modifier = Modifier
                                .width(if (isSelected) 18.dp else 14.dp)
                                .height((80 * barFillHeightRatio).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Day number
                        Text(
                            text = trend.dayOfMonth.toString(),
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) PrimarySleek else TextSecondarySleek
                        )

                        // Day short name (Pzt, Sal...)
                        Text(
                            text = trend.dayName.take(1),
                            fontSize = 9.sp,
                            color = if (trend.isWorkDay) TextSecondarySleek else TextSecondarySleek.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusPresentFg))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tam Katılım", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AccentAmber))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Geç / Erken", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusAbsentFg))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Yüksek Devamsızlık", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                }
            }
        }
    }
}

/**
 * Day of the Week Absenteeism Analysis Component
 */
@Composable
fun DayOfWeekAbsenteeismChart(
    statsList: List<DayOfWeekAbsenteeismStat>,
    peakDayName: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = StatusAbsentFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Haftanın Günlerine Göre Devamsızlık",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "Hangi günlerde daha çok gelmeme yaşanıyor?",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                if (peakDayName.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = StatusAbsentBg,
                        border = BorderStroke(1.dp, StatusAbsentBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StatusAbsentFg, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "En Çok: $peakDayName",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusAbsentFg
                            )
                        }
                    }
                }
            }

            // Weekday bars
            statsList.forEach { dowStat ->
                val isPeak = dowStat.isPeakDay && dowStat.absentCount > 0
                val progress = (dowStat.percentageOfTotalAbsents / 100f).coerceIn(0f, 1f)

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dowStat.dayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isPeak) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isPeak) StatusAbsentFg else TextPrimarySleek
                            )
                            if (isPeak) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StatusAbsentBg
                                ) {
                                    Text(
                                        text = "Pik Gün",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusAbsentFg
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dowStat.lateCount > 0) {
                                Text(
                                    text = "${dowStat.lateCount} geç",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusLateFg
                                )
                            }
                            Text(
                                text = "${dowStat.absentCount} devamsızlık (%${dowStat.percentageOfTotalAbsents.toInt()})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPeak) StatusAbsentFg else TextSecondarySleek
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LinearProgressIndicator(
                        progress = { if (progress > 0f) progress else 0.02f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = if (isPeak) StatusAbsentFg else if (dowStat.absentCount > 0) AccentAmber else OutlineVariantSleek,
                        trackColor = SurfaceVariantSleek
                    )
                }
            }
        }
    }
}

/**
 * Salary Payment Status & Budget Section
 */
@Composable
fun SalaryPaymentStatusCard(
    salaryOverview: MonthlySalaryOverview,
    selectedYearMonth: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = PrimarySleek,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Maaş & Bordro Tahakkuk Durumu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Text(
                            text = "${TimeUtils.formatYearMonthToDisplay(selectedYearMonth)} Finansal Özeti",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = PrimaryContainerSleek,
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "Net: ${TimeUtils.formatCurrency(salaryOverview.totalNetPayable)}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimarySleek
                    )
                }
            }

            // 4 Grid KPI Boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Total Deductions (Absenteeism + Late/Early)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = StatusAbsentBg,
                    border = BorderStroke(1.dp, StatusAbsentBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingDown, contentDescription = null, tint = StatusAbsentFg, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Toplam Kesinti", style = MaterialTheme.typography.labelSmall, color = StatusAbsentFg)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "-${TimeUtils.formatCurrency(salaryOverview.totalAbsenteeismDeductions + salaryOverview.totalLateEarlyDeductions)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = StatusAbsentFg
                        )
                    }
                }

                // Overtime Earnings
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PrimaryContainerSleek,
                    border = BorderStroke(1.dp, PrimarySleek.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = PrimarySleek, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mesai Kazancı", style = MaterialTheme.typography.labelSmall, color = OnPrimaryContainerSleek)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+${TimeUtils.formatCurrency(salaryOverview.totalOvertimeEarnings)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimarySleek
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Advances Paid
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ödenen Avans", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = TimeUtils.formatCurrency(salaryOverview.totalAdvancesPaid),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                    }
                }

                // Base Payroll
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = SurfaceVariantSleek,
                    border = BorderStroke(1.dp, OutlineSleek.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondarySleek, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Taban Bütçe", style = MaterialTheme.typography.labelSmall, color = TextSecondarySleek)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = TimeUtils.formatCurrency(salaryOverview.totalBasePayroll),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                    }
                }
            }

            // Department Salary Breakdown
            if (salaryOverview.departmentSalaryMap.isNotEmpty()) {
                HorizontalDivider(color = OutlineSleek.copy(alpha = 0.3f))

                Text(
                    text = "Bölüm Bazlı Net Maaş Bütçesi",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimarySleek
                )

                val maxDeptPay = salaryOverview.departmentSalaryMap.values.maxOrNull()?.takeIf { it > 0 } ?: 1.0

                salaryOverview.departmentSalaryMap.forEach { (dept, amount) ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dept, style = MaterialTheme.typography.bodySmall, color = TextSecondarySleek)
                            Text(
                                TimeUtils.formatCurrency(amount),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimarySleek
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (amount / maxDeptPay).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PrimarySleek,
                            trackColor = SurfaceVariantSleek
                        )
                    }
                }
            }
        }
    }
}


