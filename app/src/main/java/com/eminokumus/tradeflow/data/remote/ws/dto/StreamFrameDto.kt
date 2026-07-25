package com.eminokumus.tradeflow.data.remote.ws.dto

import kotlinx.serialization.Serializable

/**
 * Envelope of a Binance **combined** stream (`/stream?streams=…`).
 *
 * Unlike a raw single stream, the combined endpoint wraps every message so the client knows which
 * stream it came from: `{"stream":"btcusdt@ticker","data":{…ticker…}}`. We subscribe to exactly our
 * watchlist symbols, so each message carries one symbol's [TickerDto] in [data].
 */
@Serializable
data class StreamFrameDto(
    val stream: String,
    val data: TickerDto,
)
