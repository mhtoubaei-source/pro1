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
}
