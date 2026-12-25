package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.local.AppDatabase
import com.example.data.model.AttendanceStatus
import com.example.util.TimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WidgetAttendanceSnapshot(
    val formattedDate: String,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val totalCount: Int
)

class AttendanceGlanceWidget : GlanceAppWidget() {

    companion object {
        const val EXTRA_OPEN_TAB = "EXTRA_OPEN_TAB"
        const val TAB_DAILY_ATTENDANCE = "DAILY_ATTENDANCE"

        private val COMPACT_SIZE = DpSize(140.dp, 110.dp)
        private val WIDE_SIZE = DpSize(250.dp, 110.dp)
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(COMPACT_SIZE, WIDE_SIZE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            loadTodaySnapshot(context)
        }
        val openAttendanceIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_TAB, TAB_DAILY_ATTENDANCE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        provideContent {
            val size = LocalSize.current
            val isWide = size.width >= 220.dp
            AttendanceWidgetContent(
                snapshot = snapshot,
                isWide = isWide,
                openIntent = openAttendanceIntent
            )
        }
    }

    private suspend fun loadTodaySnapshot(context: Context): WidgetAttendanceSnapshot {
        val today = TimeUtils.getTodayDateString()
        val formattedDate = try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dateObj = parser.parse(today) ?: Date()
            SimpleDateFormat("d MMM EEEE", Locale("tr", "TR")).format(dateObj)
        } catch (_: Exception) {
            today
        }

        return try {
            val db = AppDatabase.getDatabase(context)
            val employees = db.employeeDao().getActiveEmployeesDirect()
            val attendanceMap = db.attendanceDao().getAttendanceForDateDirect(today).associateBy { it.employeeId }

            var present = 0
            var absent = 0
            var late = 0

            employees.forEach { emp ->
                val att = attendanceMap[emp.id]
                when (att?.status) {
                    AttendanceStatus.ABSENT,
                    AttendanceStatus.LEAVE_UNPAID -> absent++
                    AttendanceStatus.LATE,
                    AttendanceStatus.LATE_AND_EARLY -> {
                        present++
                        late++
                    }
                    AttendanceStatus.EARLY_LEAVE -> present++
                    AttendanceStatus.PRESENT -> present++
                    AttendanceStatus.LEAVE_PAID,
                    AttendanceStatus.SICK_REPORT -> Unit
                    null -> Unit
                }
            }

            WidgetAttendanceSnapshot(
                formattedDate = formattedDate,
                presentCount = present,
                absentCount = absent,
                lateCount = late,
                totalCount = employees.size
            )
        } catch (_: Exception) {
            WidgetAttendanceSnapshot(
                formattedDate = formattedDate,
                presentCount = 0,
                absentCount = 0,
                lateCount = 0,
                totalCount = 0
            )
        }
    }
}

@Composable
private fun AttendanceWidgetContent(
    snapshot: WidgetAttendanceSnapshot,
    isWide: Boolean,
    openIntent: Intent
) {
    val bgColor = ColorProvider(Color(0xFF1E297A))
    val accentBg = ColorProvider(Color(0xFF3D4FD6))
    val white = ColorProvider(Color.White)
    val softWhite = ColorProvider(Color(0xFFDDE2FF))
    val mint = ColorProvider(Color(0xFF6FDDB5))
    val coral = ColorProvider(Color(0xFFFFB59F))
    val amber = ColorProvider(Color(0xFFFCD34D))

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .cornerRadius(28.dp)
            .padding(12.dp)
            .clickable(actionStartActivity(openIntent))
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Tekstil Puantaj",
                        style = TextStyle(
                            color = softWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = snapshot.formattedDate,
                        style = TextStyle(
                            color = white,
                            fontSize = if (isWide) 14.sp else 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                if (isWide) {
                    Box(
                        modifier = GlanceModifier
                            .background(accentBg)
                            .cornerRadius(16.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .clickable(actionStartActivity(openIntent))
                    ) {
                        Text(
                            text = "Yoklamayı Aç",
                            style = TextStyle(
                                color = white,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                WidgetStatColumn(
                    value = snapshot.presentCount.toString(),
                    label = "Gelen",
                    valueColor = mint,
                    labelColor = softWhite,
                    modifier = GlanceModifier.defaultWeight()
                )
                WidgetStatColumn(
                    value = snapshot.absentCount.toString(),
                    label = "Gelmeyen",
                    valueColor = coral,
                    labelColor = softWhite,
                    modifier = GlanceModifier.defaultWeight()
                )
                WidgetStatColumn(
                    value = snapshot.lateCount.toString(),
                    label = "Geç",
                    valueColor = amber,
                    labelColor = softWhite,
                    modifier = GlanceModifier.defaultWeight()
                )
            }

            if (!isWide) {
                Spacer(modifier = GlanceModifier.height(6.dp))
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(accentBg)
                        .cornerRadius(14.dp)
                        .padding(vertical = 5.dp)
                        .clickable(actionStartActivity(openIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Yoklamayı Aç",
                        style = TextStyle(
                            color = white,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetStatColumn(
    value: String,
    label: String,
    valueColor: ColorProvider,
    labelColor: ColorProvider,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
    ) {
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Text(
            text = label,
            style = TextStyle(
                color = labelColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}
