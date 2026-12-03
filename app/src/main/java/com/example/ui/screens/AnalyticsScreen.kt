package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthlyJalaliHeatmapGrid
import com.example.ui.components.SectionHeader
import com.example.ui.components.StackedPeriodBarChart
import com.example.ui.components.YearlyContributionHeatmap
import com.example.ui.theme.PlanPalette
import com.example.util.AnalyticsPeriod
import com.example.util.JalaliCalendar
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    uiState: MainUiState,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    onShiftOffset: (Int) -> Unit,
    onResetOffset: () -> Unit,
    onOpenLogTime: () -> Unit,
    onDeleteLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val analytics = uiState.selectedAnalytics

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "پایش و نقشه‌های دقیق پیشرفت",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "تحلیل عملکرد روزانه، هفتگی، ماهانه و سالانه با محاسبه خودکار زمان و روندها",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Period Selector (Daily | Weekly | Monthly | Yearly)
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analytics_period_selector"),
                ) {
                    AnalyticsPeriod.entries.forEachIndexed { index, period ->
                        SegmentedButton(
                            selected = uiState.selectedPeriod == period,
                            onClick = { onSelectPeriod(period) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = AnalyticsPeriod.entries.size,
                            ),
                            label = {
                                Text(
                                    text = period.titleFa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier.testTag("period_tab_${period.name.lowercase()}"),
                        )
                    }
                }
            }

            if (analytics != null) {
                // Period Navigator Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(
                                onClick = { onShiftOffset(-1) },
                                modifier = Modifier.testTag("period_prev_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_previous_period),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = analytics.periodLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = analytics.periodSubLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (analytics.offset != 0) {
                                    TextButton(onClick = onResetOffset) {
                                        Text("بازگشت به بازه فعلی", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onShiftOffset(1) },
                                modifier = Modifier.testTag("period_next_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.cd_next_period),
                                )
                            }
                        }
                    }
                }

                // KPI Summary Grid (2x2)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricTile(
                                title = "کل زمان فعالیت",
                                value = JalaliCalendar.formatMinutesFa(analytics.totalMinutes),
                                subtitle = analytics.deltaPercent?.let { delta ->
                                    if (delta >= 0) "+${JalaliCalendar.toPersianDigits(delta)}٪ نسبت به بازه قبل"
                                    else "${JalaliCalendar.toPersianDigits(abs(delta))}٪ کمتر از بازه قبل"
                                } ?: "${JalaliCalendar.toPersianDigits(analytics.sessionCount)} جلسه ثبت‌شده",
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                title = "نرخ تحقق برنامه",
                                value = "${JalaliCalendar.toPersianDigits((analytics.completionFraction * 100f).roundToInt())}٪",
                                subtitle = if (analytics.varianceMinutes >= 0) {
                                    "+${JalaliCalendar.formatMinutesFa(analytics.varianceMinutes)} مازاد بر هدف"
                                } else {
                                    "${JalaliCalendar.formatMinutesFa(abs(analytics.varianceMinutes))} مانده تا هدف"
                                },
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricTile(
                                title = "میانگین روزانه",
                                value = JalaliCalendar.formatMinutesFa(analytics.avgDailyMinutes),
                                subtitle = "${JalaliCalendar.toPersianDigits(analytics.activeDaysCount)} روز فعال • میانگین هر جلسه ${JalaliCalendar.formatMinutesFa(analytics.avgSessionMinutes)}",
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                title = "استمرار و تمرکز",
                                value = "${JalaliCalendar.toPersianDigits(analytics.currentStreakDays)} روز پیاپی",
                                subtitle = "رکورد: ${JalaliCalendar.toPersianDigits(analytics.longestStreakDays)} روز • تمرکز ${
                                    if (analytics.avgFocusScore > 0f) {
                                        JalaliCalendar.toPersianDigits(String.format(java.util.Locale.US, "%.1f", analytics.avgFocusScore))
                                    } else "—"
                                } از ۵",
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Donut Breakdown
                item {
                    CategoryDonutChart(
                        totalMinutes = analytics.totalMinutes,
                        breakdowns = analytics.categoryBreakdowns,
                    )
                }

                // Period-Specific Progress Maps & Charts
                when (analytics.period) {
                    AnalyticsPeriod.DAILY -> {
                        item {
                            StackedPeriodBarChart(
                                title = "توزیع زمانی ساعات شبانه‌روز",
                                buckets = analytics.dailyTimeOfDayBuckets,
                                targetPerBucketMinutes = 0,
                                scrollable = false,
                            )
                        }
                    }

                    AnalyticsPeriod.WEEKLY -> {
                        item {
                            StackedPeriodBarChart(
                                title = "نقشه پیشرفت هفتگی (شنبه تا جمعه)",
                                buckets = analytics.weeklyDayBuckets,
                                targetPerBucketMinutes = analytics.targetMinutes / 7,
                                scrollable = false,
                            )
                        }
                    }

                    AnalyticsPeriod.MONTHLY -> {
                        item {
                            MonthlyJalaliHeatmapGrid(
                                cells = analytics.monthlyHeatmapCells,
                                todayEpochDay = uiState.todayEpochDay,
                            )
                        }
                        item {
                            StackedPeriodBarChart(
                                title = "روند هفته‌های ماه",
                                buckets = analytics.monthlyWeeklyBuckets,
                                targetPerBucketMinutes = analytics.targetMinutes / analytics.monthlyWeeklyBuckets.size.coerceAtLeast(1),
                                scrollable = false,
                            )
                        }
                    }

                    AnalyticsPeriod.YEARLY -> {
                        item {
                            YearlyContributionHeatmap(
                                dayCells = analytics.yearlyDayCells,
                                startDayOfWeek = analytics.yearlyStartDayOfWeek,
                            )
                        }
                        item {
                            StackedPeriodBarChart(
                                title = "نقشه پیشرفت ۱۲ ماه سال (فروردین تا اسفند)",
                                buckets = analytics.yearlyMonthBuckets,
                                targetPerBucketMinutes = analytics.targetMinutes / 12,
                                scrollable = true,
                            )
                        }
                    }
                }

                // Per-Plan Progress Map for Selected Period
                if (analytics.planProgressList.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "کارنامه برنامه‌ها در این بازه",
                            subtitle = "مقایسه زمان انجام‌شده با هدف محاسبه‌شده برای هر برنامه",
                        )
                    }
                    items(analytics.planProgressList, key = { "prog_${it.plan.id}" }) { item ->
                        val accent = PlanPalette[item.plan.colorIndex.coerceIn(0, PlanPalette.lastIndex)]
                        val pct = (item.completionFraction * 100f).roundToInt()
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = item.plan.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        CategoryBadge(category = item.plan.categoryEnum)
                                    }
                                    Text(
                                        text = "${JalaliCalendar.toPersianDigits(pct)}٪",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { item.completionFraction.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "انجام‌شده: ${JalaliCalendar.formatMinutesFa(item.loggedMinutesInPeriod)} از ${JalaliCalendar.formatMinutesFa(item.targetMinutesInPeriod)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${JalaliCalendar.toPersianDigits(item.sessionCount)} جلسه",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Period Activity History
                item {
                    SectionHeader(
                        title = "ریز فعالیت‌های این بازه",
                        subtitle = "${JalaliCalendar.toPersianDigits(analytics.periodLogs.size)} فعالیت ثبت‌شده",
                        actionText = "+ ثبت زمان",
                        onActionClick = onOpenLogTime,
                    )
                }

                if (analytics.periodLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Assessment,
                            title = "در این بازه زمانی فعالیتی ثبت نشده",
                            description = "برای مشاهده نقشه‌های حرارتی و نمودارهای دقیق پیشرفت، اولین جلسه مطالعه یا کار خود را ثبت کنید.",
                            actionLabel = "ثبت زمان فعالیت",
                            onActionClick = onOpenLogTime,
                        )
                    }
                } else {
                    items(analytics.periodLogs, key = { "alog_${it.id}" }) { log ->
                        ActivityLogRow(
                            log = log,
                            onDelete = { onDeleteLog(log.id) },
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accentColor),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
