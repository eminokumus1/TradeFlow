package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/**
 * Response of Binance `GET /api/v3/ticker/24hr?symbol=…`.
 * Numeric values arrive as strings; parsed to [java.math.BigDecimal] in the mapper.
 */
@Serializable
data class MarketStatsDto(
    val symbol: String,
    val lastPrice: String,
    val priceChangePercent: String,
    val highPrice: String,
    val lowPrice: String,
    val volume: String,
    val quoteVolume: String,
)
