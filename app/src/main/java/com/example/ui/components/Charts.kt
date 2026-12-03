package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlanCategory
import com.example.util.CategoryBreakdown
import com.example.util.JalaliCalendar
import com.example.util.MonthlyHeatmapCell
import com.example.util.StackedBarBucket
import com.example.util.YearlyDayCell

@Composable
fun CategoryDonutChart(
    totalMinutes: Int,
    breakdowns: List<CategoryBreakdown>,
    modifier: Modifier = Modifier,
) {
    val academicColor = MaterialTheme.colorScheme.primary
    val workColor = MaterialTheme.colorScheme.tertiary
    val personalColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "donut_anim",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f,
                    )
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )

                    if (totalMinutes > 0) {
                        var startAngle = -90f
                        breakdowns.forEach { item ->
                            if (item.shareFraction > 0f) {
                                val sweep = item.shareFraction * 360f * animatedProgress
                                val color = when (item.category) {
                                    PlanCategory.ACADEMIC -> academicColor
                                    PlanCategory.WORK -> workColor
                                    PlanCategory.PERSONAL -> personalColor
                                }
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = JalaliCalendar.formatShortHoursFa(totalMinutes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "کل زمان",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                breakdowns.forEach { item ->
                    val dotColor = when (item.category) {
                        PlanCategory.ACADEMIC -> academicColor
                        PlanCategory.WORK -> workColor
                        PlanCategory.PERSONAL -> personalColor
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                            Text(
                                text = item.category.titleFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = JalaliCalendar.formatMinutesFa(item.totalMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StackedPeriodBarChart(
    title: String,
    buckets: List<StackedBarBucket>,
    targetPerBucketMinutes: Int = 0,
    scrollable: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(buckets) { mutableIntStateOf(-1) }
    val academicColor = MaterialTheme.colorScheme.primary
    val workColor = MaterialTheme.colorScheme.tertiary
    val personalColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val targetLineColor = MaterialTheme.colorScheme.error.copy(alpha = 0.65f)

    val maxBucketTotal = (buckets.maxOfOrNull { it.totalMinutes } ?: 0)
        .coerceAtLeast(targetPerBucketMinutes)
        .coerceAtLeast(60)

    Card(
        modifier = modifier.fillMaxWidth(),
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (targetPerBucketMinutes > 0) {
                    Text(
                        text = "خط هدف: ${JalaliCalendar.formatMinutesFa(targetPerBucketMinutes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (selectedIndex in buckets.indices) {
                val b = buckets[selectedIndex]
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = b.label.replace("\n", " "),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "مجموع: ${JalaliCalendar.formatMinutesFa(b.totalMinutes)} " +
                                "(تحصیلی ${JalaliCalendar.formatShortHoursFa(b.academicMinutes)} • " +
                                "کاری ${JalaliCalendar.formatShortHoursFa(b.workMinutes)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            val rowModifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                // Target line overlay when non-scrollable
                if (!scrollable && targetPerBucketMinutes > 0) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                    ) {
                        val ratio = (targetPerBucketMinutes.toFloat() / maxBucketTotal.toFloat()).coerceIn(0f, 1f)
                        val y = size.height * (1f - ratio)
                        drawLine(
                            color = targetLineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                        )
                    }
                }

                Row(
                    modifier = rowModifier,
                    horizontalArrangement = if (scrollable) Arrangement.spacedBy(10.dp) else Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    buckets.forEachIndexed { idx, bucket ->
                        val isSelected = idx == selectedIndex
                        Column(
                            modifier = Modifier
                                .then(if (scrollable) Modifier.width(44.dp) else Modifier.weight(1f))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedIndex = if (isSelected) -1 else idx }
                                .padding(horizontal = 2.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (bucket.totalMinutes > 0) JalaliCalendar.formatShortHoursFa(bucket.totalMinutes) else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Canvas(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(136.dp),
                            ) {
                                // Track
                                drawRoundRect(
                                    color = gridColor.copy(alpha = 0.35f),
                                    topLeft = Offset.Zero,
                                    size = size,
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                )
                                var currentBottom = size.height
                                val segments = listOf(
                                    bucket.academicMinutes to academicColor,
                                    bucket.workMinutes to workColor,
                                    bucket.personalMinutes to personalColor,
                                )
                                segments.forEach { (mins, color) ->
                                    if (mins > 0) {
                                        val segH = (mins.toFloat() / maxBucketTotal.toFloat()) * size.height
                                        val top = (currentBottom - segH).coerceAtLeast(0f)
                                        drawRoundRect(
                                            color = if (isSelected) color else color.copy(alpha = 0.9f),
                                            topLeft = Offset(0f, top),
                                            size = Size(size.width, currentBottom - top),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                        )
                                        currentBottom = top
                                    }
                                }
                            }
                            Text(
                                text = bucket.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(label = "تحصیلی", color = academicColor)
                Spacer(modifier = Modifier.width(14.dp))
                LegendDot(label = "کاری", color = workColor)
                Spacer(modifier = Modifier.width(14.dp))
                LegendDot(label = "توسعه فردی", color = personalColor)
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun MonthlyJalaliHeatmapGrid(
    cells: List<MonthlyHeatmapCell>,
    todayEpochDay: Long,
    modifier: Modifier = Modifier,
) {
    if (cells.isEmpty()) return
    var selectedCell by remember(cells) { mutableStateOf<MonthlyHeatmapCell?>(null) }
    val firstDayOfWeek = cells.first().dayOfWeek // 0=Sat .. 6=Fri
    val totalSlots = firstDayOfWeek + cells.size
    val rows = (totalSlots + 6) / 7

    val baseColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نقشه حرارتی تقویم ماهانه",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "برای جزئیات هر روز لمس کنید",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Weekday header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                JalaliCalendar.SHORT_WEEKDAY_NAMES.forEach { name ->
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Calendar cells
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (c in 0 until 7) {
                        val slot = r * 7 + c
                        val cellIndex = slot - firstDayOfWeek
                        if (cellIndex in cells.indices) {
                            val cell = cells[cellIndex]
                            val isToday = cell.epochDay == todayEpochDay
                            val isSelected = selectedCell?.epochDay == cell.epochDay
                            val cellBg = when (cell.intensityLevel) {
                                0 -> emptyColor
                                1 -> baseColor.copy(alpha = 0.22f)
                                2 -> baseColor.copy(alpha = 0.45f)
                                3 -> baseColor.copy(alpha = 0.72f)
                                else -> baseColor
                            }
                            val textColor = if (cell.intensityLevel >= 3) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellBg)
                                    .then(
                                        when {
                                            isSelected -> Modifier.border(
                                                2.dp,
                                                MaterialTheme.colorScheme.secondary,
                                                RoundedCornerShape(8.dp),
                                            )
                                            isToday -> Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(8.dp),
                                            )
                                            else -> Modifier
                                        }
                                    )
                                    .clickable { selectedCell = cell },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = JalaliCalendar.toPersianDigits(cell.dayOfMonth),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = textColor,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            selectedCell?.let { cell ->
                val pd = JalaliCalendar.fromEpochDay(cell.epochDay)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = pd.formatFull(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = if (cell.totalMinutes > 0) {
                                "مجموع فعالیت: ${JalaliCalendar.formatMinutesFa(cell.totalMinutes)} " +
                                    "(تحصیلی ${JalaliCalendar.formatMinutesFa(cell.academicMinutes)} • " +
                                    "کاری ${JalaliCalendar.formatMinutesFa(cell.workMinutes)})"
                            } else {
                                "در این روز فعالیتی ثبت نشده است."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun YearlyContributionHeatmap(
    dayCells: List<YearlyDayCell>,
    startDayOfWeek: Int,
    modifier: Modifier = Modifier,
) {
    if (dayCells.isEmpty()) return
    var selectedCell by remember(dayCells) { mutableStateOf<YearlyDayCell?>(null) }

    val baseColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val totalSlots = startDayOfWeek + dayCells.size
    val columns = (totalSlots + 6) / 7

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نقشه استمرار ۵۲ هفته سال",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("کم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(0, 1, 2, 3, 4).forEach { lvl ->
                        val c = when (lvl) {
                            0 -> emptyColor
                            1 -> baseColor.copy(alpha = 0.25f)
                            2 -> baseColor.copy(alpha = 0.48f)
                            3 -> baseColor.copy(alpha = 0.72f)
                            else -> baseColor
                        }
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(c),
                        )
                    }
                    Text("زیاد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                for (col in 0 until columns) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (row in 0 until 7) {
                            val slot = col * 7 + row
                            val idx = slot - startDayOfWeek
                            if (idx in dayCells.indices) {
                                val cell = dayCells[idx]
                                val cellColor = when (cell.intensityLevel) {
                                    0 -> emptyColor
                                    1 -> baseColor.copy(alpha = 0.25f)
                                    2 -> baseColor.copy(alpha = 0.48f)
                                    3 -> baseColor.copy(alpha = 0.72f)
                                    else -> baseColor
                                }
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(cellColor)
                                        .then(
                                            if (selectedCell?.epochDay == cell.epochDay) {
                                                Modifier.border(
                                                    1.5.dp,
                                                    MaterialTheme.colorScheme.secondary,
                                                    RoundedCornerShape(3.dp),
                                                )
                                            } else Modifier
                                        )
                                        .clickable { selectedCell = cell },
                                )
                            } else {
                                Spacer(modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            selectedCell?.let { cell ->
                val pd = JalaliCalendar.fromEpochDay(cell.epochDay)
                Text(
                    text = "${pd.formatFull()} — ${JalaliCalendar.formatMinutesFa(cell.totalMinutes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
