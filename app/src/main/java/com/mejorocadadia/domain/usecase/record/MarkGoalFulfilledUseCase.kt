package com.mejorocadadia.domain.usecase.record

import com.mejorocadadia.domain.repository.DailyRecordRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Caso de uso para revertir un incumplimiento (marcar como cumplida).
 * 
 * Esta operación solo está disponible desde la app, no desde el widget.
 * Se usa cuando el usuario marcó incorrectamente una meta como fallida.
 */
class MarkGoalFulfilledUseCase @Inject constructor(
    private val dailyRecordRepository: DailyRecordRepository
) {
    /**
     * Revierte el incumplimiento de hoy para una meta.
     */
    suspend operator fun invoke(goalId: String) {
        dailyRecordRepository.markAsFulfilled(goalId, LocalDate.now())
    }

    /**
     * Revierte el incumplimiento para una fecha específica.
     */
    suspend fun forDate(goalId: String, date: LocalDate) {
        dailyRecordRepository.markAsFulfilled(goalId, date)
    }
}

