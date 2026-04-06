package com.alex.iscrypto.data.repository

import com.alex.iscrypto.data.local.TickerDao
import com.alex.iscrypto.data.model.TickerDto
import com.alex.iscrypto.data.model.TickerEntity
import com.alex.iscrypto.data.remote.BinanceApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

class TickerRepositoryImplTest {

    private lateinit var repository: TickerRepositoryImpl
    private val api: BinanceApi = mockk()
    private val dao: TickerDao = mockk(relaxed = true)

    private fun createFakeDto(symbol: String) = TickerDto(
        symbol = symbol,
        priceChange = "0.1",
        priceChangePercent = "1.0",
        weightedAvgPrice = "0.5",
        prevClosePrice = "0.4",
        lastPrice = "0.5",
        lastQty = "10.0",
        bidPrice = "0.49",
        bidQty = "5.0",
        askPrice = "0.51",
        askQty = "5.0",
        openPrice = "0.4",
        highPrice = "0.6",
        lowPrice = "0.3",
        volume = "1000.0",
        quoteVolume = "500.0",
        openTime = 1000L,
        closeTime = 2000L,
        firstId = 1L,
        lastId = 100L,
        count = 99
    )

    private fun createFakeEntity(symbol: String) = TickerEntity(
        symbol = symbol,
        priceChange = "0.1",
        priceChangePercent = "1.0",
        weightedAvgPrice = "0.5",
        prevClosePrice = "0.4",
        lastPrice = "0.5",
        lastQty = "10.0",
        bidPrice = "0.49",
        bidQty = "5.0",
        askPrice = "0.51",
        askQty = "5.0",
        openPrice = "0.4",
        highPrice = "0.6",
        lowPrice = "0.3",
        volume = "1000.0",
        quoteVolume = "500.0",
        openTime = 1000L,
        closeTime = 2000L,
        firstId = 1L,
        lastId = 100L,
        count = 99
    )

    @Before
    fun setup() {
        repository = TickerRepositoryImpl(api, dao)
    }

    // region collectTickers

    @Test
    fun `collectTickers returns flow from dao`() = runTest {
        val expected = listOf(createFakeEntity("BTCUSDT"))
        every { dao.collectAll() } returns flowOf(expected)

        val result = mutableListOf<List<TickerEntity>>()
        repository.collectTickers().collect { result.add(it) }

        assertEquals(listOf(expected), result)
    }

    // endregion

    // region getTickerBySymbol

    @Test
    fun `getTickerBySymbol returns entity from dao`() = runTest {
        val expected = createFakeEntity("ETHUSDT")
        coEvery { dao.getBySymbol("ETHUSDT") } returns expected

        val result = repository.getTickerBySymbol("ETHUSDT")

        assertEquals(expected, result)
    }

    @Test
    fun `getTickerBySymbol returns null when not found`() = runTest {
        coEvery { dao.getBySymbol("UNKNOWN") } returns null

        val result = repository.getTickerBySymbol("UNKNOWN")

        assertEquals(null, result)
    }

    // endregion

    // region refresh

    @Test
    fun `refresh fetches from api and saves to dao`() = runTest {
        val dtos = listOf(createFakeDto("BTCUSDT"), createFakeDto("ETHUSDT"))
        coEvery { api.getTickers() } returns dtos

        repository.refresh()

        coVerify(exactly = 1) { dao.replaceAll(any()) }
    }

    @Test
    fun `refresh maps dto fields correctly to entity`() = runTest {
        val dto = createFakeDto("BTCUSDT")
        coEvery { api.getTickers() } returns listOf(dto)
        val slot = slot<List<TickerEntity>>()
        coEvery { dao.replaceAll(capture(slot)) } returns Unit

        repository.refresh()

        val savedEntity = slot.captured.first()
        assertEquals(dto.symbol, savedEntity.symbol)
        assertEquals(dto.priceChange, savedEntity.priceChange)
        assertEquals(dto.priceChangePercent, savedEntity.priceChangePercent)
        assertEquals(dto.bidPrice, savedEntity.bidPrice)
        assertEquals(dto.askPrice, savedEntity.askPrice)
        assertEquals(dto.openTime, savedEntity.openTime)
        assertEquals(dto.count, savedEntity.count)
    }

    @Test
    fun `refresh with empty api response saves empty list`() = runTest {
        coEvery { api.getTickers() } returns emptyList()
        val slot = slot<List<TickerEntity>>()
        coEvery { dao.replaceAll(capture(slot)) } returns Unit

        repository.refresh()

        assertEquals(0, slot.captured.size)
    }

    @Test
    fun `refresh propagates IOException from api`() = runTest {
        coEvery { api.getTickers() } throws IOException("network error")

        var thrownException: Exception? = null
        try {
            repository.refresh()
        } catch (e: IOException) {
            thrownException = e
        }

        assertEquals("network error", thrownException?.message)
        coVerify(exactly = 0) { dao.replaceAll(any()) }
    }

    @Test
    fun `refresh propagates generic exception from api`() = runTest {
        coEvery { api.getTickers() } throws RuntimeException("unexpected")

        var thrownException: Exception? = null
        try {
            repository.refresh()
        } catch (e: Exception) {
            thrownException = e
        }

        assertEquals("unexpected", thrownException?.message)
        coVerify(exactly = 0) { dao.replaceAll(any()) }
    }

    // endregion
}