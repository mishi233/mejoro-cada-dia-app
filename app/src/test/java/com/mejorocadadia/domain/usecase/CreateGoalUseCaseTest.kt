package com.mejorocadadia.domain.usecase

import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.domain.repository.GoalRepository
import com.mejorocadadia.domain.usecase.goal.CreateGoalUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * Tests unitarios para CreateGoalUseCase.
 */
class CreateGoalUseCaseTest {

    private lateinit var repository: GoalRepository
    private lateinit var useCase: CreateGoalUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = CreateGoalUseCase(repository)
    }

    @Test
    fun `createDailyGoal should create goal with correct type`() = runTest {
        // Given
        val goalSlot = slot<Goal>()
        coEvery { repository.createGoal(capture(goalSlot)) } returns Unit

        // When
        val result = useCase.createDailyGoal(
            title = "Test Goal",
            description = "Test Description",
            priority = Priority.HIGH
        )

        // Then
        assertEquals(GoalType.DAILY, result.type)
        assertEquals("Test Goal", result.title)
        assertEquals("Test Description", result.description)
        assertEquals(Priority.HIGH, result.priority)
        assertFalse(result.confirmed)
        assertTrue(result.expectedFulfilled)
        
        coVerify { repository.createGoal(any()) }
    }

    @Test
    fun `createDailyGoal should set endDate to end of year by default`() = runTest {
        // Given
        coEvery { repository.createGoal(any()) } returns Unit

        // When
        val result = useCase.createDailyGoal(title = "Test Goal")

        // Then
        assertNotNull(result.endDate)
        assertEquals(12, result.endDate?.monthValue)
        assertEquals(31, result.endDate?.dayOfMonth)
    }

    @Test
    fun `createAnnualGoal should create goal with ANNUAL type`() = runTest {
        // Given
        coEvery { repository.createGoal(any()) } returns Unit
        val targetDate = LocalDate.of(2024, 12, 31)

        // When
        val result = useCase.createAnnualGoal(
            title = "Annual Goal",
            targetDate = targetDate
        )

        // Then
        assertEquals(GoalType.ANNUAL, result.type)
        assertEquals("Annual Goal", result.title)
        assertEquals(targetDate, result.targetDate)
    }

    @Test
    fun `createDailyGoal should generate unique UUID`() = runTest {
        // Given
        coEvery { repository.createGoal(any()) } returns Unit

        // When
        val goal1 = useCase.createDailyGoal(title = "Goal 1")
        val goal2 = useCase.createDailyGoal(title = "Goal 2")

        // Then
        assertNotEquals(goal1.id, goal2.id)
    }
}

