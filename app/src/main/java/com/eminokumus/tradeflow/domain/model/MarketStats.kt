package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/**
 * 24-hour market statistics for a coin, fetched on demand via the Retrofit REST endpoint
 * (`GET /api/v3/ticker/24hr`). Shown on the coin detail screen alongside the live price.
 */
data class MarketStats(
    val symbol: CoinSymbol,
    val lastPrice: BigDecimal,
    val priceChangePercent: BigDecimal,
    val highPrice: BigDecimal,
    val lowPrice: BigDecimal,
    val volume: BigDecimal,
    val quoteVolume: BigDecimal,
)
