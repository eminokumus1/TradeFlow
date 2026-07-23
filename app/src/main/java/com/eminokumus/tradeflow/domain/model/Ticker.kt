package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/**
 * A live price snapshot for one coin, sourced from the Binance WebSocket ticker stream.
 *
 * Deliberately framework-agnostic (no Compose annotations): the presentation layer maps this to
 * an `@Immutable` UI model. Price ticks live only in RAM/StateFlow and are never persisted.
 */
data class Ticker(
    val symbol: CoinSymbol,
    val lastPrice: BigDecimal,
    val priceChangePercent: BigDecimal,
)
