package com.pennywiseai.tracker.presentation.exchangerates

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pennywiseai.feature.exchangerates.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

data class ExchangeRatesUiState(
    val rates: List<ExchangeRateSnapshot> = emptyList(),
    val isLoading: Boolean = true,
    @StringRes val error: Int? = null
)

@HiltViewModel
class ExchangeRatesViewModel @Inject constructor(
    private val exchangeRatesData: ExchangeRatesData
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExchangeRatesUiState())
    val uiState: StateFlow<ExchangeRatesUiState> = _uiState.asStateFlow()

    init {
        loadRates()
    }

    fun loadRates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val currencies = exchangeRatesData.getUserCurrencies()
                val rates = withMissingPairs(currencies, exchangeRatesData.getActiveRates(currencies))
                _uiState.update { it.copy(rates = rates, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = R.string.exchange_rates_error_load)
                }
            }
        }
    }

    fun setCustomRate(fromCurrency: String, toCurrency: String, rate: BigDecimal) {
        viewModelScope.launch {
            try {
                exchangeRatesData.setCustomRate(fromCurrency, toCurrency, rate)
                loadRates()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = R.string.exchange_rates_error_set_custom) }
            }
        }
    }
}

/**
 * The stored [rates], plus a rate-less row for each pair of [currencies] that has
 * none, sorted by pair. Nothing fetches a rate any more (T02): without these rows,
 * a missing rate could not be entered at all.
 */
internal fun withMissingPairs(
    currencies: List<String>,
    rates: List<ExchangeRateSnapshot>
): List<ExchangeRateSnapshot> {
    val stored = rates.mapTo(HashSet()) { it.fromCurrency to it.toCurrency }
    val distinct = currencies.distinct()
    val missing = distinct.flatMap { from ->
        distinct.filter { to -> to != from && (from to to) !in stored }
            .map { to -> ExchangeRateSnapshot(from, to, rate = null) }
    }
    return (rates + missing).sortedWith(compareBy({ it.fromCurrency }, { it.toCurrency }))
}
