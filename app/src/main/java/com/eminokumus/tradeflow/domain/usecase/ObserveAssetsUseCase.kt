package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.Asset
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Derives the user's live assets by combining **two reactive sources**: the executed-order log
 * (Room) aggregated into positions, and the live price stream (WebSocket) for current value/P&L.
 *
 * - Aggregation runs only when *orders* change (it's `map`ped before the `combine`), so a price
 *   tick just re-attaches prices — cheap.
 * - `onStart { emit(emptyList()) }` on the price side means assets appear immediately from Room
 *   (with a null price → "—") rather than waiting for the first tick; prices then fill in live.
 */
class ObserveAssetsUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
    private val marketRepository: MarketRepository,
) {
    operator fun invoke(): Flow<List<Asset>> {
        val positions = portfolioRepository.observeOrders().map(::aggregate)
        return combine(
            positions,
            marketRepository.observePrices().onStart { emit(emptyList()) },
        ) { assets, tickers ->
            val priceBySymbol = tickers.associate { it.symbol to it.lastPrice }
            assets.map { it.copy(currentPrice = priceBySymbol[it.symbol]) }
        }
    }

    /**
     * Collapses the order log into one [Asset] per symbol. All orders are BUYs today, so quantity
     * and cost basis are simple sums; when SELL lands, net the quantity and reduce the cost basis
     * here (avg-cost method) — the rest of the pipeline is unaffected.
     */
    private fun aggregate(orders: List<Order>): List<Asset> =
        orders.groupBy { it.symbol }
            .map { (symbol, symbolOrders) ->
                Asset(
                    symbol = symbol,
                    quantity = symbolOrders.fold(BigDecimal.ZERO) { acc, order -> acc + order.quantity },
                    costBasis = Amount(
                        symbolOrders.fold(BigDecimal.ZERO) { acc, order -> acc + order.totalCost.value },
                    ),
                    currentPrice = null,
                )
            }
            .filter { it.quantity.signum() > 0 }
            .sortedBy { it.symbol.value }
}
