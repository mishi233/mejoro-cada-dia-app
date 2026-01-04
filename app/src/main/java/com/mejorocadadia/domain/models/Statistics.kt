package com.mejorocadadia.domain.models

import java.time.LocalDate
import java.time.YearMonth

/**
 * Estadísticas generales del año.
 */
data class YearStatistics(
    val year: Int,
    val totalFulfillmentPercentage: Double,
    val totalExpectedDays: Int,
    val totalFailures: Int,
    val goalStatistics: List<GoalStatistics>,
    val currentStreak: Int,
    val bestStreak: Int,
    val heatmapData: List<HeatmapDay>,
    val monthlyComparison: List<MonthlyStats>,
    val mostFailedGoals: List<GoalFailure>,
    val annualGoalsStatus: List<AnnualGoalStatus>
)

/**
 * Estadísticas de una meta específica.
 */
data class GoalStatistics(
    val goal: Goal,
    val fulfillmentPercentage: Double,
    val totalDays: Int,
    val failures: Int,
    val currentStreak: Int,
    val bestStreak: Int
)

/**
 * Datos para un día del heatmap.
 */
data class HeatmapDay(
    val date: LocalDate,
    val totalGoals: Int,
    val failedGoals: Int,
    val fulfillmentPercentage: Double
) {
    /**
     * Intensidad del color (0.0 a 1.0).
     * 1.0 = todo cumplido, 0.0 = todo incumplido.
     */
    val intensity: Double get() = fulfillmentPercentage / 100.0
}

/**
 * Estadísticas mensuales para comparación.
 */
data class MonthlyStats(
    val month: YearMonth,
    val fulfillmentPercentage: Double,
    val totalDays: Int,
    val failures: Int
)

/**
 * Meta con su conteo de fallos (para ranking de más incumplidas).
 */
data class GoalFailure(
    val goal: Goal,
    val failureCount: Int
)

/**
 * Estado final de una meta anual.
 */
data class AnnualGoalStatus(
    val goal: Goal,
    val state: AnnualGoalState
)

/**
 * Datos para exportación.
 */
data class ExportData(
    val year: Int,
    val generatedAt: String,
    val statistics: YearStatistics,
    val dailyRecords: List<ExportDailyRecord>
)

data class ExportDailyRecord(
    val date: String,
    val goalTitle: String,
    val fulfilled: Boolean
)

