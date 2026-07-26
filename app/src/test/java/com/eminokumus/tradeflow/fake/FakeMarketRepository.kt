package com.eminokumus.tradeflow.fake

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import java.math.BigDecimal

/**
 * Hand-written fake of [MarketRepository] — no mocking library, so the test double is plain,
 * debuggable Kotlin. [priceFlow] lets a test drive the live-price stream; [executeOrderCallCount]
 * records whether the network path was hit (used to assert fail-fast validation).
 */
class FakeMarketRepository : MarketRepository {

    val priceFlow = MutableSharedFlow<List<Ticker>>(replay = 1)
    var statsResult: MarketStats? = null
    var pricesResult: Map<CoinSymbol, BigDecimal> = emptyMap()
    var executeOrderCallCount = 0

    override fun observePrices(): Flow<List<Ticker>> = priceFlow

    override suspend fun getMarketStats(symbol: CoinSymbol): MarketStats =
        statsResult ?: error("statsResult not set for $symbol")

    override suspend fun getPrices(symbols: List<CoinSymbol>): Map<CoinSymbol, BigDecimal> = pricesResult

    override suspend fun executeOrder(
        symbol: CoinSymbol,
        quantity: BigDecimal,
        price: BigDecimal,
    ): Order {
        executeOrderCallCount++
        return Order(
            id = 0L,
            symbol = symbol,
            quantity = quantity,
            price = price,
            totalCost = Amount(price.multiply(quantity)),
            timestampMillis = 0L,
        )
    }
}
