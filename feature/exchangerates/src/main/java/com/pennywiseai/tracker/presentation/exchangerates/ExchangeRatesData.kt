package com.pennywiseai.tracker.presentation.exchangerates

import java.math.BigDecimal

/** What the exchange-rates screen needs from the app's data layer. Implemented in `di/`. */
interface ExchangeRatesData {
    /** Every currency the user has transactions in, plus the base and display currencies. */
    suspend fun getUserCurrencies(): List<String>
    suspend fun getActiveRates(currencies: List<String>): List<ExchangeRateSnapshot>
    suspend fun setCustomRate(fromCurrency: String, toCurrency: String, rate: BigDecimal)
}

/** One pair as the screen shows it: `1 fromCurrency = rate toCurrency`, [rate] null while none is set. */
data class ExchangeRateSnapshot(
    val fromCurrency: String,
    val toCurrency: String,
    val rate: BigDecimal?
)
