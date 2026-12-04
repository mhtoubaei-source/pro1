package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActiveTimerSnapshot
import com.example.data.local.ActivityLogEntity
import com.example.data.local.ActivitySource
import com.example.data.local.DailyTaskEntity
import com.example.data.local.PlanCategory
import com.example.data.local.PlanPeriodType
import com.example.data.local.PlanPriority
import com.example.data.local.RahnegarDatabase
import com.example.data.local.StudyPlanEntity
import com.example.data.local.TimerMode
import com.example.data.local.TimerPreferences
import com.example.data.repository.PlannerRepository
import com.example.util.AnalyticsPeriod
import com.example.util.JalaliCalendar
import com.example.util.PeriodAnalytics
import com.example.util.TimeAnalyticsCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class MainUiState(
    val todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val plans: List<StudyPlanEntity> = emptyList(),
    val todayTasks: List<DailyTaskEntity> = emptyList(),
    val allLogs: List<ActivityLogEntity> = emptyList(),
    val todayAnalytics: PeriodAnalytics? = TimeAnalyticsCalculator.calculate(
        period = AnalyticsPeriod.DAILY,
        offset = 0,
        todayEpochDay = JalaliCalendar.todayEpochDay(),
        plans = emptyList(),
        logs = emptyList(),
        dailyGoalMinutes = 240,
    ),
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.WEEKLY,
    val periodOffset: Int = 0,
    val selectedAnalytics: PeriodAnalytics? = TimeAnalyticsCalculator.calculate(
        period = AnalyticsPeriod.WEEKLY,
        offset = 0,
        todayEpochDay = JalaliCalendar.todayEpochDay(),
        plans = emptyList(),
        logs = emptyList(),
        dailyGoalMinutes = 240,
    ),
    val dailyGoalMinutes: Int = 240,
    val activeTimer: ActiveTimerSnapshot = ActiveTimerSnapshot(),
    val timerDisplaySeconds: Long = 0L,
    val selectedPlanCategoryFilter: PlanCategory? = null,
    val selectedPlanPeriodFilter: PlanPeriodType? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val database = RahnegarDatabase.getInstance(application)
    private val timerPreferences = TimerPreferences(application)
    private val repository = PlannerRepository(
        planDao = database.planDao(),
        dailyTaskDao = database.dailyTaskDao(),
        activityLogDao = database.activityLogDao(),
        timerPreferences = timerPreferences,
    )

    private val _selectedPeriod = MutableStateFlow(AnalyticsPeriod.WEEKLY)
    private val _periodOffset = MutableStateFlow(0)
    private val _planCategoryFilter = MutableStateFlow<PlanCategory?>(null)
    private val _planPeriodFilter = MutableStateFlow<PlanPeriodType?>(null)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    // Emits current epochDay only when calendar day changes (checked every 60s)
    private val todayEpochDayFlow = flow {
        while (true) {
            emit(JalaliCalendar.todayEpochDay())
            delay(60_000L)
        }
    }.distinctUntilChanged()

    // Emits current timestamp every 1s ONLY while timer is actively running
    private val timerTickMillisFlow = repository.activeTimer
        .flatMapLatest { timer ->
            if (timer.isActive && timer.isRunning) {
                flow {
                    while (true) {
                        emit(System.currentTimeMillis())
                        delay(1000L)
                    }
                }
            } else {
                flowOf(System.currentTimeMillis())
            }
        }

    private val baseDataFlow = combine(
        repository.activePlans,
        repository.allTasks,
        repository.allLogs,
        repository.dailyGoalMinutes,
    ) { plans, tasks, logs, goalMinutes ->
        DataBundle(plans, tasks, logs, goalMinutes)
    }

    private val filterFlow = combine(
        _selectedPeriod,
        _periodOffset,
        _planCategoryFilter,
        _planPeriodFilter,
    ) { period, offset, catFilter, periodFilter ->
        FilterBundle(period, offset, catFilter, periodFilter)
    }

    private val analyticsStateFlow = combine(
        baseDataFlow,
        filterFlow,
        todayEpochDayFlow,
    ) { data, filters, today ->
        val todayTasks = data.tasks.filter { it.scheduledEpochDay == today }
        val todayAnalytics = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.DAILY,
            offset = 0,
            todayEpochDay = today,
            plans = data.plans,
            logs = data.logs,
            dailyGoalMinutes = data.goalMinutes,
        )
        val selectedAnalytics = TimeAnalyticsCalculator.calculate(
            period = filters.period,
            offset = filters.offset,
            todayEpochDay = today,
            plans = data.plans,
            logs = data.logs,
            dailyGoalMinutes = data.goalMinutes,
        )
        AnalyticsBundle(
            todayEpochDay = today,
            data = data,
            filters = filters,
            todayTasks = todayTasks,
            todayAnalytics = todayAnalytics,
            selectedAnalytics = selectedAnalytics,
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        analyticsStateFlow,
        repository.activeTimer,
        timerTickMillisFlow,
    ) { bundle, timer, nowMillis ->
        val elapsed = timer.currentElapsedSeconds(nowMillis)
        val displaySeconds = if (timer.isActive && timer.mode == TimerMode.POMODORO) {
            (timer.targetDurationSeconds - elapsed).coerceAtLeast(0L)
        } else {
            elapsed
        }

        MainUiState(
            todayEpochDay = bundle.todayEpochDay,
            plans = bundle.data.plans,
            todayTasks = bundle.todayTasks,
            allLogs = bundle.data.logs,
            todayAnalytics = bundle.todayAnalytics,
            selectedPeriod = bundle.filters.period,
            periodOffset = bundle.filters.offset,
            selectedAnalytics = bundle.selectedAnalytics,
            dailyGoalMinutes = bundle.data.goalMinutes,
            activeTimer = timer,
            timerDisplaySeconds = displaySeconds,
            selectedPlanCategoryFilter = bundle.filters.categoryFilter,
            selectedPlanPeriodFilter = bundle.filters.periodFilter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MainUiState(),
    )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectAnalyticsPeriod(period: AnalyticsPeriod) {
        _selectedPeriod.value = period
        _periodOffset.value = 0
    }

    fun shiftPeriodOffset(delta: Int) {
        _periodOffset.value += delta
    }

    fun resetPeriodOffset() {
        _periodOffset.value = 0
    }

    fun setPlanCategoryFilter(category: PlanCategory?) {
        _planCategoryFilter.value = category
    }

    fun setPlanPeriodFilter(periodType: PlanPeriodType?) {
        _planPeriodFilter.value = periodType
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            repository.setDailyGoalMinutes(minutes)
            _snackbarMessage.value = "هدف روزانه به ${JalaliCalendar.formatMinutesFa(minutes)} تغییر یافت"
        }
    }

    fun savePlan(
        existingId: Long? = null,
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
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val existingPlan = if (existingId != null && existingId > 0L) {
            uiState.value.plans.firstOrNull { it.id == existingId }
        } else null

        viewModelScope.launch {
            val entity = StudyPlanEntity(
                id = existingId ?: 0L,
                title = cleanTitle,
                subject = subject.trim(),
                category = category.name,
                periodType = periodType.name,
                targetMinutes = targetMinutes.coerceAtLeast(15),
                priority = priority.name,
                scheduledDaysCsv = scheduledDays.sorted().joinToString(","),
                preferredDurationMinutes = preferredDurationMinutes.coerceIn(10, 480),
                notes = notes.trim(),
                colorIndex = colorIndex,
                isArchived = existingPlan?.isArchived ?: false,
                createdAtMillis = existingPlan?.createdAtMillis ?: System.currentTimeMillis(),
            )
            if (existingId != null && existingId > 0L) {
                repository.updatePlan(entity)
                _snackbarMessage.value = "برنامه «$cleanTitle» به‌روزرسانی شد"
            } else {
                repository.insertPlan(entity)
                _snackbarMessage.value = "برنامه «$cleanTitle» اضافه شد"
            }
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            repository.deletePlan(planId)
            _snackbarMessage.value = "برنامه حذف شد"
        }
    }

    fun addDailyTask(
        title: String,
        category: PlanCategory,
        plannedMinutes: Int,
        startMinuteOfDay: Int?,
        planId: Long? = null,
        epochDay: Long = JalaliCalendar.todayEpochDay(),
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            repository.insertTask(
                DailyTaskEntity(
                    planId = planId,
                    title = cleanTitle,
                    category = category.name,
                    scheduledEpochDay = epochDay,
                    plannedMinutes = plannedMinutes.coerceIn(5, 720),
                    startMinuteOfDay = startMinuteOfDay,
                )
            )
            _snackbarMessage.value = "کار روزانه ثبت شد"
        }
    }

    fun toggleDailyTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.isCompleted)
        }
    }

    fun deleteDailyTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun startTimer(
        planId: Long?,
        title: String,
        category: PlanCategory,
        mode: TimerMode,
        targetDurationMinutes: Int,
    ) {
        val resolvedTitle = title.trim().ifEmpty {
            if (category == PlanCategory.ACADEMIC) "جلسه مطالعه" else "فعالیت کاری"
        }
        viewModelScope.launch {
            repository.saveTimerSnapshot(
                ActiveTimerSnapshot(
                    isActive = true,
                    isRunning = true,
                    accumulatedSeconds = 0L,
                    lastResumedAtMillis = System.currentTimeMillis(),
                    planId = planId,
                    title = resolvedTitle,
                    category = category,
                    mode = mode,
                    targetDurationSeconds = (targetDurationMinutes.coerceIn(1, 360)) * 60L,
                )
            )
        }
    }

    fun pauseOrResumeTimer() {
        val current = uiState.value.activeTimer
        if (!current.isActive) return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            if (current.isRunning) {
                val totalElapsed = current.currentElapsedSeconds(now)
                repository.saveTimerSnapshot(
                    current.copy(
                        isRunning = false,
                        accumulatedSeconds = totalElapsed,
                        lastResumedAtMillis = 0L,
                    )
                )
            } else {
                repository.saveTimerSnapshot(
                    current.copy(
                        isRunning = true,
                        lastResumedAtMillis = now,
                    )
                )
            }
        }
    }

    fun finishAndSaveTimer(focusScore: Int = 4, notes: String = "") {
        val current = uiState.value.activeTimer
        if (!current.isActive) return
        val now = System.currentTimeMillis()
        val elapsedSeconds = current.currentElapsedSeconds(now).coerceAtLeast(1L)
        val startMillis = now - (elapsedSeconds * 1000L)
        viewModelScope.launch {
            repository.insertActivityLog(
                ActivityLogEntity(
                    planId = current.planId,
                    title = current.title.ifBlank { current.category.titleFa },
                    category = current.category.name,
                    epochDay = JalaliCalendar.epochDayFromMillis(startMillis),
                    startTimeMillis = startMillis,
                    endTimeMillis = now,
                    durationSeconds = elapsedSeconds,
                    focusScore = focusScore.coerceIn(1, 5),
                    source = if (current.mode == TimerMode.POMODORO) {
                        ActivitySource.POMODORO.name
                    } else {
                        ActivitySource.TIMER.name
                    },
                    notes = notes.trim(),
                )
            )
            repository.clearTimer()
            _snackbarMessage.value = "${JalaliCalendar.formatDurationFa(elapsedSeconds)} در گزارش پیشرفت ثبت شد"
        }
    }

    fun discardTimer() {
        viewModelScope.launch {
            repository.clearTimer()
        }
    }

    fun logManualActivity(
        planId: Long?,
        title: String,
        category: PlanCategory,
        epochDay: Long,
        startMinuteOfDay: Int,
        durationMinutes: Int,
        focusScore: Int,
        notes: String,
    ) {
        val cleanTitle = title.trim().ifEmpty { category.titleFa }
        val safeDurationMin = durationMinutes.coerceIn(1, 1440)
        val safeStartMinute = startMinuteOfDay.coerceIn(0, 1439)
        val startMillis = epochDayAndMinuteToMillis(epochDay, safeStartMinute)
        val endMillis = startMillis + (safeDurationMin * 60_000L)

        viewModelScope.launch {
            repository.insertActivityLog(
                ActivityLogEntity(
                    planId = planId,
                    title = cleanTitle,
                    category = category.name,
                    epochDay = epochDay,
                    startTimeMillis = startMillis,
                    endTimeMillis = endMillis,
                    durationSeconds = safeDurationMin * 60L,
                    focusScore = focusScore.coerceIn(1, 5),
                    source = ActivitySource.MANUAL.name,
                    notes = notes.trim(),
                )
            )
            _snackbarMessage.value = "فعالیت «$cleanTitle» (${JalaliCalendar.formatMinutesFa(safeDurationMin)}) ثبت شد"
        }
    }

    fun deleteActivityLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteActivityLog(logId)
            _snackbarMessage.value = "رکورد فعالیت حذف شد"
        }
    }

    private fun epochDayAndMinuteToMillis(epochDay: Long, minuteOfDay: Int): Long {
        val (gy, gm, gd) = JalaliCalendar.epochDayToGregorian(epochDay)
        val cal = Calendar.getInstance()
        cal.set(gy, gm - 1, gd, minuteOfDay / 60, minuteOfDay % 60, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private data class DataBundle(
        val plans: List<StudyPlanEntity>,
        val tasks: List<DailyTaskEntity>,
        val logs: List<ActivityLogEntity>,
        val goalMinutes: Int,
    )

    private data class FilterBundle(
        val period: AnalyticsPeriod,
        val offset: Int,
        val categoryFilter: PlanCategory?,
        val periodFilter: PlanPeriodType?,
    )

    private data class AnalyticsBundle(
        val todayEpochDay: Long,
        val data: DataBundle,
        val filters: FilterBundle,
        val todayTasks: List<DailyTaskEntity>,
        val todayAnalytics: PeriodAnalytics,
        val selectedAnalytics: PeriodAnalytics,
    )
}
