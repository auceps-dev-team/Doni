package com.pennywiseai.tracker.presentation.goals

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.database.dao.GoalDao
import com.pennywiseai.tracker.data.database.entity.GoalEntity
import com.pennywiseai.tracker.data.repository.GoalRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Rule R6 (T03): Doni has no Pro, so a second active goal can be started. The real
 * [GoalRepository] counts the active goals, over a mocked DAO, so the test runs the
 * actual limit rather than a stub of it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GoalsWithoutProTest {
    private val goalDao = mockk<GoalDao>(relaxed = true)
    private val repository = GoalRepository(goalDao, mockk(relaxed = true), mockk())

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `a second goal can be started without Pro`() = runTest {
        val today = LocalDate.now()
        val activeGoal = GoalEntity(
            id = 1, name = "Trip", targetAmount = BigDecimal("1000"), currency = "INR",
            dueDate = today.plusMonths(6), createdAt = today.minusMonths(1).atStartOfDay()
        )
        every { goalDao.observeGoals() } returns flowOf(listOf(activeGoal))
        every { goalDao.observeEffectiveContributions() } returns flowOf(emptyList())
        val viewModel = GoalsViewModel(
            goalRepository = repository,
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
        )

        var outcome = "none"
        viewModel.requestCreate(onAllowed = { outcome = "allowed" }, onBlocked = { outcome = "blocked" })

        assertEquals("allowed", outcome)
    }
}
