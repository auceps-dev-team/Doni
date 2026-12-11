package com.pennywiseai.tracker.presentation.recurring

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.database.entity.RecurringTransactionEntity
import com.pennywiseai.tracker.data.repository.RecurringTransactionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

/** Rule R6 (T03): Doni has no Pro, so recurring templates are no longer capped at one. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecurringWithoutProTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `a second recurring template can be added without Pro`() = runTest {
        val repository = mockk<RecurringTransactionRepository>(relaxed = true) {
            every { getAll() } returns flowOf(listOf(RecurringTransactionEntity(id = 1, merchantName = "Rent")))
        }
        val viewModel = RecurringTransactionsViewModel(
            repository = repository,
            categoryRepository = mockk(relaxed = true),
            userPreferencesRepository = mockk(relaxed = true),
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
        )
        // The gate is a WhileSubscribed state that starts at true: only a collector makes it compute.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.canAddMore.collect {} }

        assertTrue(viewModel.canAddMore.value)
    }
}
