package com.pennywiseai.tracker.data.currency

import com.pennywiseai.shared.domain.money.MinorUnits
import com.pennywiseai.tracker.data.database.dao.ExchangeRateDao
import com.pennywiseai.tracker.data.database.entity.ExchangeRateEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Converts between currencies with the rates stored on the device: the ones the user
 * enters on the Exchange Rates screen, and any a restored backup brought. Doni fetches
 * no rate (T02, rule R1), so a pair nobody entered has none, and a stored rate never
 * goes stale: nothing would replace it.
 */
@Singleton
class CurrencyConversionService @Inject constructor(
    private val exchangeRateDao: ExchangeRateDao
) {
    // Cache rates for performance. ConcurrentHashMap so concurrent coroutine
    // readers/writers cannot corrupt the map (AUD-03); lastCacheUpdate is
    // @Volatile so a stale read only ever causes an extra database read.
    private val rateCache = ConcurrentHashMap<String, BigDecimal>()
    @Volatile private var lastCacheUpdate: LocalDateTime = LocalDateTime.MIN

    /**
     * Convert amount from one currency to another. Falls back to the
     * UNCONVERTED amount when the pair has no rate — only acceptable for
     * single-value display next to an explicit currency label.
     * Aggregations must use [convertAmountOrNull] and skip instead: summing a
     * face-value foreign amount into another currency's total is never right
     * (#670, hard constraint 2).
     */
    suspend fun convertAmount(
        amount: BigDecimal,
        fromCurrency: String,
        toCurrency: String
    ): BigDecimal {
        return convertAmountOrNull(amount, fromCurrency, toCurrency) ?: amount
    }

    /**
     * Like [convertAmount], but returns null when the pair has no rate: callers
     * should leave the value out rather than misstate it.
     */
    suspend fun convertAmountOrNull(
        amount: BigDecimal,
        fromCurrency: String,
        toCurrency: String
    ): BigDecimal? {
        if (fromCurrency.equals(toCurrency, ignoreCase = true)) {
            return amount
        }

        val rate = getExchangeRate(fromCurrency, toCurrency) ?: return null
        return amount.multiply(rate).setScale(MinorUnits.digits(toCurrency), RoundingMode.HALF_UP)
    }

    /**
     * The stored rate from [fromCurrency] to [toCurrency], whatever its expiry date:
     * the expiry belonged to the online refresh that T02 removed. Null when no rate
     * was ever entered or restored for the pair.
     */
    suspend fun getExchangeRate(fromCurrency: String, toCurrency: String): BigDecimal? {
        val cacheKey = "${fromCurrency.uppercase()}_${toCurrency.uppercase()}"
        if (isCacheValid()) {
            rateCache[cacheKey]?.let { return it }
        }
        return exchangeRateDao.getExchangeRateIgnoringExpiry(fromCurrency, toCurrency)
            ?.rate
            ?.also { updateCache(cacheKey, it) }
    }

    /**
     * Update cache with new rate. rateCache is a ConcurrentHashMap and
     * lastCacheUpdate is @Volatile, so this is safe from concurrent callers.
     */
    private fun updateCache(key: String, rate: BigDecimal) {
        rateCache[key] = rate
        lastCacheUpdate = LocalDateTime.now()
    }

    /**
     * Check if cache is still valid (less than 1 hour old). A restored backup writes
     * its rates to the database without going through this class: the hour bounds
     * how long the cache can miss them. Reads the @Volatile timestamp directly
     * (AUD-03).
     */
    private fun isCacheValid(): Boolean {
        return lastCacheUpdate.isAfter(LocalDateTime.now().minusHours(1))
    }

    /**
     * Set the user's exchange rate for a currency pair. It replaces any stored one
     * and is kept without expiry.
     */
    suspend fun setCustomRate(fromCurrency: String, toCurrency: String, rate: BigDecimal) {
        val farFutureExpiry = LocalDateTime.now().plusYears(100)
        val entity = ExchangeRateEntity(
            fromCurrency = fromCurrency,
            toCurrency = toCurrency,
            rate = rate,
            provider = "Custom",
            updatedAt = LocalDateTime.now(),
            updatedAtUnix = System.currentTimeMillis() / 1000,
            expiresAt = farFutureExpiry,
            expiresAtUnix = farFutureExpiry.atZone(ZoneId.systemDefault()).toEpochSecond(),
            isCustomRate = true
        )

        // Check if existing row exists to preserve its ID for REPLACE
        val existing = exchangeRateDao.getExchangeRateIgnoringExpiry(fromCurrency, toCurrency)
        val entityToInsert = if (existing != null) entity.copy(id = existing.id) else entity
        exchangeRateDao.insertExchangeRate(entityToInsert)

        val cacheKey = "${fromCurrency.uppercase()}_${toCurrency.uppercase()}"
        updateCache(cacheKey, rate)
    }

    /**
     * Get all active exchange rates relevant to the user's currencies.
     */
    suspend fun getActiveRates(userCurrencies: List<String>): List<ExchangeRateEntity> {
        return exchangeRateDao.getRatesForCurrencies(userCurrencies)
    }

    /**
     * Get a Flow of all exchange rates in the database.
     */
    fun getAllRatesFlow(): Flow<List<ExchangeRateEntity>> {
        return exchangeRateDao.getAllRatesFlow()
    }
}
