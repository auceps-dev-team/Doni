package com.pennywiseai.tracker.di

import com.pennywiseai.tracker.data.currency.CurrencyConversionService
import com.pennywiseai.tracker.data.database.entity.ExchangeRateEntity
import com.pennywiseai.tracker.data.preferences.CurrencyPreferences
import com.pennywiseai.tracker.data.repository.TransactionRepository
import com.pennywiseai.tracker.presentation.exchangerates.ExchangeRateSnapshot
import com.pennywiseai.tracker.presentation.exchangerates.ExchangeRatesData
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.math.BigDecimal
import javax.inject.Inject

class AppExchangeRatesData @Inject constructor(
    private val currencyConversionService: CurrencyConversionService,
    private val transactionRepository: TransactionRepository,
    private val currencyPreferences: CurrencyPreferences
) : ExchangeRatesData {

    // The base and display currencies count too: budget limits are stored in the
    // base one and unified mode converts into the display one, with or without a
    // transaction in them.
    override suspend fun getUserCurrencies(): List<String> {
        val inTransactions = transactionRepository.getAllCurrencies().first()
        val base = currencyPreferences.baseCurrency.first()
        val display = currencyPreferences.displayCurrency.first()
        return (inTransactions + base + display).distinct()
    }

    override suspend fun getActiveRates(currencies: List<String>): List<ExchangeRateSnapshot> =
        currencyConversionService.getActiveRates(currencies).map { it.toSnapshot() }

    override suspend fun setCustomRate(fromCurrency: String, toCurrency: String, rate: BigDecimal) =
        currencyConversionService.setCustomRate(fromCurrency, toCurrency, rate)
}

internal fun ExchangeRateEntity.toSnapshot() = ExchangeRateSnapshot(
    fromCurrency = fromCurrency,
    toCurrency = toCurrency,
    rate = rate
)

@Module
@InstallIn(SingletonComponent::class)
abstract class ExchangeRatesModule {

    @Binds
    abstract fun bindExchangeRatesData(impl: AppExchangeRatesData): ExchangeRatesData
}
