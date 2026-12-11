package com.pennywiseai.tracker.presentation.accounts

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.data.database.PennyWiseDatabase
import com.pennywiseai.tracker.data.database.entity.AccountBalanceEntity
import com.pennywiseai.tracker.data.database.withTransaction
import com.pennywiseai.tracker.data.preferences.UserPreferencesRepository
import com.pennywiseai.tracker.data.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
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
import java.math.BigDecimal
import java.time.LocalDateTime

/** Rule R6 (T03): Doni has no Pro, so any user can merge two accounts. */
@OptIn(ExperimentalCoroutinesApi::class)
class AccountMergeWithoutProTest {
    private val database = mockk<PennyWiseDatabase>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // The merge runs inside one Room transaction; run its block directly.
        mockkStatic("com.pennywiseai.tracker.data.database.RoomCompatKt")
        coEvery { database.withTransaction(any<suspend () -> Any?>()) } coAnswers {
            secondArg<suspend () -> Any?>().invoke()
        }
    }

    @After
    fun tearDown() {
        unmockkStatic("com.pennywiseai.tracker.data.database.RoomCompatKt")
        Dispatchers.resetMain()
    }

    @Ignore("en attente : T03")
    @Test
    fun `two accounts can be merged without Pro`() = runTest {
        val transactions = mockk<TransactionRepository>(relaxed = true)
        // init seeds the add form from the base currency; an empty flow would throw there.
        val preferences = mockk<UserPreferencesRepository>(relaxed = true) { every { baseCurrency } returns flowOf("INR") }
        val viewModel = ManageAccountsViewModel(
            context = mockk(relaxed = true),
            accountBalanceRepository = mockk(relaxed = true),
            cardRepository = mockk(relaxed = true),
            transactionRepository = transactions,
            database = database,
            userPreferencesRepository = preferences,
            entitlementGate = mockk<EntitlementGate> { every { isProEntitled } returns MutableStateFlow(false) },
            ignoredAccountsStore = mockk(relaxed = true),
            cardBillsLoader = mockk(relaxed = true),
        )
        val now = LocalDateTime.now()

        viewModel.mergeAccounts(
            source = AccountBalanceEntity(bankName = "Test Bank", accountLast4 = "1111", balance = BigDecimal.ZERO, timestamp = now),
            target = AccountBalanceEntity(bankName = "Test Bank", accountLast4 = "2222", balance = BigDecimal.ZERO, timestamp = now),
        )

        coVerify { transactions.mergeAccountTransactions("Test Bank", "1111", "Test Bank", "2222") }
    }
}
