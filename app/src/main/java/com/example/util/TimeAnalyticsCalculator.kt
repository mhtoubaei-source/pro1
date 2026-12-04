package com.example.util

import com.example.data.local.ActivityLogEntity
import com.example.data.local.PlanCategory
import com.example.data.local.PlanPeriodType
import com.example.data.local.StudyPlanEntity
import kotlin.math.roundToInt

enum class AnalyticsPeriod(val titleFa: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه"),
    YEARLY("سالانه"),
}

enum class VarianceStatus(val titleFa: String) {
    COMPLETED("تکمیل هدف"),
    AHEAD("پیشرو از برنامه"),
    ON_TRACK("مطابق برنامه"),
    SLIGHT_DELAY("نیاز به جبران"),
    CRITICAL_GAP("اختلاف بحرانی"),
}

data class CategoryBreakdown(
    val category: PlanCategory,
    val totalMinutes: Int,
    val sessionCount: Int,
    val shareFraction: Float,
)

data class StackedBarBucket(
    val label: String,
    val epochDayStart: Long,
    val academicMinutes: Int,
    val workMinutes: Int,
    val personalMinutes: Int,
) {
    val totalMinutes: Int get() = academicMinutes + workMinutes + personalMinutes
}

data class MonthlyHeatmapCell(
    val dayOfMonth: Int,
    val epochDay: Long,
    val dayOfWeek: Int, // 0=Sat .. 6=Fri
    val totalMinutes: Int,
    val academicMinutes: Int,
    val workMinutes: Int,
    val personalMinutes: Int,
    val intensityLevel: Int, // 0..4
)

data class YearlyDayCell(
    val epochDay: Long,
    val totalMinutes: Int,
    val intensityLevel: Int, // 0..4
)

data class PlanProgressSummary(
    val plan: StudyPlanEntity,
    val loggedMinutesInPeriod: Int,
    val targetMinutesInPeriod: Int,
    val expectedMinutesToDate: Int,
    val allTimeMinutes: Int,
    val sessionCount: Int,
    val completionFraction: Float,
    val remainingMinutes: Int,
    val totalVarianceMinutes: Int, // logged - target
    val paceVarianceMinutes: Int,  // logged - expectedToDate
    val paceVariancePercent: Int,
    val dailyPaceMinutes: Int,
    val requiredDailyCatchUpMinutes: Int,
    val varianceStatus: VarianceStatus,
)

data class PeriodAnalytics(
    val period: AnalyticsPeriod,
    val offset: Int,
    val periodLabel: String,
    val periodSubLabel: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val daysCount: Int,
    val elapsedDaysInRange: Int,
    val remainingDaysInRange: Int,
    val totalSeconds: Long,
    val totalMinutes: Int,
    val targetMinutes: Int,
    val expectedMinutesToDate: Int,
    val completionFraction: Float,
    val varianceMinutes: Int, // positive = surplus, negative = remaining
    val paceVarianceMinutes: Int, // positive = ahead of schedule, negative = behind schedule
    val paceVariancePercent: Int,
    val overallVarianceStatus: VarianceStatus,
    val requiredDailyCatchUpMinutes: Int,
    val previousPeriodMinutes: Int,
    val deltaPercent: Int?, // null if previous period had 0
    val sessionCount: Int,
    val activeDaysCount: Int,
    val avgDailyMinutes: Int,
    val avgSessionMinutes: Int,
    val avgFocusScore: Float,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val categoryBreakdowns: List<CategoryBreakdown>,
    val periodLogs: List<ActivityLogEntity>,
    val dailyTimeOfDayBuckets: List<StackedBarBucket>,
    val weeklyDayBuckets: List<StackedBarBucket>,
    val monthlyHeatmapCells: List<MonthlyHeatmapCell>,
    val monthlyWeeklyBuckets: List<StackedBarBucket>,
    val yearlyMonthBuckets: List<StackedBarBucket>,
    val yearlyStartDayOfWeek: Int,
    val yearlyDayCells: List<YearlyDayCell>,
    val planProgressList: List<PlanProgressSummary>,
)

object TimeAnalyticsCalculator {

    fun calculate(
        period: AnalyticsPeriod,
        offset: Int,
        todayEpochDay: Long,
        plans: List<StudyPlanEntity>,
        logs: List<ActivityLogEntity>,
        dailyGoalMinutes: Int,
    ): PeriodAnalytics {
        val range = resolvePeriodRange(period, offset, todayEpochDay)
        val prevRange = resolvePeriodRange(period, offset - 1, todayEpochDay)

        val periodLogs = logs.filter { it.epochDay in range.startDay..range.endDay }
            .sortedByDescending { it.startTimeMillis }
        val prevLogs = logs.filter { it.epochDay in prevRange.startDay..prevRange.endDay }

        val totalSeconds = periodLogs.sumOf { it.durationSeconds }
        val totalMinutes = (totalSeconds / 60L).toInt()
        val prevMinutes = (prevLogs.sumOf { it.durationSeconds } / 60L).toInt()

        val deltaPercent = if (prevMinutes > 0) {
            (((totalMinutes - prevMinutes).toDouble() / prevMinutes.toDouble()) * 100.0).roundToInt()
        } else null

        val targetMinutes = computePeriodTargetMinutes(
            period = period,
            daysCount = range.daysCount,
            plans = plans,
            dailyGoalMinutes = dailyGoalMinutes,
        )

        val completionFraction = if (targetMinutes > 0) {
            (totalMinutes.toFloat() / targetMinutes.toFloat()).coerceIn(0f, 1.5f)
        } else 0f

        val varianceMinutes = totalMinutes - targetMinutes
        val activeDays = periodLogs.map { it.epochDay }.distinct().size
        val elapsedDaysInRange = when {
            offset < 0 -> range.daysCount
            offset > 0 -> 0
            else -> (todayEpochDay - range.startDay + 1L).toInt().coerceIn(1, range.daysCount)
        }
        val remainingDaysInRange = (range.daysCount - elapsedDaysInRange).coerceAtLeast(0)
        val expectedMinutesToDate = if (range.daysCount > 0) {
            ((targetMinutes.toDouble() * elapsedDaysInRange.toDouble()) / range.daysCount.toDouble())
                .roundToInt()
                .coerceIn(0, targetMinutes)
        } else 0
        val paceVarianceMinutes = totalMinutes - expectedMinutesToDate
        val paceVariancePercent = if (expectedMinutesToDate > 0) {
            (((totalMinutes - expectedMinutesToDate).toDouble() / expectedMinutesToDate.toDouble()) * 100.0).roundToInt()
        } else 0
        val overallVarianceStatus = resolveVarianceStatus(
            loggedMinutes = totalMinutes,
            targetMinutes = targetMinutes,
            expectedMinutes = expectedMinutesToDate,
        )
        val remainingTargetTotal = (targetMinutes - totalMinutes).coerceAtLeast(0)
        val requiredDailyCatchUpMinutes = if (remainingTargetTotal == 0) {
            0
        } else {
            val divisor = (remainingDaysInRange + if (offset == 0) 1 else 0).coerceAtLeast(1)
            kotlin.math.ceil(remainingTargetTotal.toDouble() / divisor.toDouble()).toInt()
        }

        val avgDailyMinutes = totalMinutes / elapsedDaysInRange.coerceAtLeast(1)
        val avgSessionMinutes = if (periodLogs.isNotEmpty()) totalMinutes / periodLogs.size else 0
        val avgFocusScore = if (periodLogs.isNotEmpty()) {
            periodLogs.map { it.focusScore }.average().toFloat()
        } else 0f

        val categoryBreakdowns = PlanCategory.entries.map { cat ->
            val catLogs = periodLogs.filter { it.categoryEnum == cat }
            val mins = (catLogs.sumOf { it.durationSeconds } / 60L).toInt()
            CategoryBreakdown(
                category = cat,
                totalMinutes = mins,
                sessionCount = catLogs.size,
                shareFraction = if (totalMinutes > 0) mins.toFloat() / totalMinutes.toFloat() else 0f,
            )
        }

        val (currentStreak, longestStreak) = computeStreaks(logs, todayEpochDay)

        val dailyTimeOfDayBuckets = buildDailyTimeOfDayBuckets(periodLogs, range.startDay)
        val weeklyDayBuckets = buildWeeklyDayBuckets(periodLogs, range.startDay)
        val (monthlyCells, monthlyWeeks) = buildMonthlyMap(
            logs = periodLogs,
            startDay = range.startDay,
            daysCount = range.daysCount,
        )
        val (yearlyMonths, yearlyDays, yearlyStartDow) = if (period == AnalyticsPeriod.YEARLY) {
            buildYearlyMap(
                logs = periodLogs,
                jalaliYear = JalaliCalendar.fromEpochDay(range.startDay).year,
            )
        } else {
            Triple(emptyList(), emptyList(), 0)
        }

        val planProgressList = plans.map { plan ->
            val planPeriodLogs = periodLogs.filter { it.planId == plan.id }
            val planAllLogs = logs.filter { it.planId == plan.id }
            val loggedInPeriod = (planPeriodLogs.sumOf { it.durationSeconds } / 60L).toInt()
            val allTimeMins = (planAllLogs.sumOf { it.durationSeconds } / 60L).toInt()
            val planTargetInPeriod = computePlanTargetForPeriod(plan, period, range.daysCount)
            val planExpectedToDate = if (range.daysCount > 0) {
                ((planTargetInPeriod.toDouble() * elapsedDaysInRange.toDouble()) / range.daysCount.toDouble())
                    .roundToInt()
                    .coerceIn(0, planTargetInPeriod)
            } else 0
            val planPaceVariance = loggedInPeriod - planExpectedToDate
            val planPaceVariancePercent = if (planExpectedToDate > 0) {
                (((loggedInPeriod - planExpectedToDate).toDouble() / planExpectedToDate.toDouble()) * 100.0).roundToInt()
            } else 0
            val planRemaining = (planTargetInPeriod - loggedInPeriod).coerceAtLeast(0)
            val planCatchUpDivisor = (remainingDaysInRange + if (offset == 0) 1 else 0).coerceAtLeast(1)
            val planCatchUp = if (planRemaining == 0) {
                0
            } else {
                kotlin.math.ceil(planRemaining.toDouble() / planCatchUpDivisor.toDouble()).toInt()
            }
            val fraction = if (planTargetInPeriod > 0) {
                (loggedInPeriod.toFloat() / planTargetInPeriod.toFloat()).coerceIn(0f, 1.5f)
            } else 0f
            PlanProgressSummary(
                plan = plan,
                loggedMinutesInPeriod = loggedInPeriod,
                targetMinutesInPeriod = planTargetInPeriod,
                expectedMinutesToDate = planExpectedToDate,
                allTimeMinutes = allTimeMins,
                sessionCount = planPeriodLogs.size,
                completionFraction = fraction,
                remainingMinutes = planRemaining,
                totalVarianceMinutes = loggedInPeriod - planTargetInPeriod,
                paceVarianceMinutes = planPaceVariance,
                paceVariancePercent = planPaceVariancePercent,
                dailyPaceMinutes = loggedInPeriod / elapsedDaysInRange.coerceAtLeast(1),
                requiredDailyCatchUpMinutes = planCatchUp,
                varianceStatus = resolveVarianceStatus(
                    loggedMinutes = loggedInPeriod,
                    targetMinutes = planTargetInPeriod,
                    expectedMinutes = planExpectedToDate,
                ),
            )
        }.sortedBy { it.paceVarianceMinutes } // Most behind / critical gaps appear first

        return PeriodAnalytics(
            period = period,
            offset = offset,
            periodLabel = range.label,
            periodSubLabel = range.subLabel,
            startEpochDay = range.startDay,
            endEpochDay = range.endDay,
            daysCount = range.daysCount,
            elapsedDaysInRange = elapsedDaysInRange,
            remainingDaysInRange = remainingDaysInRange,
            totalSeconds = totalSeconds,
            totalMinutes = totalMinutes,
            targetMinutes = targetMinutes,
            expectedMinutesToDate = expectedMinutesToDate,
            completionFraction = completionFraction,
            varianceMinutes = varianceMinutes,
            paceVarianceMinutes = paceVarianceMinutes,
            paceVariancePercent = paceVariancePercent,
            overallVarianceStatus = overallVarianceStatus,
            requiredDailyCatchUpMinutes = requiredDailyCatchUpMinutes,
            previousPeriodMinutes = prevMinutes,
            deltaPercent = deltaPercent,
            sessionCount = periodLogs.size,
            activeDaysCount = activeDays,
            avgDailyMinutes = avgDailyMinutes,
            avgSessionMinutes = avgSessionMinutes,
            avgFocusScore = avgFocusScore,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            categoryBreakdowns = categoryBreakdowns,
            periodLogs = periodLogs,
            dailyTimeOfDayBuckets = dailyTimeOfDayBuckets,
            weeklyDayBuckets = weeklyDayBuckets,
            monthlyHeatmapCells = monthlyCells,
            monthlyWeeklyBuckets = monthlyWeeks,
            yearlyMonthBuckets = yearlyMonths,
            yearlyStartDayOfWeek = yearlyStartDow,
            yearlyDayCells = yearlyDays,
            planProgressList = planProgressList,
        )
    }

    private fun resolveVarianceStatus(
        loggedMinutes: Int,
        targetMinutes: Int,
        expectedMinutes: Int,
    ): VarianceStatus {
        if (targetMinutes > 0 && loggedMinutes >= targetMinutes) return VarianceStatus.COMPLETED
        if (expectedMinutes <= 0) {
            return if (loggedMinutes > 0) VarianceStatus.AHEAD else VarianceStatus.ON_TRACK
        }
        val ratio = loggedMinutes.toFloat() / expectedMinutes.toFloat()
        return when {
            ratio > 1.05f -> VarianceStatus.AHEAD
            ratio >= 0.85f -> VarianceStatus.ON_TRACK
            ratio >= 0.60f -> VarianceStatus.SLIGHT_DELAY
            else -> VarianceStatus.CRITICAL_GAP
        }
    }

    private data class PeriodRange(
        val startDay: Long,
        val endDay: Long,
        val daysCount: Int,
        val label: String,
        val subLabel: String,
    )

    private fun resolvePeriodRange(
        period: AnalyticsPeriod,
        offset: Int,
        todayEpochDay: Long,
    ): PeriodRange {
        return when (period) {
            AnalyticsPeriod.DAILY -> {
                val targetDay = todayEpochDay + offset
                val pd = JalaliCalendar.fromEpochDay(targetDay)
                val prefix = when (offset) {
                    0 -> "امروز"
                    -1 -> "دیروز"
                    1 -> "فردا"
                    else -> pd.weekdayName
                }
                PeriodRange(
                    startDay = targetDay,
                    endDay = targetDay,
                    daysCount = 1,
                    label = "$prefix، ${pd.formatShort()}",
                    subLabel = pd.formatFull(),
                )
            }

            AnalyticsPeriod.WEEKLY -> {
                val weekStart = JalaliCalendar.startOfWeekEpochDay(todayEpochDay) + (offset * 7L)
                val weekEnd = weekStart + 6L
                val startPd = JalaliCalendar.fromEpochDay(weekStart)
                val endPd = JalaliCalendar.fromEpochDay(weekEnd)
                val label = when (offset) {
                    0 -> "هفته جاری"
                    -1 -> "هفته گذشته"
                    1 -> "هفته آینده"
                    else -> "${startPd.formatShort()} تا ${endPd.formatShort()}"
                }
                PeriodRange(
                    startDay = weekStart,
                    endDay = weekEnd,
                    daysCount = 7,
                    label = label,
                    subLabel = "${startPd.formatShort()} تا ${endPd.formatShort()} ${JalaliCalendar.toPersianDigits(endPd.year)}",
                )
            }

            AnalyticsPeriod.MONTHLY -> {
                val todayPd = JalaliCalendar.fromEpochDay(todayEpochDay)
                val (jy, jm) = JalaliCalendar.shiftJalaliMonth(todayPd.year, todayPd.month, offset)
                val days = JalaliCalendar.daysInJalaliMonth(jy, jm)
                val startDay = JalaliCalendar.toEpochDay(jy, jm, 1)
                val endDay = JalaliCalendar.toEpochDay(jy, jm, days)
                val monthName = JalaliCalendar.monthName(jm)
                PeriodRange(
                    startDay = startDay,
                    endDay = endDay,
                    daysCount = days,
                    label = "$monthName ${JalaliCalendar.toPersianDigits(jy)}",
                    subLabel = "${JalaliCalendar.toPersianDigits(days)} روز تقویمی",
                )
            }

            AnalyticsPeriod.YEARLY -> {
                val todayPd = JalaliCalendar.fromEpochDay(todayEpochDay)
                val jy = todayPd.year + offset
                val lastMonthDays = JalaliCalendar.daysInJalaliMonth(jy, 12)
                val startDay = JalaliCalendar.toEpochDay(jy, 1, 1)
                val endDay = JalaliCalendar.toEpochDay(jy, 12, lastMonthDays)
                val days = (endDay - startDay + 1L).toInt()
                PeriodRange(
                    startDay = startDay,
                    endDay = endDay,
                    daysCount = days,
                    label = "سال ${JalaliCalendar.toPersianDigits(jy)}",
                    subLabel = "فروردین تا اسفند (${JalaliCalendar.toPersianDigits(days)} روز)",
                )
            }
        }
    }

    fun computePlanTargetForPeriod(
        plan: StudyPlanEntity,
        period: AnalyticsPeriod,
        daysCount: Int,
    ): Int {
        val dailyEquivalent = when (plan.periodTypeEnum) {
            PlanPeriodType.DAILY -> {
                val activeDaysPerWeek = plan.scheduledDays.size.coerceIn(1, 7)
                if (period == AnalyticsPeriod.DAILY) {
                    plan.targetMinutes.toDouble()
                } else {
                    plan.targetMinutes.toDouble() * (activeDaysPerWeek / 7.0)
                }
            }
            PlanPeriodType.WEEKLY -> plan.targetMinutes / 7.0
            PlanPeriodType.MONTHLY -> plan.targetMinutes / 30.0
            PlanPeriodType.YEARLY -> plan.targetMinutes / 365.0
        }
        return when (period) {
            AnalyticsPeriod.DAILY -> when (plan.periodTypeEnum) {
                PlanPeriodType.DAILY -> plan.targetMinutes
                else -> dailyEquivalent.roundToInt().coerceAtLeast(1)
            }
            AnalyticsPeriod.WEEKLY -> when (plan.periodTypeEnum) {
                PlanPeriodType.WEEKLY -> plan.targetMinutes
                PlanPeriodType.DAILY -> plan.targetMinutes * plan.scheduledDays.size.coerceIn(1, 7)
                else -> (dailyEquivalent * 7.0).roundToInt().coerceAtLeast(1)
            }
            AnalyticsPeriod.MONTHLY -> when (plan.periodTypeEnum) {
                PlanPeriodType.MONTHLY -> plan.targetMinutes
                else -> (dailyEquivalent * daysCount).roundToInt().coerceAtLeast(1)
            }
            AnalyticsPeriod.YEARLY -> when (plan.periodTypeEnum) {
                PlanPeriodType.YEARLY -> plan.targetMinutes
                else -> (dailyEquivalent * daysCount).roundToInt().coerceAtLeast(1)
            }
        }
    }

    private fun computePeriodTargetMinutes(
        period: AnalyticsPeriod,
        daysCount: Int,
        plans: List<StudyPlanEntity>,
        dailyGoalMinutes: Int,
    ): Int {
        if (plans.isEmpty()) {
            return dailyGoalMinutes * daysCount
        }
        val plansSum = plans.sumOf { computePlanTargetForPeriod(it, period, daysCount) }
        return if (plansSum > 0) plansSum else dailyGoalMinutes * daysCount
    }

    private fun buildDailyTimeOfDayBuckets(
        logs: List<ActivityLogEntity>,
        dayEpoch: Long,
    ): List<StackedBarBucket> {
        val labels = listOf("بامداد\n۰-۴", "صبح\n۴-۸", "نیمروز\n۸-۱۲", "ظهر\n۱۲-۱۶", "عصر\n۱۶-۲۰", "شب\n۲۰-۲۴")
        val academic = IntArray(6)
        val work = IntArray(6)
        val personal = IntArray(6)
        for (log in logs) {
            val minuteOfDay = JalaliCalendar.minuteOfDayFromMillis(log.startTimeMillis)
            val bucket = (minuteOfDay / 240).coerceIn(0, 5)
            val mins = (log.durationSeconds / 60L).toInt()
            when (log.categoryEnum) {
                PlanCategory.ACADEMIC -> academic[bucket] += mins
                PlanCategory.WORK -> work[bucket] += mins
                PlanCategory.PERSONAL -> personal[bucket] += mins
            }
        }
        return labels.mapIndexed { idx, label ->
            StackedBarBucket(
                label = label,
                epochDayStart = dayEpoch,
                academicMinutes = academic[idx],
                workMinutes = work[idx],
                personalMinutes = personal[idx],
            )
        }
    }

    private fun buildWeeklyDayBuckets(
        logs: List<ActivityLogEntity>,
        weekStartDay: Long,
    ): List<StackedBarBucket> {
        val byDay = logs.groupBy { it.epochDay }
        return (0..6).map { offset ->
            val day = weekStartDay + offset
            val dayLogs = byDay[day].orEmpty()
            StackedBarBucket(
                label = JalaliCalendar.WEEKDAY_NAMES[offset],
                epochDayStart = day,
                academicMinutes = (dayLogs.filter { it.categoryEnum == PlanCategory.ACADEMIC }
                    .sumOf { it.durationSeconds } / 60L).toInt(),
                workMinutes = (dayLogs.filter { it.categoryEnum == PlanCategory.WORK }
                    .sumOf { it.durationSeconds } / 60L).toInt(),
                personalMinutes = (dayLogs.filter { it.categoryEnum == PlanCategory.PERSONAL }
                    .sumOf { it.durationSeconds } / 60L).toInt(),
            )
        }
    }

    private fun buildMonthlyMap(
        logs: List<ActivityLogEntity>,
        startDay: Long,
        daysCount: Int,
    ): Pair<List<MonthlyHeatmapCell>, List<StackedBarBucket>> {
        val byDay = logs.groupBy { it.epochDay }
        val rawTotals = (0 until daysCount).map { d ->
            val day = startDay + d
            val dayLogs = byDay[day].orEmpty()
            (dayLogs.sumOf { it.durationSeconds } / 60L).toInt()
        }
        val maxDayMins = (rawTotals.maxOrNull() ?: 0).coerceAtLeast(60)

        val cells = (0 until daysCount).map { idx ->
            val day = startDay + idx
            val dayLogs = byDay[day].orEmpty()
            val ac = (dayLogs.filter { it.categoryEnum == PlanCategory.ACADEMIC }.sumOf { it.durationSeconds } / 60L).toInt()
            val wk = (dayLogs.filter { it.categoryEnum == PlanCategory.WORK }.sumOf { it.durationSeconds } / 60L).toInt()
            val pr = (dayLogs.filter { it.categoryEnum == PlanCategory.PERSONAL }.sumOf { it.durationSeconds } / 60L).toInt()
            val total = ac + wk + pr
            MonthlyHeatmapCell(
                dayOfMonth = idx + 1,
                epochDay = day,
                dayOfWeek = JalaliCalendar.dayOfWeekFromEpochDay(day),
                totalMinutes = total,
                academicMinutes = ac,
                workMinutes = wk,
                personalMinutes = pr,
                intensityLevel = intensityForMinutes(total, maxDayMins),
            )
        }

        val weekCount = ((daysCount + 6) / 7).coerceAtLeast(4)
        val weeklyBuckets = (0 until weekCount).map { w ->
            val wStart = w * 7
            val wEnd = ((w + 1) * 7 - 1).coerceAtMost(daysCount - 1)
            val slice = if (wStart <= wEnd) cells.subList(wStart, wEnd + 1) else emptyList()
            StackedBarBucket(
                label = "هفته ${JalaliCalendar.toPersianDigits(w + 1)}",
                epochDayStart = startDay + wStart,
                academicMinutes = slice.sumOf { it.academicMinutes },
                workMinutes = slice.sumOf { it.workMinutes },
                personalMinutes = slice.sumOf { it.personalMinutes },
            )
        }
        return cells to weeklyBuckets
    }

    private fun buildYearlyMap(
        logs: List<ActivityLogEntity>,
        jalaliYear: Int,
    ): Triple<List<StackedBarBucket>, List<YearlyDayCell>, Int> {
        val byDay = logs.groupBy { it.epochDay }
        val monthBuckets = (1..12).map { jm ->
            val daysInMonth = JalaliCalendar.daysInJalaliMonth(jalaliYear, jm)
            val mStart = JalaliCalendar.toEpochDay(jalaliYear, jm, 1)
            val mEnd = mStart + daysInMonth - 1
            val mLogs = logs.filter { it.epochDay in mStart..mEnd }
            StackedBarBucket(
                label = JalaliCalendar.monthName(jm),
                epochDayStart = mStart,
                academicMinutes = (mLogs.filter { it.categoryEnum == PlanCategory.ACADEMIC }.sumOf { it.durationSeconds } / 60L).toInt(),
                workMinutes = (mLogs.filter { it.categoryEnum == PlanCategory.WORK }.sumOf { it.durationSeconds } / 60L).toInt(),
                personalMinutes = (mLogs.filter { it.categoryEnum == PlanCategory.PERSONAL }.sumOf { it.durationSeconds } / 60L).toInt(),
            )
        }

        val yearStart = JalaliCalendar.toEpochDay(jalaliYear, 1, 1)
        val yearEnd = JalaliCalendar.toEpochDay(jalaliYear, 12, JalaliCalendar.daysInJalaliMonth(jalaliYear, 12))
        val dayMinutes = (yearStart..yearEnd).map { d ->
            d to ((byDay[d].orEmpty().sumOf { it.durationSeconds } / 60L).toInt())
        }
        val maxDayMins = (dayMinutes.maxOfOrNull { it.second } ?: 0).coerceAtLeast(60)
        val dayCells = dayMinutes.map { (d, mins) ->
            YearlyDayCell(
                epochDay = d,
                totalMinutes = mins,
                intensityLevel = intensityForMinutes(mins, maxDayMins),
            )
        }
        val startDow = JalaliCalendar.dayOfWeekFromEpochDay(yearStart)
        return Triple(monthBuckets, dayCells, startDow)
    }

    private fun intensityForMinutes(minutes: Int, referenceMax: Int): Int {
        if (minutes <= 0) return 0
        val ratio = minutes.toFloat() / referenceMax.toFloat().coerceAtLeast(60f)
        return when {
            ratio < 0.25f -> 1
            ratio < 0.50f -> 2
            ratio < 0.80f -> 3
            else -> 4
        }
    }

    private fun computeStreaks(logs: List<ActivityLogEntity>, todayEpochDay: Long): Pair<Int, Int> {
        val activeDays = logs.filter { it.durationSeconds > 0L }
            .map { it.epochDay }
            .distinct()
            .sorted()
        if (activeDays.isEmpty()) return 0 to 0

        var longest = 1
        var running = 1
        for (i in 1 until activeDays.size) {
            if (activeDays[i] == activeDays[i - 1] + 1L) {
                running++
                if (running > longest) longest = running
            } else {
                running = 1
            }
        }

        val daySet = activeDays.toHashSet()
        var anchor = when {
            daySet.contains(todayEpochDay) -> todayEpochDay
            daySet.contains(todayEpochDay - 1L) -> todayEpochDay - 1L
            else -> return 0 to longest
        }
        var current = 0
        while (daySet.contains(anchor)) {
            current++
            anchor--
        }
        return current to longest
    }
}
