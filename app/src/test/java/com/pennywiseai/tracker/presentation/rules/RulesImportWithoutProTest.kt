package com.pennywiseai.tracker.presentation.rules

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.rules.RuleSharingCodec
import com.pennywiseai.tracker.domain.model.rule.ActionType
import com.pennywiseai.tracker.domain.model.rule.ConditionOperator
import com.pennywiseai.tracker.domain.model.rule.RuleAction
import com.pennywiseai.tracker.domain.model.rule.RuleCondition
import com.pennywiseai.tracker.domain.model.rule.TransactionField
import com.pennywiseai.tracker.domain.model.rule.TransactionRule
import com.pennywiseai.tracker.domain.repository.RuleRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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

/**
 * T03 (#10): the free tier capped rules at three, and an import stopped at the cap
 * so it could not get around it. Doni is free for everyone: an import adds every
 * rule the user doesn't have yet, however many there already are.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RulesImportWithoutProTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun rule(name: String) = TransactionRule(
        name = name,
        conditions = listOf(RuleCondition(field = TransactionField.MERCHANT, operator = ConditionOperator.CONTAINS, value = name)),
        actions = listOf(RuleAction(field = TransactionField.CATEGORY, actionType = ActionType.SET, value = "Food & Dining")),
    )

    @Ignore("en attente : T03")
    @Test
    fun `an import past three rules adds every new rule`() = runTest {
        val uri = mockk<Uri>()
        val file = RuleSharingCodec.encode(listOf(rule("Shop D"), rule("Shop E")))
        val resolver = mockk<ContentResolver>(relaxed = true) { every { openInputStream(uri) } returns file.byteInputStream() }
        val context = mockk<Context>(relaxed = true) { every { contentResolver } returns resolver }
        val repository = mockk<RuleRepository>(relaxed = true) {
            every { getAllRules() } returns flowOf(listOf(rule("Shop A"), rule("Shop B"), rule("Shop C")))
        }
        val inserted = slot<List<TransactionRule>>()
        coEvery { repository.insertRules(capture(inserted)) } returns Unit
        // The free tier as it stood: no Pro. The code commit drops this with the gate.
        val notPro = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) }
        val viewModel = RulesViewModel(
            context, repository, mockk(relaxed = true), mockk(relaxed = true),
            mockk(relaxed = true), mockk(relaxed = true), mockk(relaxed = true), notPro,
        )

        viewModel.importRules(uri)
        // The file is read off the main thread: the result message says the import is over.
        viewModel.sharingMessage.first { it != null }

        assertEquals(listOf("Shop D", "Shop E"), inserted.captured.map { it.name })
    }
}
