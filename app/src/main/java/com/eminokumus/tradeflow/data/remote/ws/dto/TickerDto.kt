package com.eminokumus.tradeflow.data.remote.ws.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One element of the Binance `!ticker@arr` array (a `24hrTicker` event). */
@Serializable
data class TickerDto(
    @SerialName("s") val symbol: String,
    @SerialName("c") val lastPrice: String,
    @SerialName("P") val priceChangePercent: String,
)
