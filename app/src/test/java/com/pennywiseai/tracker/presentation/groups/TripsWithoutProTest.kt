package com.pennywiseai.tracker.presentation.groups

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.repository.TransactionGroupRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import java.time.LocalDate

/** Rule R6 (T03): Doni has no Pro, so any user can start a trip. */
@OptIn(ExperimentalCoroutinesApi::class)
class TripsWithoutProTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `a trip can be started without Pro`() = runTest {
        val repository = mockk<TransactionGroupRepository>(relaxed = true)
        val viewModel = TransactionGroupsViewModel(
            repository = repository,
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
        )

        viewModel.createGroup("Trip", note = null, trip = TripDraft(enabled = true, start = LocalDate.of(2026, 12, 1)))

        // A trip is a group created with a start date.
        coVerify { repository.createGroup("Trip", null, isNull(inverse = true), any()) }
    }
}
