package com.alex.iscrypto.ui.list

import app.cash.turbine.test
import com.alex.iscrypto.data.model.TickerEntity
import com.alex.iscrypto.data.repository.TickerRepository
import com.alex.iscrypto.util.NetworkMonitor
import com.alex.iscrypto.util.UiText
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TickerListViewModelTest {

    private lateinit var viewModel: TickerListViewModel
    private val repository: TickerRepository = mockk(relaxed = true)
    private val networkMonitor: NetworkMonitor = mockk()
    private val testDispatcher = StandardTestDispatcher()
    private val testScheduler get() = testDispatcher.scheduler
    private val isOnlineFlow = MutableStateFlow(false)

    private fun createFakeTicker(symbol: String) = TickerEntity(
        symbol = symbol,
        priceChange = "0.0",
        priceChangePercent = "0.0",
        weightedAvgPrice = "0.0",
        prevClosePrice = "0.0",
        lastPrice = "0.0",
        lastQty = "0.0",
        bidPrice = "0.0",
        bidQty = "0.0",
        askPrice = "0.0",
        askQty = "0.0",
        openPrice = "0.0",
        highPrice = "0.0",
        lowPrice = "0.0",
        volume = "0.0",
        quoteVolume = "0.0",
        openTime = 0L,
        closeTime = 0L,
        firstId = 0L,
        lastId = 0L,
        count = 0
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { networkMonitor.isOnline } returns isOnlineFlow
        every { repository.collectTickers() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = TickerListViewModel(repository, networkMonitor)
    }

    // region Init

    @Test
    fun `initial state should have isLoading true`() = runTest {
        createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            // tickers not yet emitted from cache
            assertTrue(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `init should collect tickers from cache and set isLoading false`() = runTest {
        val expectedTickers = listOf(createFakeTicker("BTCUSDT"))
        every { repository.collectTickers() } returns flowOf(expectedTickers)

        createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(expectedTickers, state.tickers)
            assertFalse(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `init with network offline should set isOffline true and not refresh`() = runTest {
        isOnlineFlow.value = false
        createViewModel()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isOffline)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 0) { repository.refresh() }
    }

    @Test
    fun `init with network online should trigger refresh`() = runTest {
        isOnlineFlow.value = true
        createViewModel()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        coVerify(atLeast = 1) { repository.refresh() }
    }

    // endregion

    // region Network observation

    @Test
    fun `going offline should set isOffline true`() = runTest {
        isOnlineFlow.value = true
        createViewModel()
        testScheduler.runCurrent()

        isOnlineFlow.value = false
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isOffline)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `coming back online should set isOffline false and trigger refresh`() = runTest {
        isOnlineFlow.value = false
        createViewModel()

        isOnlineFlow.value = true
        testScheduler.runCurrent()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isOffline)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(atLeast = 1) { repository.refresh() }
    }

    // endregion

    // region Refresh — success

    @Test
    fun `refresh success should clear error and stop refreshing`() = runTest {
        createViewModel()
        coEvery { repository.refresh() } returns Unit

        viewModel.refresh()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `refresh should call repository refresh`() = runTest {
        createViewModel()

        viewModel.refresh()
        testScheduler.runCurrent()

        coVerify(atLeast = 1) { repository.refresh() }
    }

    // endregion

    // region Refresh — IOException

    @Test
    fun `IOException with empty cache should set error_no_connection`() = runTest {
        every { repository.collectTickers() } returns flowOf(emptyList())
        createViewModel()
        coEvery { repository.refresh() } throws IOException()

        viewModel.refresh()
        testScheduler.runCurrent()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertFalse(state.isLoading)
            assertNotNull(state.error)
            assertTrue(state.error is UiText.StringResource)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `IOException with cached data should show cached tickers and set error_refresh_failed`() = runTest {
        val cachedTickers = listOf(createFakeTicker("ETHUSDT"))
        every { repository.collectTickers() } returns flowOf(cachedTickers)
        createViewModel()
        coEvery { repository.refresh() } throws IOException()

        viewModel.refresh()
        testScheduler.runCurrent()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertNotNull(state.error)
            assertEquals(cachedTickers, state.tickers) // cached data preserved
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Refresh — generic Exception

    @Test
    fun `generic Exception should set error_generic and stop refreshing`() = runTest {
        createViewModel()
        coEvery { repository.refresh() } throws RuntimeException("unexpected")

        viewModel.refresh()
        testScheduler.runCurrent()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertFalse(state.isLoading)
            assertNotNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Error reset

    @Test
    fun `starting a new refresh should clear previous error`() = runTest {
        createViewModel()
        coEvery { repository.refresh() } throws IOException()

        viewModel.refresh()
        testScheduler.runCurrent()
        advanceTimeBy(400L)
        testScheduler.runCurrent()

        // second refresh — succeeds
        coEvery { repository.refresh() } returns Unit
        viewModel.refresh()
        testScheduler.runCurrent()

        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion
}