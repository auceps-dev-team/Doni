package com.pennywiseai.tracker.presentation.goals

import androidx.lifecycle.SavedStateHandle
import com.pennywiseai.tracker.data.database.entity.GoalEntity
import com.pennywiseai.tracker.data.repository.GoalRepository
import com.pennywiseai.tracker.data.repository.GoalRules
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

/**
 * T03 (#10): the free tier allowed one active goal. Creating a second one, or
 * repeating a goal for next year, opened the upgrade sheet instead. Doni is free
 * for everyone: both go ahead whatever the number of active goals.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GoalCreationWithoutProTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    // One goal already active: the free tier's whole allowance. A cap brought
    // back on the number of goals would stop both creations below.
    private val today = LocalDate.of(2026, 12, 11)
    private val activeGoal = GoalRules.progress(
        GoalEntity(
            id = GOAL_ID, name = "Goal", targetAmount = BigDecimal("1200"), currency = "INR",
            dueDate = today.plusMonths(6), createdAt = today.atStartOfDay(),
        ),
        emptyList(),
        today,
    )
    private val repository = mockk<GoalRepository>(relaxed = true) {
        every { observeGoals(any()) } returns flowOf(listOf(activeGoal))
        every { observeActiveGoals(any()) } returns flowOf(listOf(activeGoal))
        coEvery { repeatForNextYear(GOAL_ID) } returns NEXT_YEAR_GOAL_ID
    }

    @Test
    fun `a new goal opens with a goal already active`() {
        var opened = 0
        val viewModel = GoalsViewModel(repository)

        viewModel.createOnOpenOnce(onCreate = { opened++ })

        assertEquals(1, opened)
    }

    @Test
    fun `a goal repeats for next year with a goal already active`() {
        var created: Long? = null
        val viewModel = GoalDetailViewModel(
            repository, mockk(relaxed = true), mockk(relaxed = true), mockk(relaxed = true),
            SavedStateHandle(mapOf("goalId" to GOAL_ID)),
        )

        viewModel.repeatForNextYear(onCreated = { created = it })

        assertEquals(NEXT_YEAR_GOAL_ID, created)
    }

    private companion object {
        const val GOAL_ID = 7L
        const val NEXT_YEAR_GOAL_ID = 8L
    }
}
