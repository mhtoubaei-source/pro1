package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StudyPlanEntity
import com.example.ui.theme.AmberContainerLight
import com.example.ui.theme.AmberDarkContainer
import com.example.ui.theme.CoralContainerLight
import com.example.ui.theme.CrimsonCoral
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainerLight
import com.example.ui.theme.OnAmberContainerLight
import com.example.ui.theme.OnCoralContainerLight
import com.example.ui.theme.OnEmeraldContainerLight
import com.example.ui.theme.PlanPalette
import com.example.util.JalaliCalendar
import com.example.util.PeriodAnalytics
import com.example.util.PlanProgressSummary
import com.example.util.VarianceStatus
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun VarianceStatus.badgeColors(): Pair<Color, Color> {
    val dark = isSystemInDarkTheme()
    return when (this) {
        VarianceStatus.COMPLETED, VarianceStatus.AHEAD -> {
            if (dark) Color(0xFF14532D) to Color(0xFF86EFAC)
            else EmeraldContainerLight to OnEmeraldContainerLight
        }
        VarianceStatus.ON_TRACK -> {
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        }
        VarianceStatus.SLIGHT_DELAY -> {
            if (dark) AmberDarkContainer to Color(0xFFFDE68A)
            else AmberContainerLight to OnAmberContainerLight
        }
        VarianceStatus.CRITICAL_GAP -> {
            if (dark) Color(0xFF7F1D1D) to Color(0xFFFECACA)
            else CoralContainerLight to OnCoralContainerLight
        }
    }
}

@Composable
fun VarianceStatusBadge(
    status: VarianceStatus,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = status.badgeColors()
    val icon = when (status) {
        VarianceStatus.COMPLETED -> Icons.Outlined.CheckCircle
        VarianceStatus.AHEAD, VarianceStatus.ON_TRACK -> Icons.Outlined.TrendingUp
        VarianceStatus.SLIGHT_DELAY -> Icons.Outlined.WarningAmber
        VarianceStatus.CRITICAL_GAP -> Icons.Outlined.TrendingDown
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = status.titleFa,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GoalVarianceOverviewCard(
    analytics: PeriodAnalytics,
    modifier: Modifier = Modifier,
) {
    val paceColor = when (analytics.overallVarianceStatus) {
        VarianceStatus.COMPLETED, VarianceStatus.AHEAD -> EmeraldAccent
        VarianceStatus.ON_TRACK -> MaterialTheme.colorScheme.primary
        VarianceStatus.SLIGHT_DELAY -> MaterialTheme.colorScheme.secondary
        VarianceStatus.CRITICAL_GAP -> CrimsonCoral
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("goal_variance_overview_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "پایش اختلاف اهداف (${analytics.period.titleFa})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "مقایسه هدف پیش‌بینی‌شده تا امروز با عملکرد واقعی ثبت‌شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                VarianceStatusBadge(status = analytics.overallVarianceStatus)
            }

            // 3-Column Comparison Metrics (Planned to date | Actual | Pace Variance)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VarianceStatBox(
                    label = "انتظار تا امروز",
                    value = JalaliCalendar.formatMinutesFa(analytics.expectedMinutesToDate),
                    subLabel = "از ${JalaliCalendar.formatMinutesFa(analytics.targetMinutes)}",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                VarianceStatBox(
                    label = "عملکرد واقعی",
                    value = JalaliCalendar.formatMinutesFa(analytics.totalMinutes),
                    subLabel = "${JalaliCalendar.toPersianDigits((analytics.completionFraction * 100f).roundToInt())}٪ از کل هدف",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                VarianceStatBox(
                    label = "اختلاف تا امروز",
                    value = JalaliCalendar.formatSignedMinutesFa(analytics.paceVarianceMinutes),
                    subLabel = if (analytics.expectedMinutesToDate > 0) {
                        val sign = if (analytics.paceVariancePercent > 0) "+" else ""
                        "$sign${JalaliCalendar.toPersianDigits(analytics.paceVariancePercent)}٪ انحراف"
                    } else "بدون انتظار",
                    valueColor = paceColor,
                    modifier = Modifier.weight(1f),
                )
            }

            // Dual Progress Bar with Expected Pace Marker
            val expectedFraction = if (analytics.targetMinutes > 0) {
                (analytics.expectedMinutesToDate.toFloat() / analytics.targetMinutes.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val actualFraction = analytics.completionFraction.coerceIn(0f, 1f)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val markerColor = MaterialTheme.colorScheme.onSurface
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val barH = 10.dp.toPx()
                        val topY = (size.height - barH) / 2f
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(0f, topY),
                            size = Size(size.width, barH),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        )
                        if (actualFraction > 0f) {
                            drawRoundRect(
                                color = paceColor,
                                topLeft = Offset(0f, topY),
                                size = Size(size.width * actualFraction, barH),
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                            )
                        }
                        if (expectedFraction > 0f) {
                            val markerX = (size.width * expectedFraction).coerceIn(2.dp.toPx(), size.width - 2.dp.toPx())
                            drawLine(
                                color = markerColor,
                                start = Offset(markerX, 0f),
                                end = Offset(markerX, size.height),
                                strokeWidth = 2.5.dp.toPx(),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "خط عمودی: حد انتظار تا روز ${JalaliCalendar.toPersianDigits(analytics.elapsedDaysInRange)} از ${JalaliCalendar.toPersianDigits(analytics.daysCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (analytics.requiredDailyCatchUpMinutes > 0 && analytics.offset >= 0) {
                        Text(
                            text = "نیاز روزانه تا پایان بازه: ${JalaliCalendar.formatMinutesFa(analytics.requiredDailyCatchUpMinutes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = paceColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VarianceStatBox(
    label: String,
    value: String,
    subLabel: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GoalVarianceComparisonChart(
    planSummaries: List<PlanProgressSummary>,
    modifier: Modifier = Modifier,
) {
    if (planSummaries.isEmpty()) return

    val maxAbsVariance = planSummaries.maxOfOrNull { abs(it.paceVarianceMinutes) }?.coerceAtLeast(30) ?: 60
    val centerLineColor = MaterialTheme.colorScheme.outline
    val trackBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val positiveColor = EmeraldAccent
    val warningColor = MaterialTheme.colorScheme.secondary
    val dangerColor = CrimsonCoral

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نمودار انحراف و اختلاف اهداف",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "مثبت = جلوتر • منفی = عقب‌تر",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            planSummaries.forEach { summary ->
                val barColor = when (summary.varianceStatus) {
                    VarianceStatus.COMPLETED, VarianceStatus.AHEAD -> positiveColor
                    VarianceStatus.ON_TRACK -> MaterialTheme.colorScheme.primary
                    VarianceStatus.SLIGHT_DELAY -> warningColor
                    VarianceStatus.CRITICAL_GAP -> dangerColor
                }
                val ratio = (abs(summary.paceVarianceMinutes).toFloat() / maxAbsVariance.toFloat()).coerceIn(0.04f, 1f)
                val isPositive = summary.paceVarianceMinutes >= 0

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = summary.plan.title,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = JalaliCalendar.formatSignedMinutesFa(summary.paceVarianceMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor,
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                    ) {
                        val midX = size.width / 2f
                        drawRoundRect(
                            color = trackBg,
                            topLeft = Offset(0f, 1.dp.toPx()),
                            size = Size(size.width, size.height - 2.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        if (summary.paceVarianceMinutes != 0) {
                            val barW = (midX * ratio).coerceAtLeast(4.dp.toPx())
                            val left = if (isPositive) midX else (midX - barW)
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(left, 1.dp.toPx()),
                                size = Size(barW, size.height - 2.dp.toPx()),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            )
                        }
                        drawLine(
                            color = centerLineColor,
                            start = Offset(midX, 0f),
                            end = Offset(midX, size.height),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoalVariancePlanRowCard(
    summary: PlanProgressSummary,
    onStartTimerForPlan: (StudyPlanEntity) -> Unit,
    onLogTimeForPlan: (StudyPlanEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = PlanPalette[summary.plan.colorIndex.coerceIn(0, PlanPalette.lastIndex)]
    val pct = (summary.completionFraction * 100f).roundToInt()
    val varianceColor = when (summary.varianceStatus) {
        VarianceStatus.COMPLETED, VarianceStatus.AHEAD -> EmeraldAccent
        VarianceStatus.ON_TRACK -> MaterialTheme.colorScheme.primary
        VarianceStatus.SLIGHT_DELAY -> MaterialTheme.colorScheme.secondary
        VarianceStatus.CRITICAL_GAP -> CrimsonCoral
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    Box(
                        modifier = Modifier
                            .size(4.dp, 28.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.plan.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${summary.plan.categoryEnum.titleFa} • هدف ${summary.plan.periodTypeEnum.titleFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                VarianceStatusBadge(status = summary.varianceStatus)
            }

            // Comparison Row: Expected | Actual | Pace Variance | Total Goal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("هدف تا الان", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = JalaliCalendar.formatMinutesFa(summary.expectedMinutesToDate),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("عملکرد واقعی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = JalaliCalendar.formatMinutesFa(summary.loggedMinutesInPeriod),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("اختلاف روند", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = JalaliCalendar.formatSignedMinutesFa(summary.paceVarianceMinutes),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = varianceColor,
                    )
                }
            }

            // Progress Bar with Expected Pace Marker
            val expectedFraction = if (summary.targetMinutesInPeriod > 0) {
                (summary.expectedMinutesToDate.toFloat() / summary.targetMinutesInPeriod.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val actualFraction = summary.completionFraction.coerceIn(0f, 1f)
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val markerColor = MaterialTheme.colorScheme.onSurface

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
            ) {
                val barH = 8.dp.toPx()
                val topY = (size.height - barH) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, barH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
                if (actualFraction > 0f) {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(0f, topY),
                        size = Size(size.width * actualFraction, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
                if (expectedFraction > 0f) {
                    val markerX = (size.width * expectedFraction).coerceIn(2.dp.toPx(), size.width - 2.dp.toPx())
                    drawLine(
                        color = markerColor,
                        start = Offset(markerX, 0f),
                        end = Offset(markerX, size.height),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildString {
                        append("${JalaliCalendar.toPersianDigits(pct)}٪ از ${JalaliCalendar.formatMinutesFa(summary.targetMinutesInPeriod)}")
                        if (summary.requiredDailyCatchUpMinutes > 0) {
                            append(" • جبران: روزی ${JalaliCalendar.formatMinutesFa(summary.requiredDailyCatchUpMinutes)}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onLogTimeForPlan(summary.plan) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ثبت", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { onStartTimerForPlan(summary.plan) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("شروع", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
