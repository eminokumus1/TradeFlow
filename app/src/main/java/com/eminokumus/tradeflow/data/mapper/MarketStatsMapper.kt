package com.eminokumus.tradeflow.data.mapper

import com.eminokumus.tradeflow.data.remote.rest.dto.MarketStatsDto
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import java.math.BigDecimal

/**
 * Maps the Binance 24h REST DTO (numbers-as-strings) into the domain model, parsing to exact
 * [BigDecimal] at the boundary. Keeps the wire format from leaking past the data layer.
 */
fun MarketStatsDto.toDomain(): MarketStats = MarketStats(
    symbol = CoinSymbol(symbol),
    lastPrice = BigDecimal(lastPrice),
    priceChangePercent = BigDecimal(priceChangePercent),
    highPrice = BigDecimal(highPrice),
    lowPrice = BigDecimal(lowPrice),
    volume = BigDecimal(volume),
    quoteVolume = BigDecimal(quoteVolume),
)
