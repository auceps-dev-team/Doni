package com.pennywiseai.tracker.data.currency

import com.pennywiseai.tracker.data.database.dao.ExchangeRateDao
import com.pennywiseai.tracker.data.database.entity.ExchangeRateEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.concurrent.CountDownLatch

/** Conversion with the rates stored on the device only: Doni fetches none (T02). */
class CurrencyConversionServiceTest {

    @Test
    fun `a pair without a stored rate has none`() = runBlocking {
        val dao = mockk<ExchangeRateDao>(relaxed = true)
        coEvery { dao.getExchangeRateIgnoringExpiry(any(), any()) } returns null
        val service = CurrencyConversionService(dao)

        assertNull(service.getExchangeRate("EUR", "XOF"))
        assertNull(service.convertAmountOrNull(BigDecimal("10"), "EUR", "XOF"))
        // Display only, next to its own currency label: the amount stays as it was.
        assertEquals(BigDecimal("10"), service.convertAmount(BigDecimal("10"), "EUR", "XOF"))
    }

    @Test
    fun `an expired rate is still used, since nothing would replace it`() = runBlocking {
        val dao = mockk<ExchangeRateDao>(relaxed = true)
        val lastYear = LocalDateTime.now().minusYears(1)
        coEvery { dao.getExchangeRateIgnoringExpiry("EUR", "XOF") } returns ExchangeRateEntity(
            fromCurrency = "EUR", toCurrency = "XOF", rate = BigDecimal("655.957"),
            provider = "test", updatedAt = lastYear, expiresAt = lastYear.plusDays(1)
        )
        val service = CurrencyConversionService(dao)

        assertEquals(BigDecimal("655.957"), service.getExchangeRate("EUR", "XOF"))
    }

    @Test
    fun `a rate the user sets is stored as theirs and used at once`() = runBlocking {
        val dao = mockk<ExchangeRateDao>(relaxed = true)
        coEvery { dao.getExchangeRateIgnoringExpiry(any(), any()) } returns null
        val service = CurrencyConversionService(dao)

        service.setCustomRate("EUR", "XOF", BigDecimal("655.957"))

        coVerify(exactly = 1) {
            dao.insertExchangeRate(match { it.isCustomRate && it.rate == BigDecimal("655.957") })
        }
        // The database still answers null here: the rate comes from the cache.
        assertEquals(BigDecimal("655.957"), service.getExchangeRate("EUR", "XOF"))
    }

    @Test
    fun `a conversion into a three-decimal currency keeps its fils`() = runBlocking {
        val dao = mockk<ExchangeRateDao>(relaxed = true)
        val now = LocalDateTime.now()
        coEvery { dao.getExchangeRateIgnoringExpiry("USD", "JOD") } returns ExchangeRateEntity(
            fromCurrency = "USD", toCurrency = "JOD", rate = BigDecimal("0.709"),
            provider = "test", updatedAt = now, expiresAt = now.plusDays(1)
        )
        val service = CurrencyConversionService(dao)

        // Rounding to 2 places used to turn 0.709 into 0.71 and 1.0635 into 1.06.
        assertEquals(BigDecimal("0.709"), service.convertAmountOrNull(BigDecimal("1"), "USD", "JOD"))
        assertEquals(BigDecimal("1.064"), service.convertAmountOrNull(BigDecimal("1.5"), "USD", "JOD"))
    }

    /**
     * AUD-03: the rate cache used to be a plain mutableMapOf written/read by
     * concurrent coroutines without synchronization — risking
     * ConcurrentModificationException / lost writes. With ConcurrentHashMap +
     * @Volatile timestamp, 100 concurrent converts must all return the same rate
     * with no exception.
     */
    @Test
    fun `concurrent convert calls do not corrupt the rate cache`() = runBlocking {
        val dao = mockk<ExchangeRateDao>(relaxed = true)
        val now = LocalDateTime.now()
        val usdInr = ExchangeRateEntity(
            fromCurrency = "USD", toCurrency = "INR", rate = BigDecimal("83.50"),
            provider = "test", updatedAt = now, expiresAt = now.plusDays(1)
        )
        val eurInr = ExchangeRateEntity(
            fromCurrency = "EUR", toCurrency = "INR", rate = BigDecimal("90.00"),
            provider = "test", updatedAt = now, expiresAt = now.plusDays(1)
        )
        val gbpInr = ExchangeRateEntity(
            fromCurrency = "GBP", toCurrency = "INR", rate = BigDecimal("105.00"),
            provider = "test", updatedAt = now, expiresAt = now.plusDays(1)
        )
        val pairs = mapOf("USD" to usdInr, "EUR" to eurInr, "GBP" to gbpInr)
        val latch = CountDownLatch(1)
        coEvery { dao.getExchangeRateIgnoringExpiry(any(), any()) } answers { latch.await(); pairs[firstArg<String>()]!! }
        val service = CurrencyConversionService(dao)

        val jobs = listOf("USD", "EUR", "GBP").flatMap { pair ->
            (1..33).map { async(Dispatchers.Default) { service.getExchangeRate(pair, "INR") } }
        }
        latch.countDown() // release all callers at once so they write to the cache concurrently
        val results = jobs.awaitAll()

        assertEquals(99, results.size)
        results.forEachIndexed { i, r ->
            val expectedPair = pairs.keys.elementAt(i / 33)
            assertEquals(pairs[expectedPair]?.rate, r)
        }

        // Every concurrent write must have left a usable cache entry: with the DB
        // now failing, all three pairs still resolve from the cache alone.
        coEvery { dao.getExchangeRateIgnoringExpiry(any(), any()) } throws IllegalStateException("cache miss")
        pairs.forEach { (from, entity) -> assertEquals(entity.rate, service.getExchangeRate(from, "INR")) }
    }
}
