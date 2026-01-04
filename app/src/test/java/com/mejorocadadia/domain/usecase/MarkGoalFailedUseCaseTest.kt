package com.mejorocadadia.domain.usecase

import com.mejorocadadia.domain.repository.DailyRecordRepository
import com.mejorocadadia.domain.usecase.record.MarkGoalFailedUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * Tests unitarios para MarkGoalFailedUseCase.
 * 
 * Esta es la operación más importante de la app:
 * marcar una meta como incumplida.
 */
class MarkGoalFailedUseCaseTest {

    private lateinit var repository: DailyRecordRepository
    private lateinit var useCase: MarkGoalFailedUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = MarkGoalFailedUseCase(repository)
    }

    @Test
    fun `invoke should call repository markAsFailed with today's date`() = runTest {
        // Given
        val goalId = "test-goal-id"
        coEvery { repository.markAsFailed(goalId, any()) } returns true

        // When
        val result = useCase(goalId)

        // Then
        assertTrue(result)
        coVerify { repository.markAsFailed(goalId, LocalDate.now()) }
    }

    @Test
    fun `forDate should call repository markAsFailed with specific date`() = runTest {
        // Given
        val goalId = "test-goal-id"
        val specificDate = LocalDate.of(2024, 6, 15)
        coEvery { repository.markAsFailed(goalId, specificDate) } returns true

        // When
        val result = useCase.forDate(goalId, specificDate)

        // Then
        assertTrue(result)
        coVerify { repository.markAsFailed(goalId, specificDate) }
    }

    @Test
    fun `invoke should return false when record already exists (idempotent)`() = runTest {
        // Given
        val goalId = "test-goal-id"
        coEvery { repository.markAsFailed(goalId, any()) } returns false

        // When
        val result = useCase(goalId)

        // Then
        assertFalse(result)
    }
}

