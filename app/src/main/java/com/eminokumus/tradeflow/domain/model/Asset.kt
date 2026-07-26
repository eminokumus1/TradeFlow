package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * A net asset position in one coin, derived from the executed-order log and enriched with the live
 * price. ("Asset" is the crypto-exchange term — cf. Binance/Coinbase — for a coin you hold.)
 *
 * Raw fields are the aggregation output ([quantity] held, [costBasis] spent); the value/P&L getters
 * derive from the live [currentPrice] (null until the first price tick arrives → callers show "—").
 * When SELL is added, aggregation nets quantity down and reduces [costBasis]; nothing here changes.
 */
data class Asset(
    val symbol: CoinSymbol,
    val quantity: BigDecimal,
    val costBasis: Amount,
    val currentPrice: BigDecimal?,
) {
    /** Weighted-average buy price. BigDecimal division needs an explicit scale + rounding. */
    val averageCost: BigDecimal
        get() = if (quantity.signum() > 0) {
            costBasis.value.divide(quantity, AVG_COST_SCALE, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }

    /** Current worth at the live price, or null before the first tick. */
    val marketValue: Amount?
        get() = currentPrice?.let { Amount(it.multiply(quantity)) }

    /** Unrealized profit/loss (marketValue − costBasis), or null before the first tick. */
    val profitLoss: Amount?
        get() = marketValue?.let { Amount(it.value.subtract(costBasis.value)) }

    private companion object {
        const val AVG_COST_SCALE = 8
    }
}
