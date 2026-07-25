package com.eminokumus.tradeflow.data.mapper

import com.eminokumus.tradeflow.data.remote.ws.dto.TickerDto
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.Ticker
import java.math.BigDecimal

/** Maps a raw WebSocket ticker frame element into the domain model. */
fun TickerDto.toDomain(): Ticker = Ticker(
    symbol = CoinSymbol(symbol),
    lastPrice = BigDecimal(lastPrice),
    priceChangePercent = BigDecimal(priceChangePercent),
)
