package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/** JSON body POSTed to the (mock) execution endpoint. */
@Serializable
data class OrderRequestDto(
    val symbol: String,
    val side: String,
    val quantity: String,
    val price: String,
)
