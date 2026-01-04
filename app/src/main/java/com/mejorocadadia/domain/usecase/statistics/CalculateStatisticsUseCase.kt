package com.mejorocadadia.domain.usecase.statistics

import com.mejorocadadia.domain.models.*
import com.mejorocadadia.domain.repository.DailyRecordRepository
import com.mejorocadadia.domain.repository.GoalRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Caso de uso para calcular estadísticas.
 * 
 * Todos los cálculos se hacen on-the-fly, no se almacenan resultados.
 */
class CalculateStatisticsUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val dailyRecordRepository: DailyRecordRepository
) {
    /**
     * Calcula las estadísticas completas del año.
     */
    suspend fun calculateYearStatistics(year: Int = LocalDate.now().year): YearStatistics {
        val startOfYear = LocalDate.of(year, 1, 1)
        val endOfYear = LocalDate.of(year, 12, 31)
        val today = LocalDate.now()
        val effectiveEndDate = if (today.year == year && today.isBefore(endOfYear)) today else endOfYear
        
        val goals = goalRepository.getActiveDailyGoals().first()
        val annualGoals = goalRepository.getActiveAnnualGoals().first()
        
        // Calcular estadísticas por meta
        val goalStatistics = goals.map { goal ->
            calculateGoalStatistics(goal, startOfYear, effectiveEndDate)
        }
        
        // Calcular totales
        val totalExpectedDays = goals.sumOf { goal ->
            calculateActiveDays(goal, startOfYear, effectiveEndDate)
        }
        val totalFailures = dailyRecordRepository.countTotalFailures(startOfYear, effectiveEndDate)
        val totalFulfillmentPercentage = if (totalExpectedDays > 0) {
            (1.0 - totalFailures.toDouble() / totalExpectedDays) * 100
        } else 100.0
        
        // Calcular streaks globales (días sin ningún fallo en ninguna meta)
        val (currentStreak, bestStreak) = calculateGlobalStreaks(goals, startOfYear, effectiveEndDate)
        
        // Calcular heatmap
        val heatmapData = calculateHeatmap(goals, startOfYear, effectiveEndDate)
        
        // Calcular comparación mensual
        val monthlyComparison = calculateMonthlyComparison(goals, year, effectiveEndDate)
        
        // Obtener metas más incumplidas
        val mostFailedGoalIds = dailyRecordRepository.getMostFailedGoalIds(startOfYear, effectiveEndDate)
        val mostFailedGoals = mostFailedGoalIds.mapNotNull { (goalId, count) ->
            goals.find { it.id == goalId }?.let { goal ->
                GoalFailure(goal, count)
            }
        }
        
        // Estado de metas anuales
        val annualGoalsStatus = annualGoals.map { goal ->
            AnnualGoalStatus(goal, goal.state)
        }
        
        return YearStatistics(
            year = year,
            totalFulfillmentPercentage = totalFulfillmentPercentage,
            totalExpectedDays = totalExpectedDays,
            totalFailures = totalFailures,
            goalStatistics = goalStatistics,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            heatmapData = heatmapData,
            monthlyComparison = monthlyComparison,
            mostFailedGoals = mostFailedGoals,
            annualGoalsStatus = annualGoalsStatus
        )
    }

    /**
     * Calcula estadísticas para una meta específica.
     */
    suspend fun calculateGoalStatistics(
        goal: Goal,
        startDate: LocalDate,
        endDate: LocalDate
    ): GoalStatistics {
        val activeDays = calculateActiveDays(goal, startDate, endDate)
        val failures = dailyRecordRepository.countFailuresForGoal(goal.id, startDate, endDate)
        val fulfillmentPercentage = if (activeDays > 0) {
            (1.0 - failures.toDouble() / activeDays) * 100
        } else 100.0
        
        val (currentStreak, bestStreak) = calculateStreaksForGoal(goal, startDate, endDate)
        
        return GoalStatistics(
            goal = goal,
            fulfillmentPercentage = fulfillmentPercentage,
            totalDays = activeDays,
            failures = failures,
            currentStreak = currentStreak,
            bestStreak = bestStreak
        )
    }

    /**
     * Calcula los días activos de una meta en un rango.
     */
    private fun calculateActiveDays(goal: Goal, startDate: LocalDate, endDate: LocalDate): Int {
        val effectiveStart = maxOf(goal.startDate, startDate)
        val effectiveEnd = minOf(goal.endDate ?: endDate, endDate)
        
        return if (effectiveStart.isAfter(effectiveEnd)) 0
        else ChronoUnit.DAYS.between(effectiveStart, effectiveEnd).toInt() + 1
    }

    /**
     * Calcula los streaks para una meta específica.
     * 
     * Algoritmo:
     * 1. Obtener todas las fechas de fallo ordenadas descendentemente
     * 2. Caminar desde hoy hacia atrás contando días consecutivos sin fallo
     * 3. Encontrar la racha más larga en todo el período
     */
    private suspend fun calculateStreaksForGoal(
        goal: Goal,
        startDate: LocalDate,
        endDate: LocalDate
    ): Pair<Int, Int> {
        val failureDates = dailyRecordRepository.getFailureDatesForGoal(goal.id, startDate, endDate)
            .toSet()
        
        val today = LocalDate.now()
        var currentStreak = 0
        var date = today
        
        // Calcular racha actual (desde hoy hacia atrás)
        while (!date.isBefore(startDate) && !date.isBefore(goal.startDate)) {
            if (goal.endDate != null && date.isAfter(goal.endDate)) {
                date = date.minusDays(1)
                continue
            }
            
            if (date !in failureDates) {
                currentStreak++
                date = date.minusDays(1)
            } else {
                break
            }
        }
        
        // Calcular mejor racha
        var bestStreak = 0
        var tempStreak = 0
        val effectiveEnd = minOf(goal.endDate ?: endDate, endDate)
        date = maxOf(goal.startDate, startDate)
        
        while (!date.isAfter(effectiveEnd)) {
            if (date !in failureDates) {
                tempStreak++
                bestStreak = maxOf(bestStreak, tempStreak)
            } else {
                tempStreak = 0
            }
            date = date.plusDays(1)
        }
        
        return Pair(currentStreak, bestStreak)
    }

    /**
     * Calcula los streaks globales (días sin ningún fallo).
     */
    private suspend fun calculateGlobalStreaks(
        goals: List<Goal>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Pair<Int, Int> {
        if (goals.isEmpty()) return Pair(0, 0)
        
        val failureCountsByDate = dailyRecordRepository.getFailureCountsByDate(startDate, endDate)
        val today = LocalDate.now()
        
        // Racha actual
        var currentStreak = 0
        var date = today
        while (!date.isBefore(startDate)) {
            val failuresOnDate = failureCountsByDate[date] ?: 0
            if (failuresOnDate == 0) {
                currentStreak++
                date = date.minusDays(1)
            } else {
                break
            }
        }
        
        // Mejor racha
        var bestStreak = 0
        var tempStreak = 0
        date = startDate
        while (!date.isAfter(endDate)) {
            val failuresOnDate = failureCountsByDate[date] ?: 0
            if (failuresOnDate == 0) {
                tempStreak++
                bestStreak = maxOf(bestStreak, tempStreak)
            } else {
                tempStreak = 0
            }
            date = date.plusDays(1)
        }
        
        return Pair(currentStreak, bestStreak)
    }

    /**
     * Calcula los datos del heatmap.
     */
    private suspend fun calculateHeatmap(
        goals: List<Goal>,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<HeatmapDay> {
        val failureCountsByDate = dailyRecordRepository.getFailureCountsByDate(startDate, endDate)
        val result = mutableListOf<HeatmapDay>()
        
        var date = startDate
        while (!date.isAfter(endDate)) {
            val activeGoalsForDate = goals.count { goal -> goal.isActiveOn(date) }
            val failedGoals = failureCountsByDate[date] ?: 0
            val fulfillmentPercentage = if (activeGoalsForDate > 0) {
                (1.0 - failedGoals.toDouble() / activeGoalsForDate) * 100
            } else 100.0
            
            result.add(
                HeatmapDay(
                    date = date,
                    totalGoals = activeGoalsForDate,
                    failedGoals = failedGoals,
                    fulfillmentPercentage = fulfillmentPercentage
                )
            )
            
            date = date.plusDays(1)
        }
        
        return result
    }

    /**
     * Calcula la comparación mensual.
     */
    private suspend fun calculateMonthlyComparison(
        goals: List<Goal>,
        year: Int,
        effectiveEndDate: LocalDate
    ): List<MonthlyStats> {
        val result = mutableListOf<MonthlyStats>()
        
        for (month in 1..12) {
            val yearMonth = YearMonth.of(year, month)
            val monthStart = yearMonth.atDay(1)
            val monthEnd = yearMonth.atEndOfMonth()
            
            if (monthStart.isAfter(effectiveEndDate)) break
            
            val actualEnd = minOf(monthEnd, effectiveEndDate)
            
            val totalDays = goals.sumOf { goal ->
                calculateActiveDays(goal, monthStart, actualEnd)
            }
            val failures = dailyRecordRepository.countTotalFailures(monthStart, actualEnd)
            val fulfillmentPercentage = if (totalDays > 0) {
                (1.0 - failures.toDouble() / totalDays) * 100
            } else 100.0
            
            result.add(
                MonthlyStats(
                    month = yearMonth,
                    fulfillmentPercentage = fulfillmentPercentage,
                    totalDays = totalDays,
                    failures = failures
                )
            )
        }
        
        return result
    }
}

