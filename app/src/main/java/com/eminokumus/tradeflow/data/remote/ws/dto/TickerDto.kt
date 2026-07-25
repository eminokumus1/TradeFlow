package com.eminokumus.tradeflow.data.remote.ws.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One element of the Binance `!ticker@arr` array (a `24hrTicker` event).
 *
 * Fields in the raw stream are single letters; [@SerialName] maps them to readable names. We model
 * only the three the UI needs — the other ~30 fields are dropped by `ignoreUnknownKeys`.
 */
@Serializable
data class TickerDto(
    @SerialName("s") val symbol: String,
    @SerialName("c") val lastPrice: String,
    @SerialName("P") val priceChangePercent: String,
)
