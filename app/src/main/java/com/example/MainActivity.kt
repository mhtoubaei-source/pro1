package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.StudyPlanEntity
import com.example.data.local.TimerMode
import com.example.ui.MainViewModel
import com.example.ui.components.AddDailyTaskDialog
import com.example.ui.components.AddEditPlanDialog
import com.example.ui.components.DailyGoalDialog
import com.example.ui.components.GlobalPrecisionTimerBar
import com.example.ui.components.LogTimeCalculatorDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.theme.NavyHeaderEnd
import com.example.ui.theme.NavyHeaderStart
import com.example.ui.theme.RahnegarTheme
import com.example.util.JalaliCalendar

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TODAY("today", R.string.nav_today, Icons.Filled.Today, Icons.Outlined.Today, "nav_today"),
    PLANS("plans", R.string.nav_plans, Icons.Filled.EditCalendar, Icons.Outlined.EditCalendar, "nav_plans"),
    TIMER("timer", R.string.nav_timer, Icons.Filled.Timer, Icons.Outlined.Timer, "nav_timer"),
    ANALYTICS("analytics", R.string.nav_analytics, Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_analytics"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RahnegarTheme {
                RahnegarApp()
            }
        }
    }
}

@Composable
fun RahnegarApp(
    viewModel: MainViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.TODAY.route

    var showPlanDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<StudyPlanEntity?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showLogTimeDialog by remember { mutableStateOf(false) }
    var logTimeInitialPlanId by remember { mutableStateOf<Long?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showSaveTimerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(AppDestination.TODAY.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavyHeaderStart, NavyHeaderEnd),
                            ),
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(R.string.subtitle_app),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val todayPd = JalaliCalendar.fromEpochDay(uiState.todayEpochDay)
                        Text(
                            text = todayPd.formatShort(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (currentRoute) {
                    AppDestination.TODAY.route -> {
                        FloatingActionButton(
                            onClick = {
                                logTimeInitialPlanId = null
                                showLogTimeDialog = true
                            },
                            modifier = Modifier.testTag("fab_log_time"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_log_time))
                        }
                    }
                    AppDestination.PLANS.route -> {
                        FloatingActionButton(
                            onClick = {
                                editingPlan = null
                                showPlanDialog = true
                            },
                            modifier = Modifier.testTag("fab_add_plan"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add_plan))
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    AnimatedVisibility(visible = currentRoute != AppDestination.TIMER.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            GlobalPrecisionTimerBar(
                                activeTimer = uiState.activeTimer,
                                displaySeconds = uiState.timerDisplaySeconds,
                                plans = uiState.plans,
                                onStartTimer = viewModel::startTimer,
                                onPauseResume = viewModel::pauseOrResumeTimer,
                                onFinishClick = { showSaveTimerDialog = true },
                                onDiscard = viewModel::discardTimer,
                                onOpenTimerScreen = { navigateTo(AppDestination.TIMER.route) },
                                modifier = Modifier.widthIn(max = 760.dp),
                            )
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.TODAY.route,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable(AppDestination.TODAY.route) {
                            TodayDashboardScreen(
                                uiState = uiState,
                                onOpenLogTimeDialog = { planId ->
                                    logTimeInitialPlanId = planId
                                    showLogTimeDialog = true
                                },
                                onOpenAddTaskDialog = { showAddTaskDialog = true },
                                onOpenGoalDialog = { showGoalDialog = true },
                                onNavigateToPlans = { navigateTo(AppDestination.PLANS.route) },
                                onNavigateToTimer = { navigateTo(AppDestination.TIMER.route) },
                                onNavigateToAnalytics = { navigateTo(AppDestination.ANALYTICS.route) },
                                onStartTimerForPlan = { plan ->
                                    viewModel.startTimer(
                                        planId = plan.id,
                                        title = plan.title,
                                        category = plan.categoryEnum,
                                        mode = TimerMode.STOPWATCH,
                                        targetDurationMinutes = plan.preferredDurationMinutes,
                                    )
                                    navigateTo(AppDestination.TIMER.route)
                                },
                                onToggleTask = viewModel::toggleDailyTask,
                                onDeleteTask = viewModel::deleteDailyTask,
                                onDeleteLog = viewModel::deleteActivityLog,
                            )
                        }

                        composable(AppDestination.PLANS.route) {
                            PlansScreen(
                                uiState = uiState,
                                onCategoryFilterChange = viewModel::setPlanCategoryFilter,
                                onPeriodFilterChange = viewModel::setPlanPeriodFilter,
                                onCreatePlan = {
                                    editingPlan = null
                                    showPlanDialog = true
                                },
                                onEditPlan = { plan ->
                                    editingPlan = plan
                                    showPlanDialog = true
                                },
                                onDeletePlan = viewModel::deletePlan,
                                onStartTimerForPlan = { plan ->
                                    viewModel.startTimer(
                                        planId = plan.id,
                                        title = plan.title,
                                        category = plan.categoryEnum,
                                        mode = TimerMode.STOPWATCH,
                                        targetDurationMinutes = plan.preferredDurationMinutes,
                                    )
                                    navigateTo(AppDestination.TIMER.route)
                                },
                                onLogTimeForPlan = { plan ->
                                    logTimeInitialPlanId = plan.id
                                    showLogTimeDialog = true
                                },
                            )
                        }

                        composable(AppDestination.TIMER.route) {
                            FocusTimerScreen(
                                uiState = uiState,
                                onStartTimer = viewModel::startTimer,
                                onPauseResume = viewModel::pauseOrResumeTimer,
                                onFinishAndSave = viewModel::finishAndSaveTimer,
                                onDiscardTimer = viewModel::discardTimer,
                                onLogCalculatedRange = viewModel::logManualActivity,
                            )
                        }

                        composable(AppDestination.ANALYTICS.route) {
                            AnalyticsScreen(
                                uiState = uiState,
                                onSelectPeriod = viewModel::selectAnalyticsPeriod,
                                onShiftOffset = viewModel::shiftPeriodOffset,
                                onResetOffset = viewModel::resetPeriodOffset,
                                onOpenLogTime = {
                                    logTimeInitialPlanId = null
                                    showLogTimeDialog = true
                                },
                                onLogTimeForPlan = { plan ->
                                    logTimeInitialPlanId = plan.id
                                    showLogTimeDialog = true
                                },
                                onStartTimerForPlan = { plan ->
                                    viewModel.startTimer(
                                        planId = plan.id,
                                        title = plan.title,
                                        category = plan.categoryEnum,
                                        mode = TimerMode.STOPWATCH,
                                        targetDurationMinutes = plan.preferredDurationMinutes,
                                    )
                                    navigateTo(AppDestination.TIMER.route)
                                },
                                onDeleteLog = viewModel::deleteActivityLog,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPlanDialog) {
        AddEditPlanDialog(
            initialPlan = editingPlan,
            onDismiss = { showPlanDialog = false },
            onConfirm = { existingId, title, subject, cat, periodType, targetMins, priority, days, blockMins, notes, colorIdx ->
                viewModel.savePlan(
                    existingId = existingId,
                    title = title,
                    subject = subject,
                    category = cat,
                    periodType = periodType,
                    targetMinutes = targetMins,
                    priority = priority,
                    scheduledDays = days,
                    preferredDurationMinutes = blockMins,
                    notes = notes,
                    colorIndex = colorIdx,
                )
                showPlanDialog = false
            },
        )
    }

    if (showAddTaskDialog) {
        AddDailyTaskDialog(
            plans = uiState.plans,
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, cat, plannedMins, startMinute, planId ->
                viewModel.addDailyTask(
                    title = title,
                    category = cat,
                    plannedMinutes = plannedMins,
                    startMinuteOfDay = startMinute,
                    planId = planId,
                    epochDay = uiState.todayEpochDay,
                )
                showAddTaskDialog = false
            },
        )
    }

    if (showLogTimeDialog) {
        LogTimeCalculatorDialog(
            plans = uiState.plans,
            todayEpochDay = uiState.todayEpochDay,
            initialPlanId = logTimeInitialPlanId,
            onDismiss = { showLogTimeDialog = false },
            onConfirm = { planId, title, cat, epochDay, startMin, durationMins, focus, notes ->
                viewModel.logManualActivity(
                    planId = planId,
                    title = title,
                    category = cat,
                    epochDay = epochDay,
                    startMinuteOfDay = startMin,
                    durationMinutes = durationMins,
                    focusScore = focus,
                    notes = notes,
                )
                showLogTimeDialog = false
            },
        )
    }

    if (showGoalDialog) {
        DailyGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = { showGoalDialog = false },
            onConfirm = { newMinutes ->
                viewModel.updateDailyGoal(newMinutes)
                showGoalDialog = false
            },
        )
    }

    if (showSaveTimerDialog && uiState.activeTimer.isActive) {
        var focusScore by remember { mutableIntStateOf(4) }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveTimerDialog = false },
            title = { Text("ذخیره جلسه تایمر دقیق") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "مدت ثبت‌شده: ${JalaliCalendar.formatDurationFa(uiState.activeTimer.currentElapsedSeconds())}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("میزان تمرکز:", style = MaterialTheme.typography.labelLarge)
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
                        showSaveTimerDialog = false
                        viewModel.finishAndSaveTimer(focusScore, notes)
                    },
                ) {
                    Text("ثبت نهایی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTimerDialog = false }) { Text("ادامه تایمر") }
            },
        )
    }
}
