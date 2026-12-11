package com.pennywiseai.tracker.presentation.statement

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.preferences.BillingPreferences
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

/** Rule R6 (T03): Doni has no Pro, so statements are no longer limited to one import a month. */
@OptIn(ExperimentalCoroutinesApi::class)
class StatementImportWithoutProTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `a second statement can be imported in the same month without Pro`() = runTest {
        val importedJustNow = mockk<BillingPreferences>(relaxed = true) {
            every { lastStatementImportAt } returns flowOf(System.currentTimeMillis())
        }
        val viewModel = ImportStatementViewModel(
            importStatementUseCase = mockk(relaxed = true),
            preferences = importedJustNow,
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
            appContext = mockk(relaxed = true),
            mascotMoments = mockk(relaxed = true),
        )
        // The gate is a WhileSubscribed state that starts at true: only a collector makes it compute.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.canImportThisMonth.collect {} }

        assertTrue(viewModel.canImportThisMonth.value)
    }
}
