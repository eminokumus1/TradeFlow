package com.eminokumus.tradeflow.data.remote.rest.dto

import kotlinx.serialization.Serializable

/**
 * Response from the mock execution endpoint (`httpbin.org/post`), which echoes the request back.
 *
 * We capture just enough to *prove* the round-trip during a live demo: [json] is our echoed order
 * body and [headers] contains the injected `Idempotency-Key`. Everything else httpbin returns is
 * ignored by `ignoreUnknownKeys`.
 */
@Serializable
data class OrderResponseDto(
    val json: OrderRequestDto? = null,
    val headers: Map<String, String> = emptyMap(),
)
