package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.LogTimeCalculatorDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.theme.RahnegarTheme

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

@OptIn(ExperimentalMaterial3Api::class)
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
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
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
                            onPauseResumeTimer = viewModel::pauseOrResumeTimer,
                            onFinishTimer = { viewModel.finishAndSaveTimer() },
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
                            onDeleteLog = viewModel::deleteActivityLog,
                        )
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
}
