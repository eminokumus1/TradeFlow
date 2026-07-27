package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.Asset
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject

/** Derives the user's assets: the executed-order log (Room) aggregated into positions, valued with a one-time price snapshot (REST). */
class ObserveAssetsUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
    private val marketRepository: MarketRepository,
) {
    operator fun invoke(): Flow<List<Asset>> =
        portfolioRepository.observeOrders()
            .map(::aggregate)
            .map(::attachPrices)

    private suspend fun attachPrices(assets: List<Asset>): List<Asset> {
        if (assets.isEmpty()) return assets
        // getPrices handles per-symbol failures internally (missing symbol → null price → "—").
        val prices = marketRepository.getPrices(assets.map { it.symbol })
        return assets.map { it.copy(currentPrice = prices[it.symbol]) }
    }

    /** Collapses the order log into one [Asset] per symbol. */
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
