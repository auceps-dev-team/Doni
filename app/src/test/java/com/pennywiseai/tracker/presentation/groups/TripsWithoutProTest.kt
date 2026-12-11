package com.pennywiseai.tracker.presentation.groups

import androidx.lifecycle.SavedStateHandle
import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.database.entity.TransactionGroupEntity
import com.pennywiseai.tracker.data.repository.TransactionGroupRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import java.time.LocalDate

/**
 * Rule R6 (T03): Doni has no Pro, so any user can start a trip and move its dates.
 * The switch in the trip dialog is checked in ComptesWithoutProTest: it only lives on screen.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TripsWithoutProTest {
    private val repository = mockk<TransactionGroupRepository>(relaxed = true)

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun gate() = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) }

    /** The group screen, opened on [group]: it loads the group before any edit. */
    private fun detailOf(group: TransactionGroupEntity): TransactionGroupDetailViewModel {
        coEvery { repository.getGroupById(group.id) } returns group
        every { repository.getTransactionsForGroup(group.id) } returns flowOf(emptyList())
        return TransactionGroupDetailViewModel(repository, gate(), SavedStateHandle(mapOf("groupId" to group.id)))
    }

    @Ignore("en attente : T03")
    @Test
    fun `a trip can be started without Pro`() = runTest {
        val viewModel = TransactionGroupsViewModel(repository = repository, entitlementGate = gate())

        viewModel.createGroup("Trip", note = null, trip = TripDraft(enabled = true, start = LocalDate.of(2026, 12, 1)))

        // A trip is a group created with a start date.
        coVerify { repository.createGroup("Trip", null, isNull(inverse = true), any()) }
    }

    @Ignore("en attente : T03")
    @Test
    fun `a group can become a trip without Pro`() = runTest {
        val group = TransactionGroupEntity(id = 9, name = "Weekend")
        val viewModel = detailOf(group)

        viewModel.updateGroupName("Weekend", note = null, trip = TripDraft.of(group).copy(enabled = true, start = LocalDate.of(2026, 12, 1)))

        coVerify { repository.updateGroup(match { it.tripStart?.toLocalDate() == LocalDate.of(2026, 12, 1) }) }
    }

    @Ignore("en attente : T03")
    @Test
    fun `a trip's dates can be moved without Pro`() = runTest {
        val start = LocalDate.of(2026, 12, 1)
        val trip = TransactionGroupEntity(id = 9, name = "Trip", tripStart = start.atStartOfDay(), tripEnd = start.plusDays(6).atStartOfDay())
        val viewModel = detailOf(trip)

        // As the dialog does: the draft starts from the stored trip, then its end moves.
        viewModel.updateGroupName("Trip", note = null, trip = TripDraft.of(trip).copy(end = LocalDate.of(2026, 12, 10)))

        coVerify { repository.updateGroup(match { it.tripEnd?.toLocalDate() == LocalDate.of(2026, 12, 10) }) }
    }
}
