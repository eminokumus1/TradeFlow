package com.eminokumus.tradeflow.data.remote.ws.dto

import kotlinx.serialization.Serializable

/** Envelope of a Binance **combined** stream (`/stream?streams=…`); [data] holds one symbol's ticker. */
@Serializable
data class StreamFrameDto(
    val stream: String,
    val data: TickerDto,
)
