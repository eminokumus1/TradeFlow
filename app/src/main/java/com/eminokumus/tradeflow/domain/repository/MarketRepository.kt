package com.eminokumus.tradeflow.domain.repository

import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.model.Ticker
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/** Market data + trade execution. */
interface MarketRepository {

    /** Cold stream of the curated live tickers, sourced from the Binance WebSocket, filtered to the watchlist. */
    fun observePrices(): Flow<List<Ticker>>

    /** One-shot 24-hour market statistics for [symbol] via REST. */
    suspend fun getMarketStats(symbol: CoinSymbol): MarketStats

    /** One-time current-price snapshot for [symbols] via REST (portfolio valuation). */
    suspend fun getPrices(symbols: List<CoinSymbol>): Map<CoinSymbol, BigDecimal>

    /** Executes a BUY by POSTing to the (mock) execution endpoint; returns the confirmed [Order]. */
    suspend fun executeOrder(symbol: CoinSymbol, quantity: BigDecimal, price: BigDecimal): Order
}
