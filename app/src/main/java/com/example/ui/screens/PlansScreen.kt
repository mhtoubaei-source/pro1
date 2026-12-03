package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlanCategory
import com.example.data.local.PlanPeriodType
import com.example.data.local.StudyPlanEntity
import com.example.ui.MainUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PriorityBadge
import com.example.ui.theme.PlanPalette
import com.example.util.AnalyticsPeriod
import com.example.util.JalaliCalendar
import com.example.util.TimeAnalyticsCalculator
import kotlin.math.roundToInt

@Composable
fun PlansScreen(
    uiState: MainUiState,
    onCategoryFilterChange: (PlanCategory?) -> Unit,
    onPeriodFilterChange: (PlanPeriodType?) -> Unit,
    onCreatePlan: () -> Unit,
    onEditPlan: (StudyPlanEntity) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onStartTimerForPlan: (StudyPlanEntity) -> Unit,
    onLogTimeForPlan: (StudyPlanEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredPlans = uiState.plans.filter { plan ->
        val catOk = uiState.selectedPlanCategoryFilter == null || plan.categoryEnum == uiState.selectedPlanCategoryFilter
        val periodOk = uiState.selectedPlanPeriodFilter == null || plan.periodTypeEnum == uiState.selectedPlanPeriodFilter
        catOk && periodOk
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "مدیریت برنامه‌های تحصیلی و کاری",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${JalaliCalendar.toPersianDigits(uiState.plans.size)} برنامه فعال تعریف‌شده",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onCreatePlan,
                        modifier = Modifier.testTag("plans_create_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("برنامه جدید")
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = uiState.selectedPlanCategoryFilter == null,
                        onClick = { onCategoryFilterChange(null) },
                        label = { Text("همه دسته‌ها") },
                    )
                    PlanCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = uiState.selectedPlanCategoryFilter == cat,
                            onClick = {
                                onCategoryFilterChange(if (uiState.selectedPlanCategoryFilter == cat) null else cat)
                            },
                            label = { Text(cat.titleFa) },
                        )
                    }
                }
            }

            // Period Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = uiState.selectedPlanPeriodFilter == null,
                        onClick = { onPeriodFilterChange(null) },
                        label = { Text("همه بازه‌ها") },
                    )
                    PlanPeriodType.entries.forEach { pt ->
                        FilterChip(
                            selected = uiState.selectedPlanPeriodFilter == pt,
                            onClick = {
                                onPeriodFilterChange(if (uiState.selectedPlanPeriodFilter == pt) null else pt)
                            },
                            label = { Text("هدف ${pt.titleFa}") },
                        )
                    }
                }
            }

            if (filteredPlans.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.EventNote,
                        title = if (uiState.plans.isEmpty()) "هنوز برنامه‌ای تعریف نکرده‌اید" else "برنامه‌ای با این فیلتر یافت نشد",
                        description = "با تعریف برنامه‌های تحصیلی، پژوهشی یا کاری، ره‌نگار میزان زمان مورد نیاز، سرعت پیشرفت و درصد تحقق را در بازه‌های روزانه تا سالانه محاسبه می‌کند.",
                        actionLabel = "تعریف برنامه جدید",
                        actionTestTag = "plans_empty_create_button",
                        onActionClick = onCreatePlan,
                    )
                }
            } else {
                items(filteredPlans, key = { "plan_${it.id}" }) { plan ->
                    val analyticsPeriod = when (plan.periodTypeEnum) {
                        PlanPeriodType.DAILY -> AnalyticsPeriod.DAILY
                        PlanPeriodType.WEEKLY -> AnalyticsPeriod.WEEKLY
                        PlanPeriodType.MONTHLY -> AnalyticsPeriod.MONTHLY
                        PlanPeriodType.YEARLY -> AnalyticsPeriod.YEARLY
                    }
                    val periodStats = TimeAnalyticsCalculator.calculate(
                        period = analyticsPeriod,
                        offset = 0,
                        todayEpochDay = uiState.todayEpochDay,
                        plans = listOf(plan),
                        logs = uiState.allLogs,
                        dailyGoalMinutes = uiState.dailyGoalMinutes,
                    )
                    val summary = periodStats.planProgressList.firstOrNull()
                    val accent = PlanPalette[plan.colorIndex.coerceIn(0, PlanPalette.lastIndex)]
                    val loggedInPeriod = summary?.loggedMinutesInPeriod ?: 0
                    val target = plan.targetMinutes.coerceAtLeast(1)
                    val ratio = (loggedInPeriod.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val allTimeMinutes = summary?.allTimeMinutes ?: 0

                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp, 42.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent),
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = plan.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            CategoryBadge(category = plan.categoryEnum)
                                            PriorityBadge(priority = plan.priorityEnum)
                                            if (plan.subject.isNotBlank()) {
                                                Text(
                                                    text = "• ${plan.subject}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onEditPlan(plan) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = stringResource(R.string.action_edit),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeletePlan(plan.id) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_item),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }

                            // Progress bar & time stats
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "پیشرفت ${plan.periodTypeEnum.titleFa}: ${JalaliCalendar.formatMinutesFa(loggedInPeriod)} از ${JalaliCalendar.formatMinutesFa(target)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "${JalaliCalendar.toPersianDigits((ratio * 100f).roundToInt())}٪",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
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
                                        text = "کل زمان انباشته: ${JalaliCalendar.formatMinutesFa(allTimeMinutes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    val remaining = (target - loggedInPeriod).coerceAtLeast(0)
                                    Text(
                                        text = if (remaining > 0) {
                                            "باقی‌مانده: ${JalaliCalendar.formatMinutesFa(remaining)}"
                                        } else {
                                            "هدف این بازه تکمیل شد"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (remaining > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }

                            // Weekday dots
                            if (plan.scheduledDays.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "روزها:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    JalaliCalendar.SHORT_WEEKDAY_NAMES.forEachIndexed { idx, name ->
                                        val active = idx in plan.scheduledDays
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (active) accent.copy(alpha = 0.16f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        }
                                    }
                                }
                            }

                            if (plan.notes.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                ) {
                                    Text(
                                        text = plan.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onLogTimeForPlan(plan) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ثبت زمان")
                                }
                                Button(
                                    onClick = { onStartTimerForPlan(plan) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("شروع زمان‌سنج")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
