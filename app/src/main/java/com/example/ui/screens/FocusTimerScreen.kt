package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlanCategory
import com.example.data.local.TimerMode
import com.example.ui.MainUiState
import com.example.ui.components.TimeStepperBox
import com.example.ui.components.accentColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.JalaliCalendar

@Composable
fun FocusTimerScreen(
    uiState: MainUiState,
    onStartTimer: (planId: Long?, title: String, category: PlanCategory, mode: TimerMode, targetMinutes: Int) -> Unit,
    onPauseResume: () -> Unit,
    onFinishAndSave: (focusScore: Int, notes: String) -> Unit,
    onDiscardTimer: () -> Unit,
    onLogCalculatedRange: (
        planId: Long?,
        title: String,
        category: PlanCategory,
        epochDay: Long,
        startMinuteOfDay: Int,
        durationMinutes: Int,
        focusScore: Int,
        notes: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = uiState.activeTimer
    var selectedMode by remember { mutableStateOf(TimerMode.STOPWATCH) }
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }
    var customTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(PlanCategory.ACADEMIC) }
    var pomodoroTargetMinutes by remember { mutableIntStateOf(25) }

    var showFinishDialog by remember { mutableStateOf(false) }

    // Time-range calculator state
    var calcStartHour by remember { mutableIntStateOf(8) }
    var calcStartMinute by remember { mutableIntStateOf(30) }
    var calcEndHour by remember { mutableIntStateOf(10) }
    var calcEndMinute by remember { mutableIntStateOf(15) }
    var calcTitle by remember { mutableStateOf("") }
    var calcCategory by remember { mutableStateOf(PlanCategory.ACADEMIC) }
    var calcPlanId by remember { mutableStateOf<Long?>(null) }

    val startTotalMin = calcStartHour * 60 + calcStartMinute
    val endTotalMin = calcEndHour * 60 + calcEndMinute
    val isEqualRange = endTotalMin == startTotalMin
    val crossesMidnight = endTotalMin < startTotalMin
    val calculatedMinutes = when {
        endTotalMin > startTotalMin -> endTotalMin - startTotalMin
        endTotalMin < startTotalMin -> (24 * 60 - startTotalMin) + endTotalMin
        else -> 0
    }.coerceIn(0, 1440)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("timer_lazy_column"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "زمان‌سنج هوشمند و محاسبه‌گر فعالیت",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "زمان واقعی مطالعه و کار را رصد کنید یا بازه ساعتی را محاسبه و ثبت نمایید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live Timer Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (active.isActive) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = active.category.accentColor().copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = "${active.category.titleFa} • ${active.mode.titleFa}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = active.category.accentColor(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                            Text(
                                text = active.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        // Dial Circle
                        val ringColor = if (active.isActive) {
                            active.category.accentColor()
                        } else {
                            selectedCategory.accentColor()
                        }
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        val sweepProgress = if (active.isActive) {
                            if (active.mode == TimerMode.POMODORO && active.targetDurationSeconds > 0L) {
                                (uiState.timerDisplaySeconds.toFloat() / active.targetDurationSeconds.toFloat()).coerceIn(0f, 1f)
                            } else {
                                ((uiState.timerDisplaySeconds % 3600L).toFloat() / 3600f).coerceIn(0.03f, 1f)
                            }
                        } else {
                            if (selectedMode == TimerMode.POMODORO) 1f else 0f
                        }

                        Box(
                            modifier = Modifier.size(176.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 13.dp.toPx()
                                val d = size.minDimension - stroke
                                val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = tl,
                                    size = Size(d, d),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                                if (sweepProgress > 0f) {
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * sweepProgress,
                                        useCenter = false,
                                        topLeft = tl,
                                        size = Size(d, d),
                                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val clockSeconds = if (active.isActive) {
                                    uiState.timerDisplaySeconds
                                } else if (selectedMode == TimerMode.POMODORO) {
                                    pomodoroTargetMinutes * 60L
                                } else {
                                    0L
                                }
                                Text(
                                    text = JalaliCalendar.formatPrecisionClock(clockSeconds),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = when {
                                        !active.isActive -> "آماده شروع • دقت ثانیه‌شمار"
                                        active.mode == TimerMode.POMODORO && uiState.timerDisplaySeconds == 0L -> "زمان هدف به پایان رسید! آماده ثبت"
                                        active.isRunning -> "در حال ثبت زمان دقیق"
                                        else -> "متوقف‌شده"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active.isActive && active.mode == TimerMode.POMODORO && uiState.timerDisplaySeconds == 0L) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }

                        if (!active.isActive) {
                            Button(
                                onClick = {
                                    onStartTimer(
                                        selectedPlanId,
                                        customTitle,
                                        selectedCategory,
                                        selectedMode,
                                        pomodoroTargetMinutes,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("start_live_timer_button"),
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("شروع زمان‌سنجی", style = MaterialTheme.typography.titleSmall)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TimerMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = selectedMode == mode,
                                        onClick = { selectedMode = mode },
                                        label = { Text(mode.titleFa) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            if (uiState.plans.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "انتخاب برنامه برای زمان‌سنجی",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        FilterChip(
                                            selected = selectedPlanId == null,
                                            onClick = { selectedPlanId = null },
                                            label = { Text("فعالیت آزاد") },
                                        )
                                        uiState.plans.forEach { plan ->
                                            FilterChip(
                                                selected = selectedPlanId == plan.id,
                                                onClick = {
                                                    selectedPlanId = plan.id
                                                    customTitle = plan.title
                                                    selectedCategory = plan.categoryEnum
                                                    pomodoroTargetMinutes = plan.preferredDurationMinutes
                                                },
                                                label = { Text(plan.title, maxLines = 1) },
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("عنوان فعالیت") },
                                placeholder = { Text("مثلاً: مطالعه فیزیک یا کدنویسی پروژه") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("timer_title_input"),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PlanCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            if (selectedMode == TimerMode.POMODORO) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(25, 45, 60, 90, 120).forEach { mins ->
                                        FilterChip(
                                            selected = pomodoroTargetMinutes == mins,
                                            onClick = { pomodoroTargetMinutes = mins },
                                            label = { Text(JalaliCalendar.formatMinutesFa(mins)) },
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onDiscardTimer,
                                    modifier = Modifier.weight(0.8f),
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("لغو")
                                }
                                Button(
                                    onClick = onPauseResume,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pause_resume_timer_button"),
                                ) {
                                    Icon(
                                        imageVector = if (active.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (active.isRunning) "مکث" else "ادامه")
                                }
                                Button(
                                    onClick = { showFinishDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("finish_timer_button"),
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ثبت")
                                }
                            }
                        }
                    }
                }
            }

            // Dedicated Time Range Calculator Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column {
                                Text(
                                    text = "محاسبه‌گر سریع بازه زمانی فعالیت",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "ساعت شروع و پایان را وارد کنید تا مدت دقیق محاسبه و در آمار ثبت شود",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (uiState.plans.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FilterChip(
                                    selected = calcPlanId == null,
                                    onClick = { calcPlanId = null },
                                    label = { Text("فعالیت آزاد") },
                                )
                                uiState.plans.forEach { plan ->
                                    FilterChip(
                                        selected = calcPlanId == plan.id,
                                        onClick = {
                                            calcPlanId = plan.id
                                            calcTitle = plan.title
                                            calcCategory = plan.categoryEnum
                                        },
                                        label = { Text(plan.title, maxLines = 1) },
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = calcTitle,
                            onValueChange = { calcTitle = it },
                            label = { Text("نام فعالیت انجام‌شده") },
                            placeholder = { Text("مثلاً: طراحی ارائه یا تمرین زبان") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PlanCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = calcCategory == cat,
                                    onClick = { calcCategory = cat },
                                    label = { Text(cat.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Text("از ساعت:", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TimeStepperBox(
                                label = "ساعت",
                                value = calcStartHour,
                                onDecrease = { calcStartHour = (calcStartHour + 23) % 24 },
                                onIncrease = { calcStartHour = (calcStartHour + 1) % 24 },
                                modifier = Modifier.weight(1f),
                            )
                            TimeStepperBox(
                                label = "دقیقه",
                                value = calcStartMinute,
                                onDecrease = { calcStartMinute = (calcStartMinute + 55) % 60 },
                                onIncrease = { calcStartMinute = (calcStartMinute + 5) % 60 },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Text("تا ساعت:", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TimeStepperBox(
                                label = "ساعت",
                                value = calcEndHour,
                                onDecrease = { calcEndHour = (calcEndHour + 23) % 24 },
                                onIncrease = { calcEndHour = (calcEndHour + 1) % 24 },
                                modifier = Modifier.weight(1f),
                            )
                            TimeStepperBox(
                                label = "دقیقه",
                                value = calcEndMinute,
                                onDecrease = { calcEndMinute = (calcEndMinute + 55) % 60 },
                                onIncrease = { calcEndMinute = (calcEndMinute + 5) % 60 },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isEqualRange) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "مدت زمان محاسبه‌شده:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isEqualRange) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                    )
                                    Text(
                                        text = buildString {
                                            append("${JalaliCalendar.formatTimeOfDay(startTotalMin)} تا ${JalaliCalendar.formatTimeOfDay(endTotalMin)}")
                                            if (crossesMidnight) append(" (عبور از نیمه‌شب)")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isEqualRange) {
                                            MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        },
                                    )
                                }
                                Text(
                                    text = if (isEqualRange) "نامعتبر" else JalaliCalendar.formatMinutesFa(calculatedMinutes),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEqualRange) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onLogCalculatedRange(
                                    calcPlanId,
                                    calcTitle.ifBlank { calcCategory.titleFa },
                                    calcCategory,
                                    uiState.todayEpochDay,
                                    startTotalMin,
                                    calculatedMinutes,
                                    4,
                                    "",
                                )
                                calcTitle = ""
                            },
                            enabled = calculatedMinutes > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_calculated_range_button"),
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت در گزارش امروز")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showFinishDialog) {
        var focusScore by remember { mutableIntStateOf(4) }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("ذخیره جلسه فعالیت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "مدت ثبت‌شده: ${JalaliCalendar.formatDurationFa(active.currentElapsedSeconds())}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("میزان تمرکز شما در این جلسه:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        (1..5).forEach { score ->
                            IconButton(onClick = { focusScore = score }) {
                                Icon(
                                    imageVector = if (score <= focusScore) Icons.Rounded.Star else Icons.Outlined.Star,
                                    contentDescription = "امتیاز $score",
                                    tint = if (score <= focusScore) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("یادداشت پیشرفت (اختیاری)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishAndSave(focusScore, notes)
                    },
                ) {
                    Text("ثبت نهایی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("ادامه تایمر") }
            },
        )
    }
}
