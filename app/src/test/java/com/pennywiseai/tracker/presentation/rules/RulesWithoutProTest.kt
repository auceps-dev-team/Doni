package com.pennywiseai.tracker.presentation.rules

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.domain.model.rule.TransactionRule
import com.pennywiseai.tracker.domain.repository.RuleRepository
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

/** Rule R6 (T03): Doni has no Pro, so rules are no longer capped at three. */
@OptIn(ExperimentalCoroutinesApi::class)
class RulesWithoutProTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Ignore("en attente : T03")
    @Test
    fun `a fourth rule can be created without Pro`() = runTest {
        val threeRules = List(3) { TransactionRule(name = "Rule $it", conditions = emptyList(), actions = emptyList()) }
        val repository = mockk<RuleRepository>(relaxed = true) { every { getAllRules() } returns flowOf(threeRules) }
        val viewModel = RulesViewModel(
            context = mockk(relaxed = true),
            ruleRepository = repository,
            initializeRuleTemplatesUseCase = mockk(relaxed = true),
            applyRulesToPastTransactionsUseCase = mockk(relaxed = true),
            accountBalanceRepository = mockk(relaxed = true),
            ignoredAccountsStore = mockk(relaxed = true),
            mascotMoments = mockk(relaxed = true),
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
        )
        // The gate is a WhileSubscribed state that starts at true: only a collector makes it compute.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.canCreateMoreRules.collect {} }

        assertTrue(viewModel.canCreateMoreRules.value)
    }
}
