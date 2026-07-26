package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/** One element of Binance's `GET /api/v3/ticker/price` response: a current price per symbol. */
@Serializable
data class PriceDto(
    val symbol: String,
    val price: String,
)
