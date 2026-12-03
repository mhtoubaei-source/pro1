package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Query("SELECT * FROM plans WHERE isArchived = 0 ORDER BY createdAtMillis DESC")
    fun observeActivePlans(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM plans ORDER BY createdAtMillis DESC")
    fun observeAllPlans(): Flow<List<StudyPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: StudyPlanEntity): Long

    @Update
    suspend fun updatePlan(plan: StudyPlanEntity)

    @Query("DELETE FROM plans WHERE id = :id")
    suspend fun deletePlanById(id: Long)
}

@Dao
interface DailyTaskDao {
    @Query("SELECT * FROM daily_tasks ORDER BY isCompleted ASC, startMinuteOfDay ASC, createdAtMillis DESC")
    fun observeAllTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks WHERE scheduledEpochDay = :epochDay ORDER BY isCompleted ASC, startMinuteOfDay ASC, createdAtMillis DESC")
    fun observeTasksForDay(epochDay: Long): Flow<List<DailyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DailyTaskEntity): Long

    @Update
    suspend fun updateTask(task: DailyTaskEntity)

    @Query("UPDATE daily_tasks SET isCompleted = :completed, completedAtMillis = :completedAtMillis WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, completed: Boolean, completedAtMillis: Long?)

    @Query("DELETE FROM daily_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY startTimeMillis DESC")
    fun observeAllLogs(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE epochDay BETWEEN :startDay AND :endDay ORDER BY startTimeMillis DESC")
    fun observeLogsBetween(startDay: Long, endDay: Long): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity): Long

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)
}
