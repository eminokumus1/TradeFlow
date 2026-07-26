package com.eminokumus.tradeflow.presentation.market

import app.cash.turbine.test
import com.eminokumus.tradeflow.core.network.NetworkEventBus
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.usecase.ObservePricesUseCase
import com.eminokumus.tradeflow.fake.FakeMarketRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

/**
 * Turbine test over the [MarketWatchViewModel.uiState] StateFlow.
 *
 * `Dispatchers.setMain` uses the same [UnconfinedTestDispatcher] that drives `runTest`, so
 * `viewModelScope` (which runs on `Main`) and the test share one scheduler and emissions propagate
 * eagerly — letting Turbine assert the loading → data → filtered progression deterministically.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MarketWatchViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState goes loading then data, and filters by query`() = runTest(testDispatcher) {
        val repo = FakeMarketRepository()
        val viewModel = MarketWatchViewModel(
            observePrices = ObservePricesUseCase(repo),
            networkEventBus = NetworkEventBus(),
        )

        viewModel.uiState.test {
            // Initial value from stateIn, before any price arrives.
            assertTrue(awaitItem().isLoading)

            repo.priceFlow.emit(
                listOf(
                    Ticker(CoinSymbol("BTCUSDT"), BigDecimal("50000"), BigDecimal("1.0")),
                    Ticker(CoinSymbol("ETHUSDT"), BigDecimal("3000"), BigDecimal("-2.0")),
                ),
            )
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(2, loaded.tickers.size)

            viewModel.onQueryChange("btc")
            val filtered = awaitItem()
            assertEquals(1, filtered.tickers.size)
            assertEquals("BTC", filtered.tickers.first().symbol.base)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
