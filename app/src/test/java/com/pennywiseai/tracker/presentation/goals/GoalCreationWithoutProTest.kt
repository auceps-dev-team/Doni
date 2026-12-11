package com.pennywiseai.tracker.presentation.goals

import androidx.lifecycle.SavedStateHandle
import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.repository.GoalRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): the free tier allowed one active goal. Creating a second one, or
 * repeating a goal for next year, opened the upgrade sheet instead. Doni is free
 * for everyone: both go ahead whatever the number of active goals.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GoalCreationWithoutProTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    // The free tier as it stood, with its one active goal already used. The code
    // commit drops the quota and this gate together.
    private val repository = mockk<GoalRepository>(relaxed = true) {
        coEvery { canCreateGoal(false, any()) } returns false
        coEvery { repeatForNextYear(GOAL_ID) } returns NEXT_YEAR_GOAL_ID
    }
    private val notPro = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) }

    @Ignore("en attente : T03")
    @Test
    fun `a new goal opens with a goal already active`() {
        var opened = 0
        var blocked = 0
        val viewModel = GoalsViewModel(repository, notPro)

        viewModel.createOnOpenOnce(onAllowed = { opened++ }, onBlocked = { blocked++ })

        assertEquals(1, opened)
        assertEquals(0, blocked)
    }

    @Ignore("en attente : T03")
    @Test
    fun `a goal repeats for next year with a goal already active`() {
        var created: Long? = null
        var blocked = 0
        val viewModel = GoalDetailViewModel(
            repository, mockk(relaxed = true), notPro, mockk(relaxed = true), mockk(relaxed = true),
            SavedStateHandle(mapOf("goalId" to GOAL_ID)),
        )

        viewModel.repeatForNextYear(onCreated = { created = it }, onBlocked = { blocked++ })

        assertEquals(NEXT_YEAR_GOAL_ID, created)
        assertEquals(0, blocked)
    }

    private companion object {
        const val GOAL_ID = 7L
        const val NEXT_YEAR_GOAL_ID = 8L
    }
}
