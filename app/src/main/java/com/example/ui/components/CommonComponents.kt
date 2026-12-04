package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlanCategory
import com.example.data.local.PlanPeriodType
import com.example.data.local.PlanPriority
import com.example.data.local.StudyPlanEntity
import com.example.ui.theme.PlanPalette
import com.example.util.JalaliCalendar
import kotlin.math.roundToInt

@Composable
fun PlanCategory.accentColor(): Color = when (this) {
    PlanCategory.ACADEMIC -> MaterialTheme.colorScheme.primary
    PlanCategory.WORK -> MaterialTheme.colorScheme.tertiary
    PlanCategory.PERSONAL -> MaterialTheme.colorScheme.secondary
}

@Composable
fun PlanCategory.containerColor(): Color = when (this) {
    PlanCategory.ACADEMIC -> MaterialTheme.colorScheme.primaryContainer
    PlanCategory.WORK -> MaterialTheme.colorScheme.tertiaryContainer
    PlanCategory.PERSONAL -> MaterialTheme.colorScheme.secondaryContainer
}

fun PlanCategory.icon(): ImageVector = when (this) {
    PlanCategory.ACADEMIC -> Icons.Outlined.School
    PlanCategory.WORK -> Icons.Outlined.WorkOutline
    PlanCategory.PERSONAL -> Icons.Outlined.AutoStories
}

@Composable
fun CategoryBadge(
    category: PlanCategory,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = category.containerColor(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = category.accentColor(),
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = category.titleFa,
                style = MaterialTheme.typography.labelSmall,
                color = category.accentColor(),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun PriorityBadge(
    priority: PlanPriority,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (priority) {
        PlanPriority.HIGH -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        PlanPriority.MEDIUM -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.secondary
        PlanPriority.LOW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Text(
            text = priority.titleFa,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    actionTestTag: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (actionText != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier,
            ) {
                Text(text = actionText)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    actionTestTag: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = actionLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditPlanDialog(
    initialPlan: StudyPlanEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        existingId: Long?,
        title: String,
        subject: String,
        category: PlanCategory,
        periodType: PlanPeriodType,
        targetMinutes: Int,
        priority: PlanPriority,
        scheduledDays: Set<Int>,
        preferredDurationMinutes: Int,
        notes: String,
        colorIndex: Int,
    ) -> Unit,
) {
    var title by remember { mutableStateOf(initialPlan?.title ?: "") }
    var subject by remember { mutableStateOf(initialPlan?.subject ?: "") }
    var category by remember { mutableStateOf(initialPlan?.categoryEnum ?: PlanCategory.ACADEMIC) }
    var periodType by remember { mutableStateOf(initialPlan?.periodTypeEnum ?: PlanPeriodType.DAILY) }
    var targetMinutes by remember { mutableIntStateOf(initialPlan?.targetMinutes ?: 120) }
    var priority by remember { mutableStateOf(initialPlan?.priorityEnum ?: PlanPriority.MEDIUM) }
    var scheduledDays by remember {
        mutableStateOf(initialPlan?.scheduledDays ?: setOf(0, 1, 2, 3, 4))
    }
    var preferredBlockMinutes by remember { mutableIntStateOf(initialPlan?.preferredDurationMinutes ?: 60) }
    var notes by remember { mutableStateOf(initialPlan?.notes ?: "") }
    var colorIndex by remember { mutableIntStateOf(initialPlan?.colorIndex ?: 0) }

    val sliderMax = when (periodType) {
        PlanPeriodType.DAILY -> 600f
        PlanPeriodType.WEEKLY -> 3000f
        PlanPeriodType.MONTHLY -> 12000f
        PlanPeriodType.YEARLY -> 60000f
    }
    val sliderMin = when (periodType) {
        PlanPeriodType.DAILY -> 15f
        PlanPeriodType.WEEKLY -> 60f
        PlanPeriodType.MONTHLY -> 300f
        PlanPeriodType.YEARLY -> 1200f
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPlan == null) "تعریف برنامه جدید" else "ویرایش برنامه",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان برنامه یا پروژه") },
                    placeholder = { Text("مثلاً: مطالعه ریاضیات گسسته یا توسعه API") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_title_input"),
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("موضوع / شاخه (اختیاری)") },
                    placeholder = { Text("مثلاً: ترم پاییز، پروژه شرکت") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "دسته‌بندی فعالیت",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlanCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = {
                                Text(
                                    text = cat.titleFa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text(
                    text = "بازه هدف‌گذاری",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlanPeriodType.entries.forEach { pt ->
                        FilterChip(
                            selected = periodType == pt,
                            onClick = {
                                periodType = pt
                                targetMinutes = when (pt) {
                                    PlanPeriodType.DAILY -> 120
                                    PlanPeriodType.WEEKLY -> 600
                                    PlanPeriodType.MONTHLY -> 2400
                                    PlanPeriodType.YEARLY -> 24000
                                }
                            },
                            label = { Text(pt.titleFa) },
                        )
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "هدف زمانی (${periodType.titleFa})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = JalaliCalendar.formatMinutesFa(targetMinutes),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = targetMinutes.toFloat().coerceIn(sliderMin, sliderMax),
                        onValueChange = {
                            val step = when (periodType) {
                                PlanPeriodType.DAILY -> 15
                                PlanPeriodType.WEEKLY -> 30
                                PlanPeriodType.MONTHLY -> 60
                                PlanPeriodType.YEARLY -> 300
                            }
                            targetMinutes = ((it / step).roundToInt() * step).coerceAtLeast(step)
                        },
                        valueRange = sliderMin..sliderMax,
                    )
                }

                Column {
                    Text(
                        text = "روزهای برنامه‌ریزی هفته",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = "خالی = برنامه منعطف برای همه روزها",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    JalaliCalendar.SHORT_WEEKDAY_NAMES.forEachIndexed { idx, shortName ->
                        val selected = idx in scheduledDays
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    scheduledDays = if (selected) {
                                        scheduledDays - idx
                                    } else {
                                        scheduledDays + idx
                                    }
                                },
                            shape = CircleShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = shortName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "مدت پیش‌فرض هر جلسه",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(25, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = preferredBlockMinutes == mins,
                            onClick = { preferredBlockMinutes = mins },
                            label = { Text(JalaliCalendar.formatMinutesFa(mins)) },
                        )
                    }
                }

                Text(
                    text = "اولویت",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlanPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text(
                    text = "رنگ شاخص",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlanPalette.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (colorIndex == idx) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else Modifier
                                )
                                .clickable { colorIndex = idx },
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("یادداشت و جزئیات (اختیاری)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        initialPlan?.id,
                        title,
                        subject,
                        category,
                        periodType,
                        targetMinutes,
                        priority,
                        scheduledDays,
                        preferredBlockMinutes,
                        notes,
                        colorIndex,
                    )
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_plan_button"),
            ) {
                Text("ذخیره برنامه")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
    )
}

@Composable
fun AddDailyTaskDialog(
    plans: List<StudyPlanEntity>,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        category: PlanCategory,
        plannedMinutes: Int,
        startMinuteOfDay: Int?,
        planId: Long?,
    ) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }
    var category by remember { mutableStateOf(PlanCategory.ACADEMIC) }
    var plannedMinutes by remember { mutableIntStateOf(45) }
    var includeStartTime by remember { mutableStateOf(true) }
    var startHour by remember { mutableIntStateOf(9) }
    var startMinute by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("کار برنامه‌ریزی‌شده امروز") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (plans.isNotEmpty()) {
                    Text(
                        text = "اتصال به برنامه (اختیاری)",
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
                            label = { Text("مستقل") },
                        )
                        plans.forEach { plan ->
                            FilterChip(
                                selected = selectedPlanId == plan.id,
                                onClick = {
                                    selectedPlanId = plan.id
                                    category = plan.categoryEnum
                                    plannedMinutes = plan.preferredDurationMinutes
                                    if (title.isBlank()) title = plan.title
                                },
                                label = { Text(plan.title, maxLines = 1) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان فعالیت") },
                    placeholder = { Text("مثلاً: حل تمرین فصل سوم") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_task_title_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlanCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text(
                    text = "مدت زمان پیش‌بینی‌شده: ${JalaliCalendar.formatMinutesFa(plannedMinutes)}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(20, 30, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = plannedMinutes == mins,
                            onClick = { plannedMinutes = mins },
                            label = { Text(JalaliCalendar.formatMinutesFa(mins)) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("تعیین ساعت شروع", style = MaterialTheme.typography.labelLarge)
                    FilterChip(
                        selected = includeStartTime,
                        onClick = { includeStartTime = !includeStartTime },
                        label = {
                            Text(
                                if (includeStartTime) {
                                    JalaliCalendar.formatTimeOfDay(startHour * 60 + startMinute)
                                } else "بدون ساعت"
                            )
                        },
                    )
                }

                if (includeStartTime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TimeStepperBox(
                            label = "ساعت",
                            value = startHour,
                            onDecrease = { startHour = (startHour + 23) % 24 },
                            onIncrease = { startHour = (startHour + 1) % 24 },
                            modifier = Modifier.weight(1f),
                        )
                        TimeStepperBox(
                            label = "دقیقه",
                            value = startMinute,
                            onDecrease = { startMinute = (startMinute + 55) % 60 },
                            onIncrease = { startMinute = (startMinute + 5) % 60 },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title,
                        category,
                        plannedMinutes,
                        if (includeStartTime) startHour * 60 + startMinute else null,
                        selectedPlanId,
                    )
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_daily_task_button"),
            ) {
                Text("ثبت کار")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
    )
}

@Composable
fun TimeStepperBox(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextButton(onClick = onDecrease, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("−", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = JalaliCalendar.toPersianDigits(value.toString().padStart(2, '0')),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onIncrease, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("+", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun LogTimeCalculatorDialog(
    plans: List<StudyPlanEntity>,
    todayEpochDay: Long,
    initialPlanId: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        planId: Long?,
        title: String,
        category: PlanCategory,
        epochDay: Long,
        startMinuteOfDay: Int,
        durationMinutes: Int,
        focusScore: Int,
        notes: String,
    ) -> Unit,
) {
    val initialPlan = plans.firstOrNull { it.id == initialPlanId }
    var selectedPlanId by remember(initialPlanId) { mutableStateOf(initialPlan?.id) }
    var title by remember(initialPlanId) { mutableStateOf(initialPlan?.title ?: "") }
    var category by remember(initialPlanId) { mutableStateOf(initialPlan?.categoryEnum ?: PlanCategory.ACADEMIC) }
    var dayOffset by remember { mutableIntStateOf(0) } // 0 = today, -1 = yesterday, -2 = 2 days ago
    var useRangeCalculator by remember { mutableStateOf(true) }

    var startHour by remember { mutableIntStateOf(9) }
    var startMinute by remember { mutableIntStateOf(0) }
    var endHour by remember { mutableIntStateOf(10) }
    var endMinute by remember { mutableIntStateOf(30) }
    var directDurationMinutes by remember { mutableIntStateOf(60) }
    var focusScore by remember { mutableIntStateOf(4) }
    var notes by remember { mutableStateOf("") }

    val startTotal = startHour * 60 + startMinute
    val endTotal = endHour * 60 + endMinute
    val isInvalidEqualRange = useRangeCalculator && (endTotal == startTotal)
    val crossesMidnight = useRangeCalculator && (endTotal < startTotal)
    val computedRangeMinutes = when {
        endTotal > startTotal -> endTotal - startTotal
        endTotal < startTotal -> (24 * 60 - startTotal) + endTotal
        else -> 0
    }.coerceIn(0, 1440)

    val finalDuration = if (useRangeCalculator) computedRangeMinutes else directDurationMinutes

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("ثبت و محاسبه زمان فعالیت")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (plans.isNotEmpty()) {
                    Text("انتخاب برنامه (اختیاری)", style = MaterialTheme.typography.labelLarge)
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
                        plans.forEach { plan ->
                            FilterChip(
                                selected = selectedPlanId == plan.id,
                                onClick = {
                                    selectedPlanId = plan.id
                                    title = plan.title
                                    category = plan.categoryEnum
                                },
                                label = { Text(plan.title, maxLines = 1) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان فعالیت") },
                    placeholder = { Text("مثلاً: مرور جزوه یا جلسه تیمی") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("log_activity_title_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlanCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text("روز انجام فعالیت", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(0 to "امروز", -1 to "دیروز", -2 to "پریروز").forEach { (off, label) ->
                        FilterChip(
                            selected = dayOffset == off,
                            onClick = { dayOffset = off },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = useRangeCalculator,
                        onClick = { useRangeCalculator = true },
                        label = { Text("محاسبه بازه ساعتی") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = !useRangeCalculator,
                        onClick = { useRangeCalculator = false },
                        label = { Text("مدت مستقیم") },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (useRangeCalculator) {
                    Text("ساعت شروع", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TimeStepperBox(
                            label = "ساعت",
                            value = startHour,
                            onDecrease = { startHour = (startHour + 23) % 24 },
                            onIncrease = { startHour = (startHour + 1) % 24 },
                            modifier = Modifier.weight(1f),
                        )
                        TimeStepperBox(
                            label = "دقیقه",
                            value = startMinute,
                            onDecrease = { startMinute = (startMinute + 55) % 60 },
                            onIncrease = { startMinute = (startMinute + 5) % 60 },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text("ساعت پایان", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TimeStepperBox(
                            label = "ساعت",
                            value = endHour,
                            onDecrease = { endHour = (endHour + 23) % 24 },
                            onIncrease = { endHour = (endHour + 1) % 24 },
                            modifier = Modifier.weight(1f),
                        )
                        TimeStepperBox(
                            label = "دقیقه",
                            value = endMinute,
                            onDecrease = { endMinute = (endMinute + 55) % 60 },
                            onIncrease = { endMinute = (endMinute + 5) % 60 },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(15, 30, 45, 60, 90, 120, 180).forEach { mins ->
                            FilterChip(
                                selected = directDurationMinutes == mins,
                                onClick = { directDurationMinutes = mins },
                                label = { Text(JalaliCalendar.formatMinutesFa(mins)) },
                            )
                        }
                    }
                    Slider(
                        value = directDurationMinutes.toFloat(),
                        onValueChange = { directDurationMinutes = (it / 5f).roundToInt() * 5 },
                        valueRange = 10f..480f,
                    )
                }

                // Calculated duration highlight card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isInvalidEqualRange) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "مقدار زمان محاسبه‌شده:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isInvalidEqualRange) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                            Text(
                                text = if (isInvalidEqualRange) {
                                    "ساعت پایان را تغییر دهید"
                                } else {
                                    JalaliCalendar.formatMinutesFa(finalDuration)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isInvalidEqualRange) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                        }
                        if (crossesMidnight) {
                            Text(
                                text = "محاسبه با عبور از نیمه‌شب",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                    }
                }

                Text("کیفیت تمرکز در این جلسه", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    (1..5).forEach { score ->
                        IconButton(onClick = { focusScore = score }) {
                            Icon(
                                imageVector = if (score <= focusScore) Icons.Rounded.Star else Icons.Outlined.Star,
                                contentDescription = "امتیاز تمرکز $score",
                                tint = if (score <= focusScore) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("خلاصه پیشرفت / یادداشت") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        selectedPlanId,
                        title.ifBlank { category.titleFa },
                        category,
                        todayEpochDay + dayOffset,
                        startTotal,
                        finalDuration,
                        focusScore,
                        notes,
                    )
                },
                enabled = finalDuration > 0,
                modifier = Modifier.testTag("confirm_log_time_button"),
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ثبت زمان")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
    )
}

@Composable
fun DailyGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var minutes by remember { mutableIntStateOf(currentGoalMinutes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنظیم هدف زمانی روزانه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "هدف روزانه فعلی: ${JalaliCalendar.formatMinutesFa(minutes)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { minutes = ((it / 15f).roundToInt() * 15).coerceIn(30, 720) },
                    valueRange = 30f..720f,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(120, 180, 240, 360, 480).forEach { preset ->
                        OutlinedButton(onClick = { minutes = preset }) {
                            Text(JalaliCalendar.formatMinutesFa(preset))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(minutes) }) {
                Text("ذخیره هدف")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
    )
}
