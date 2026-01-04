package com.mejorocadadia.domain.usecase.record

import com.mejorocadadia.domain.repository.DailyRecordRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Caso de uso para marcar una meta como incumplida.
 * 
 * Esta es la operación principal de la app y del widget.
 * La operación es idempotente: marcar dos veces como fallida no crea duplicados.
 */
class MarkGoalFailedUseCase @Inject constructor(
    private val dailyRecordRepository: DailyRecordRepository
) {
    /**
     * Marca una meta como incumplida para hoy.
     * 
     * @return true si se creó un nuevo registro, false si ya existía
     */
    suspend operator fun invoke(goalId: String): Boolean {
        return dailyRecordRepository.markAsFailed(goalId, LocalDate.now())
    }

    /**
     * Marca una meta como incumplida para una fecha específica.
     * 
     * @return true si se creó un nuevo registro, false si ya existía
     */
    suspend fun forDate(goalId: String, date: LocalDate): Boolean {
        return dailyRecordRepository.markAsFailed(goalId, date)
    }
}

