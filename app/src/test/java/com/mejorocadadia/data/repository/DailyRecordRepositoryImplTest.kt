package com.mejorocadadia.data.repository

import com.mejorocadadia.data.dao.DailyRecordDao
import com.mejorocadadia.data.db.entities.DailyRecordEntity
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
 * Tests unitarios para DailyRecordRepositoryImpl.
 */
class DailyRecordRepositoryImplTest {

    private lateinit var dao: DailyRecordDao
    private lateinit var repository: DailyRecordRepositoryImpl

    @Before
    fun setup() {
        dao = mockk()
        repository = DailyRecordRepositoryImpl(dao)
    }

    @Test
    fun `markAsFailed should create record when not exists`() = runTest {
        // Given
        val goalId = "test-goal"
        val date = LocalDate.of(2024, 6, 15)
        val recordSlot = slot<DailyRecordEntity>()
        
        coEvery { dao.insertRecord(capture(recordSlot)) } returns 1L

        // When
        val result = repository.markAsFailed(goalId, date)

        // Then
        assertTrue(result)
        assertEquals(goalId, recordSlot.captured.goalId)
        assertEquals("2024-06-15", recordSlot.captured.date)
        assertFalse(recordSlot.captured.fulfilled)
        
        coVerify { dao.insertRecord(any()) }
    }

    @Test
    fun `markAsFailed should return false when record exists (idempotent)`() = runTest {
        // Given
        val goalId = "test-goal"
        val date = LocalDate.of(2024, 6, 15)
        
        // -1 indicates INSERT IGNORE didn't insert (record exists)
        coEvery { dao.insertRecord(any()) } returns -1L

        // When
        val result = repository.markAsFailed(goalId, date)

        // Then
        assertFalse(result)
    }

    @Test
    fun `markAsFulfilled should delete record`() = runTest {
        // Given
        val goalId = "test-goal"
        val date = LocalDate.of(2024, 6, 15)
        
        coEvery { dao.deleteRecord(goalId, "2024-06-15") } returns Unit

        // When
        repository.markAsFulfilled(goalId, date)

        // Then
        coVerify { dao.deleteRecord(goalId, "2024-06-15") }
    }

    @Test
    fun `isFulfilled should return true when no record exists`() = runTest {
        // Given
        val goalId = "test-goal"
        val date = LocalDate.of(2024, 6, 15)
        
        coEvery { dao.getRecord(goalId, "2024-06-15") } returns null

        // When
        val result = repository.isFulfilled(goalId, date)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isFulfilled should return false when record exists`() = runTest {
        // Given
        val goalId = "test-goal"
        val date = LocalDate.of(2024, 6, 15)
        val existingRecord = DailyRecordEntity(
            id = "record-id",
            goalId = goalId,
            date = "2024-06-15",
            fulfilled = false,
            createdAt = "2024-06-15T10:00:00"
        )
        
        coEvery { dao.getRecord(goalId, "2024-06-15") } returns existingRecord

        // When
        val result = repository.isFulfilled(goalId, date)

        // Then
        assertFalse(result)
    }
}

