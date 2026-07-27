package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/** Response from the mock execution endpoint (`httpbin.org/post`), which echoes the request back. */
@Serializable
data class OrderResponseDto(
    val json: OrderRequestDto? = null,
    val headers: Map<String, String> = emptyMap(),
)
