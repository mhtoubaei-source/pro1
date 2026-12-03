package com.example.data.repository

import com.example.data.local.ActiveTimerSnapshot
import com.example.data.local.ActivityLogDao
import com.example.data.local.ActivityLogEntity
import com.example.data.local.DailyTaskDao
import com.example.data.local.DailyTaskEntity
import com.example.data.local.PlanDao
import com.example.data.local.StudyPlanEntity
import com.example.data.local.TimerPreferences
import kotlinx.coroutines.flow.Flow

class PlannerRepository(
    private val planDao: PlanDao,
    private val dailyTaskDao: DailyTaskDao,
    private val activityLogDao: ActivityLogDao,
    private val timerPreferences: TimerPreferences,
) {
    val activePlans: Flow<List<StudyPlanEntity>> = planDao.observeActivePlans()
    val allPlans: Flow<List<StudyPlanEntity>> = planDao.observeAllPlans()
    val allTasks: Flow<List<DailyTaskEntity>> = dailyTaskDao.observeAllTasks()
    val allLogs: Flow<List<ActivityLogEntity>> = activityLogDao.observeAllLogs()
    val dailyGoalMinutes: Flow<Int> = timerPreferences.dailyGoalMinutes
    val activeTimer: Flow<ActiveTimerSnapshot> = timerPreferences.activeTimer

    suspend fun insertPlan(plan: StudyPlanEntity): Long = planDao.insertPlan(plan)
    suspend fun updatePlan(plan: StudyPlanEntity) = planDao.updatePlan(plan)
    suspend fun deletePlan(id: Long) = planDao.deletePlanById(id)

    suspend fun insertTask(task: DailyTaskEntity): Long = dailyTaskDao.insertTask(task)
    suspend fun toggleTaskCompleted(id: Long, completed: Boolean) {
        dailyTaskDao.setTaskCompleted(
            id = id,
            completed = completed,
            completedAtMillis = if (completed) System.currentTimeMillis() else null
        )
    }
    suspend fun deleteTask(id: Long) = dailyTaskDao.deleteTaskById(id)

    suspend fun insertActivityLog(log: ActivityLogEntity): Long = activityLogDao.insertLog(log)
    suspend fun deleteActivityLog(id: Long) = activityLogDao.deleteLogById(id)

    suspend fun setDailyGoalMinutes(minutes: Int) = timerPreferences.setDailyGoalMinutes(minutes)
    suspend fun saveTimerSnapshot(snapshot: ActiveTimerSnapshot) = timerPreferences.saveTimerSnapshot(snapshot)
    suspend fun clearTimer() = timerPreferences.clearTimer()
}
