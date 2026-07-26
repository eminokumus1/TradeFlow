package com.eminokumus.tradeflow.domain.repository

import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.model.Ticker
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * Market data + trade execution. The domain owns this interface; the data layer provides the
 * implementation (Dependency Inversion), so use cases and tests depend only on the contract.
 */
interface MarketRepository {

    /**
     * Cold stream of the curated live tickers, sourced from the Binance WebSocket, filtered to the
     * watchlist and conflated. A new collection opens a fresh socket; sharing across collectors is
     * the ViewModel's concern (`stateIn`/`shareIn`).
     */
    fun observePrices(): Flow<List<Ticker>>

    /** One-shot 24-hour market statistics for [symbol] via REST. */
    suspend fun getMarketStats(symbol: CoinSymbol): MarketStats

    /**
     * One-time current-price snapshot for [symbols] via REST — for portfolio valuation, which
     * doesn't need a live subscription. Returns only the symbols the exchange knows.
     */
    suspend fun getPrices(symbols: List<CoinSymbol>): Map<CoinSymbol, BigDecimal>

    /**
     * Executes a BUY by POSTing to the (mock) execution endpoint. Returns the confirmed [Order]
     * — persistence and the atomic balance deduction are [PortfolioRepository.recordOrder]'s job.
     */
    suspend fun executeOrder(symbol: CoinSymbol, quantity: BigDecimal, price: BigDecimal): Order
}
