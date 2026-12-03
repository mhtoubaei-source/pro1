package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlanCategory(val titleFa: String) {
    ACADEMIC("تحصیلی"),
    WORK("کاری"),
    PERSONAL("توسعه فردی");

    companion object {
        fun fromName(raw: String): PlanCategory =
            entries.firstOrNull { it.name == raw } ?: ACADEMIC
    }
}

enum class PlanPeriodType(val titleFa: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه"),
    YEARLY("سالانه");

    companion object {
        fun fromName(raw: String): PlanPeriodType =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class PlanPriority(val titleFa: String) {
    HIGH("اولویت بالا"),
    MEDIUM("اولویت متوسط"),
    LOW("عادی");

    companion object {
        fun fromName(raw: String): PlanPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ActivitySource(val titleFa: String) {
    TIMER("زمان‌سنج زنده"),
    POMODORO("پومودورو"),
    MANUAL("ثبت دستی");

    companion object {
        fun fromName(raw: String): ActivitySource =
            entries.firstOrNull { it.name == raw } ?: MANUAL
    }
}

@Entity(tableName = "plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String = "",
    val category: String = PlanCategory.ACADEMIC.name,
    val periodType: String = PlanPeriodType.DAILY.name,
    val targetMinutes: Int = 60,
    val priority: String = PlanPriority.MEDIUM.name,
    val scheduledDaysCsv: String = "0,1,2,3,4",
    val preferredStartMinuteOfDay: Int? = null,
    val preferredDurationMinutes: Int = 60,
    val notes: String = "",
    val colorIndex: Int = 0,
    val isArchived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val categoryEnum: PlanCategory get() = PlanCategory.fromName(category)
    val periodTypeEnum: PlanPeriodType get() = PlanPeriodType.fromName(periodType)
    val priorityEnum: PlanPriority get() = PlanPriority.fromName(priority)
    val scheduledDays: Set<Int>
        get() = scheduledDaysCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..6 }
            .toSet()
}

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long? = null,
    val title: String,
    val category: String = PlanCategory.ACADEMIC.name,
    val scheduledEpochDay: Long,
    val plannedMinutes: Int = 45,
    val startMinuteOfDay: Int? = null,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val categoryEnum: PlanCategory get() = PlanCategory.fromName(category)
}

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long? = null,
    val title: String,
    val category: String = PlanCategory.ACADEMIC.name,
    val epochDay: Long,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationSeconds: Long,
    val focusScore: Int = 4,
    val source: String = ActivitySource.MANUAL.name,
    val notes: String = "",
) {
    val categoryEnum: PlanCategory get() = PlanCategory.fromName(category)
    val sourceEnum: ActivitySource get() = ActivitySource.fromName(source)
}
