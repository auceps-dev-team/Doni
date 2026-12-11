package com.pennywiseai.tracker.presentation.analytics

import androidx.lifecycle.SavedStateHandle
import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.preferences.UserPreferencesRepository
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
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

/** Rule R6 (T03): Doni has no Pro, so tag and day of week are groupings like the others. */
@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsWithoutProTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `the tag and day of week groupings work without Pro`() = runTest {
        val preferences = mockk<UserPreferencesRepository>(relaxed = true) {
            // init reads the base currency once; an empty flow would throw there.
            every { baseCurrency } returns flowOf("INR")
            every { getAnalyticsGroupBy() } returns flowOf("TAG")
        }
        val viewModel = AnalyticsViewModel(
            context = mockk(relaxed = true),
            transactionRepository = mockk(relaxed = true),
            userPreferencesRepository = preferences,
            currencyConversionService = mockk(relaxed = true),
            accountBalanceRepository = mockk(relaxed = true),
            profileRepository = mockk(relaxed = true),
            categoryRepository = mockk(relaxed = true),
            tagRepository = mockk(relaxed = true),
            ignoredAccountsStore = mockk(relaxed = true),
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
            savedStateHandle = SavedStateHandle(),
        )

        // A stored tag grouping shows as stored, and picking day of week is saved.
        assertEquals(AnalyticsGroupBy.TAG, viewModel.groupBy.value)
        viewModel.setGroupBy(AnalyticsGroupBy.DAY_OF_WEEK)
        coVerify { preferences.saveAnalyticsGroupBy("DAY_OF_WEEK") }
    }
}
