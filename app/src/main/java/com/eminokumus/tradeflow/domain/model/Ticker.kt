package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/** A live price snapshot for one coin, sourced from the Binance WebSocket ticker stream. */
data class Ticker(
    val symbol: CoinSymbol,
    val lastPrice: BigDecimal,
    val priceChangePercent: BigDecimal,
)
