package com.pennywiseai.tracker.presentation.statement

import android.net.Uri
import com.pennywiseai.parser.core.ParsedTransaction
import com.pennywiseai.parser.core.TransactionType
import com.pennywiseai.tracker.data.statement.ImportStatementUseCase
import com.pennywiseai.tracker.data.statement.StatementImportPlan
import com.pennywiseai.tracker.data.statement.StatementImportResult
import com.pennywiseai.tracker.data.statement.StatementPlanRow
import com.pennywiseai.tracker.data.statement.StatementRowDecision
import com.pennywiseai.tracker.widget.WidgetRefresher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

/** Rule R6 (T03): Doni has no Pro, so statements are no longer limited to one import a month. */
@OptIn(ExperimentalCoroutinesApi::class)
class StatementImportWithoutProTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(WidgetRefresher)
        every { WidgetRefresher.refreshTransactionWidgets(any()) } just runs
    }

    @After
    fun tearDown() {
        unmockkObject(WidgetRefresher)
        Dispatchers.resetMain()
    }

    @Test
    fun `a second statement can be imported in the same month without Pro`() = runTest {
        val parsed = listOf(
            ParsedTransaction(
                amount = BigDecimal("100.00"),
                type = TransactionType.EXPENSE,
                merchant = "Shop A",
                reference = "REF001",
                accountLast4 = "1234",
                balance = null,
                smsBody = "Test statement row",
                sender = "TESTBANK",
                timestamp = 1_700_000_000_000L,
                bankName = "Test Bank",
                currency = "INR",
            ),
        )
        val plan = StatementImportPlan(
            listOf(StatementPlanRow(parsed.single(), StatementRowDecision.Insert(mockk(relaxed = true)))),
        )
        val success = StatementImportResult.Success(
            imported = 1,
            skippedDuplicates = 0,
            skippedByReference = 0,
            skippedByAmountDate = 0,
            skippedByHash = 0,
            totalParsed = 1,
        )
        val useCase = mockk<ImportStatementUseCase> {
            coEvery { readPdf(any(), any()) } returns ImportStatementUseCase.PdfRead.Parsed(parsed)
            coEvery { resolveAccount(parsed) } returns null
            coEvery { preview(parsed) } returns plan
            coEvery { commit(parsed, setOf(0)) } returns success
            coEvery { balanceCheck(parsed, null) } returns null
        }
        val viewModel = ImportStatementViewModel(
            importStatementUseCase = useCase,
            appContext = mockk(relaxed = true),
            mascotMoments = mockk(relaxed = true),
        )

        viewModel.importStatement(mockk<Uri>())
        assertTrue(viewModel.uiState.value is ImportStatementUiState.Preview)
        viewModel.confirmImport()
        assertTrue(viewModel.uiState.value is ImportStatementUiState.Success)

        viewModel.resetState()
        viewModel.importStatement(mockk<Uri>())
        assertTrue(viewModel.uiState.value is ImportStatementUiState.Preview)
        viewModel.confirmImport()
        assertTrue(viewModel.uiState.value is ImportStatementUiState.Success)

        coVerify(exactly = 2) { useCase.commit(parsed, setOf(0)) }
    }
}
