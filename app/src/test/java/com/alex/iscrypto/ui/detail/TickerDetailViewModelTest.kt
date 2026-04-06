package com.alex.iscrypto.ui.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.alex.iscrypto.R
import com.alex.iscrypto.data.model.TickerEntity
import com.alex.iscrypto.data.repository.TickerRepository
import com.alex.iscrypto.util.UiText
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TickerDetailViewModelTest {

    private lateinit var viewModel: TickerDetailViewModel
    private val repository: TickerRepository = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()
    private val testScheduler get() = testDispatcher.scheduler

    private val testSymbol = "BTCUSDT"

    private fun createFakeTicker(symbol: String) = TickerEntity(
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

    private fun createViewModel(symbol: String = testSymbol): TickerDetailViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("symbol" to symbol))
        return TickerDetailViewModel(repository, savedStateHandle)
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // region Initial state

    @Test
    fun `initial state should have isLoading true`() = runTest {
        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `initial state should have no ticker and no error`() = runTest {
        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.ticker)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Load ticker — success

    @Test
    fun `loadTicker should set ticker and stop loading when found`() = runTest {
        val expected = createFakeTicker(testSymbol)
        coEvery { repository.getTickerBySymbol(testSymbol) } returns expected

        viewModel = createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(expected, state.ticker)
            assertFalse(state.isLoading)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadTicker should call repository with correct symbol`() = runTest {
        viewModel = createViewModel(symbol = "ETHUSDT")
        testScheduler.runCurrent()

        coVerify(exactly = 1) { repository.getTickerBySymbol("ETHUSDT") }
    }

    @Test
    fun `loadTicker should set ticker to null and stop loading when not found`() = runTest {
        coEvery { repository.getTickerBySymbol(testSymbol) } returns null

        viewModel = createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.ticker)
            assertFalse(state.isLoading)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Load ticker — error

    @Test
    fun `loadTicker exception should set error_generic and stop loading`() = runTest {
        coEvery { repository.getTickerBySymbol(testSymbol) } throws RuntimeException("db error")

        viewModel = createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.ticker)
            assertNotNull(state.error)
            assertTrue(state.error is UiText.StringResource)
            assertEquals(R.string.error_generic, (state.error as UiText.StringResource).resId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadTicker IOException should also set error_generic`() = runTest {
        coEvery { repository.getTickerBySymbol(testSymbol) } throws java.io.IOException("io error")

        viewModel = createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNotNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region SavedStateHandle

    @Test
    fun `missing symbol in SavedStateHandle should throw IllegalStateException`() {
        val savedStateHandle = SavedStateHandle(emptyMap())

        val exception = runCatching {
            TickerDetailViewModel(repository, savedStateHandle)
        }.exceptionOrNull()

        assertNotNull(exception)
        assertTrue(exception is IllegalStateException)
    }

    // endregion
}