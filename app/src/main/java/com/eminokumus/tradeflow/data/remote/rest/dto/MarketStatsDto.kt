package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/**
 * Response of Binance `GET /api/v3/ticker/24hr?symbol=…`.
 *
 * Every numeric value arrives as a JSON **string** (an exchange convention to preserve precision),
 * so fields are declared [String] here and parsed to [java.math.BigDecimal] in the mapper. The full
 * payload has ~20 fields; the unused ones are dropped by `ignoreUnknownKeys` in the Json config.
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
