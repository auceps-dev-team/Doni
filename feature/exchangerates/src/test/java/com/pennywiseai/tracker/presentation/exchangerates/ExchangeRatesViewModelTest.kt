package com.pennywiseai.tracker.presentation.exchangerates

import com.pennywiseai.feature.exchangerates.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeRatesViewModelTest {

    private class FakeData : ExchangeRatesData {
        val calls = mutableListOf<String>()
        var currencies = listOf("INR", "USD")
        var rates = listOf<ExchangeRateSnapshot>()
        var fail: String? = null

        private fun call(name: String) {
            calls += name
            if (fail == name) throw IllegalStateException(name)
        }

        override suspend fun getUserCurrencies() = currencies.also { call("getUserCurrencies") }
        override suspend fun getActiveRates(currencies: List<String>) = rates.also { call("getActiveRates$currencies") }
        override suspend fun setCustomRate(fromCurrency: String, toCurrency: String, rate: BigDecimal) =
            call("set $fromCurrency $toCurrency $rate")
    }

    private val data = FakeData().apply {
        rates = listOf(
            ExchangeRateSnapshot("INR", "USD", BigDecimal("0.012")),
            ExchangeRateSnapshot("USD", "INR", BigDecimal("83.25"))
        )
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `init loads currencies then rates`() {
        val state = ExchangeRatesViewModel(data).uiState.value

        assertEquals(listOf("getUserCurrencies", "getActiveRates[INR, USD]"), data.calls)
        assertEquals(data.rates, state.rates)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `a pair without a stored rate is listed without one, so it can be set`() {
        data.currencies = listOf("XOF", "EUR", "INR")
        data.rates = listOf(ExchangeRateSnapshot("EUR", "XOF", BigDecimal("655.957")))

        val rates = ExchangeRatesViewModel(data).uiState.value.rates

        assertEquals(
            listOf(
                ExchangeRateSnapshot("EUR", "INR", null),
                ExchangeRateSnapshot("EUR", "XOF", BigDecimal("655.957")),
                ExchangeRateSnapshot("INR", "EUR", null),
                ExchangeRateSnapshot("INR", "XOF", null),
                ExchangeRateSnapshot("XOF", "EUR", null),
                ExchangeRateSnapshot("XOF", "INR", null)
            ),
            rates
        )
    }

    @Test
    fun `a single currency has no pair to set`() {
        assertEquals(emptyList<ExchangeRateSnapshot>(), withMissingPairs(listOf("XOF", "XOF"), emptyList()))
    }

    @Test
    fun `load failure sets the load error`() {
        data.fail = "getUserCurrencies"
        val state = ExchangeRatesViewModel(data).uiState.value
        assertFalse(state.isLoading)
        assertEquals(R.string.exchange_rates_error_load, state.error)
    }

    @Test
    fun `set custom rate writes then reloads`() {
        val vm = ExchangeRatesViewModel(data)
        data.calls.clear()
        vm.setCustomRate("USD", "INR", BigDecimal("84.000000"))
        assertEquals(listOf("set USD INR 84.000000", "getUserCurrencies", "getActiveRates[INR, USD]"), data.calls)
    }

    @Test
    fun `set custom rate failure sets its error and skips reload`() {
        val vm = ExchangeRatesViewModel(data)
        data.calls.clear()
        data.fail = "set USD INR 84"
        vm.setCustomRate("USD", "INR", BigDecimal("84"))
        assertEquals(listOf("set USD INR 84"), data.calls)
        assertEquals(R.string.exchange_rates_error_set_custom, vm.uiState.value.error)
    }
}
