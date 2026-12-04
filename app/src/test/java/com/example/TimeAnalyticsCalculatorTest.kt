package com.example

import com.example.data.local.ActivityLogEntity
import com.example.data.local.PlanCategory
import com.example.data.local.PlanPeriodType
import com.example.data.local.StudyPlanEntity
import com.example.util.AnalyticsPeriod
import com.example.util.JalaliCalendar
import com.example.util.TimeAnalyticsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeAnalyticsCalculatorTest {

    @Test
    fun jalaliCalendar_roundTrip_isAccurate() {
        val epochDay = JalaliCalendar.gregorianToEpochDay(2026, 12, 2)
        val pd = JalaliCalendar.fromEpochDay(epochDay)
        assertEquals(1405, pd.year)
        assertEquals(9, pd.month)
        assertEquals(11, pd.day)
        assertEquals(4, pd.dayOfWeek) // Chaharshanbeh (Wed)
        assertEquals(epochDay, JalaliCalendar.toEpochDay(pd.year, pd.month, pd.day))
    }

    @Test
    fun jalaliCalendar_leapYearAndMonthDays_areAccurate() {
        assertTrue(JalaliCalendar.isJalaliLeapYear(1403))
        assertEquals(30, JalaliCalendar.daysInJalaliMonth(1403, 12))
        assertEquals(29, JalaliCalendar.daysInJalaliMonth(1405, 12))
        assertEquals(31, JalaliCalendar.daysInJalaliMonth(1405, 1))
        assertEquals(30, JalaliCalendar.daysInJalaliMonth(1405, 7))
    }

    @Test
    fun analyticsCalculator_computesWeeklyMonthlyYearlyCorrectly() {
        val today = JalaliCalendar.toEpochDay(1405, 9, 11)
        val weekStart = JalaliCalendar.startOfWeekEpochDay(today)

        val studyPlan = StudyPlanEntity(
            id = 1L,
            title = "الگوریتم",
            category = PlanCategory.ACADEMIC.name,
            periodType = PlanPeriodType.DAILY.name,
            targetMinutes = 120,
            scheduledDaysCsv = "0,1,2,3,4",
        )
        val workPlan = StudyPlanEntity(
            id = 2L,
            title = "توسعه پروژه",
            category = PlanCategory.WORK.name,
            periodType = PlanPeriodType.WEEKLY.name,
            targetMinutes = 600,
        )

        val logs = listOf(
            ActivityLogEntity(
                id = 1L,
                planId = 1L,
                title = "الگوریتم",
                category = PlanCategory.ACADEMIC.name,
                epochDay = today,
                startTimeMillis = 1700000000000L,
                endTimeMillis = 1700005400000L,
                durationSeconds = 5400L, // 90 min
            ),
            ActivityLogEntity(
                id = 2L,
                planId = 2L,
                title = "توسعه پروژه",
                category = PlanCategory.WORK.name,
                epochDay = weekStart,
                startTimeMillis = 1700010000000L,
                endTimeMillis = 1700017200000L,
                durationSeconds = 7200L, // 120 min
            ),
        )

        val weekly = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.WEEKLY,
            offset = 0,
            todayEpochDay = today,
            plans = listOf(studyPlan, workPlan),
            logs = logs,
            dailyGoalMinutes = 240,
        )
        assertEquals(210, weekly.totalMinutes)
        assertEquals(7, weekly.weeklyDayBuckets.size)
        assertEquals(2, weekly.activeDaysCount)

        val monthly = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.MONTHLY,
            offset = 0,
            todayEpochDay = today,
            plans = listOf(studyPlan, workPlan),
            logs = logs,
            dailyGoalMinutes = 240,
        )
        assertEquals(30, monthly.monthlyHeatmapCells.size)
        assertEquals(210, monthly.totalMinutes)

        val yearly = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.YEARLY,
            offset = 0,
            todayEpochDay = today,
            plans = listOf(studyPlan, workPlan),
            logs = logs,
            dailyGoalMinutes = 240,
        )
        assertEquals(12, yearly.yearlyMonthBuckets.size)
        assertEquals(365, yearly.yearlyDayCells.size)
        assertEquals(210, yearly.totalMinutes)
    }

    @Test
    fun subMinuteSession_updatesStreakAndTotalSeconds() {
        val today = JalaliCalendar.toEpochDay(1405, 9, 11)
        val log = ActivityLogEntity(
            id = 10L,
            title = "مرور سریع",
            category = PlanCategory.ACADEMIC.name,
            epochDay = today,
            startTimeMillis = 1700000000000L,
            endTimeMillis = 1700000045000L,
            durationSeconds = 45L,
        )
        val daily = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.DAILY,
            offset = 0,
            todayEpochDay = today,
            plans = emptyList(),
            logs = listOf(log),
            dailyGoalMinutes = 120,
        )
        assertEquals(45L, daily.totalSeconds)
        assertEquals(1, daily.currentStreakDays)
        assertEquals(1, daily.activeDaysCount)
    }

    @Test
    fun goalVariance_computesPaceExpectedVarianceAndStatus() {
        val today = JalaliCalendar.toEpochDay(1405, 9, 9) // 3rd day of week (Sat=7, Sun=8, Mon=9)
        val planBehind = StudyPlanEntity(
            id = 1L,
            title = "ریاضی",
            category = PlanCategory.ACADEMIC.name,
            periodType = PlanPeriodType.WEEKLY.name,
            targetMinutes = 700, // 100/day -> expected by day 3 = 300 mins
        )
        val planAhead = StudyPlanEntity(
            id = 2L,
            title = "کدنویسی",
            category = PlanCategory.WORK.name,
            periodType = PlanPeriodType.WEEKLY.name,
            targetMinutes = 350, // 50/day -> expected by day 3 = 150 mins
        )
        val logs = listOf(
            ActivityLogEntity(
                id = 1L,
                planId = 1L,
                title = "ریاضی",
                category = PlanCategory.ACADEMIC.name,
                epochDay = today,
                startTimeMillis = 1700000000000L,
                endTimeMillis = 1700003600000L,
                durationSeconds = 3600L, // 60 mins -> pace variance = 60 - 300 = -240 (CRITICAL_GAP)
            ),
            ActivityLogEntity(
                id = 2L,
                planId = 2L,
                title = "کدنویسی",
                category = PlanCategory.WORK.name,
                epochDay = today,
                startTimeMillis = 1700004000000L,
                endTimeMillis = 1700016000000L,
                durationSeconds = 12000L, // 200 mins -> pace variance = 200 - 150 = +50 (AHEAD)
            ),
        )

        val weekly = TimeAnalyticsCalculator.calculate(
            period = AnalyticsPeriod.WEEKLY,
            offset = 0,
            todayEpochDay = today,
            plans = listOf(planBehind, planAhead),
            logs = logs,
            dailyGoalMinutes = 150,
        )

        assertEquals(3, weekly.elapsedDaysInRange)
        assertEquals(4, weekly.remainingDaysInRange)

        val mathSummary = weekly.planProgressList.first { it.plan.id == 1L }
        assertEquals(300, mathSummary.expectedMinutesToDate)
        assertEquals(-240, mathSummary.paceVarianceMinutes)
        assertEquals(com.example.util.VarianceStatus.CRITICAL_GAP, mathSummary.varianceStatus)

        val codeSummary = weekly.planProgressList.first { it.plan.id == 2L }
        assertEquals(150, codeSummary.expectedMinutesToDate)
        assertEquals(50, codeSummary.paceVarianceMinutes)
        assertEquals(com.example.util.VarianceStatus.AHEAD, codeSummary.varianceStatus)

        // Most behind goal is sorted first
        assertEquals(1L, weekly.planProgressList.first().plan.id)

        assertEquals("۰۰:۰۱:۰۵", JalaliCalendar.formatPrecisionClock(65L))
        assertEquals("−۴ ساعت", JalaliCalendar.formatSignedMinutesFa(-240))
    }
}
