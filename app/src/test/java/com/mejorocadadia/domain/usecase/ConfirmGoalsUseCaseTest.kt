package com.mejorocadadia.domain.usecase

import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.domain.repository.ConfirmationRepository
import com.mejorocadadia.domain.repository.GoalRepository
import com.mejorocadadia.domain.usecase.confirmation.ConfirmGoalsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Tests unitarios para ConfirmGoalsUseCase.
 */
class ConfirmGoalsUseCaseTest {

    private lateinit var goalRepository: GoalRepository
    private lateinit var confirmationRepository: ConfirmationRepository
    private lateinit var useCase: ConfirmGoalsUseCase

    private val testGoal = Goal(
        id = "test-id",
        title = "Test Goal",
        description = null,
        type = GoalType.DAILY,
        startDate = LocalDate.now(),
        endDate = LocalDate.of(2024, 12, 31),
        priority = Priority.MEDIUM,
        expectedFulfilled = true,
        confirmed = false,
        state = AnnualGoalState.PENDING,
        targetDate = null,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    @Before
    fun setup() {
        goalRepository = mockk()
        confirmationRepository = mockk()
        useCase = ConfirmGoalsUseCase(goalRepository, confirmationRepository)
    }

    @Test
    fun `invoke should create confirmation log and confirm goals`() = runTest {
        // Given
        coEvery { goalRepository.getUnconfirmedGoals() } returns flowOf(listOf(testGoal))
        coEvery { confirmationRepository.createConfirmationLog(any()) } returns Unit
        coEvery { goalRepository.confirmAllGoals() } returns Unit

        // When
        val result = useCase()

        // Then
        assertNotNull(result)
        assertEquals(1, result.goals.size)
        assertEquals(testGoal.id, result.goals[0].id)
        
        coVerify { confirmationRepository.createConfirmationLog(any()) }
        coVerify { goalRepository.confirmAllGoals() }
    }

    @Test(expected = IllegalStateException::class)
    fun `invoke should throw when no unconfirmed goals`() = runTest {
        // Given
        coEvery { goalRepository.getUnconfirmedGoals() } returns flowOf(emptyList())

        // When
        useCase()

        // Then - expects exception
    }

    @Test
    fun `hasUnconfirmedGoals should return true when goals exist`() = runTest {
        // Given
        coEvery { goalRepository.countUnconfirmedGoals() } returns flowOf(5)

        // When
        val result = useCase.hasUnconfirmedGoals()

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasUnconfirmedGoals should return false when no goals`() = runTest {
        // Given
        coEvery { goalRepository.countUnconfirmedGoals() } returns flowOf(0)

        // When
        val result = useCase.hasUnconfirmedGoals()

        // Then
        assertFalse(result)
    }
}

