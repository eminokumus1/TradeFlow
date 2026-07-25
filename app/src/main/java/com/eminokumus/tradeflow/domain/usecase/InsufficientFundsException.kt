package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount

/**
 * Thrown by [ExecuteBuyOrderUseCase] when the balance can't cover an order.
 *
 * Carrying [required] and [available] as typed [Amount]s lets the presentation layer build a precise
 * message, and keeps the failure a **typed domain signal** the ViewModel can branch on — rather than
 * a generic error string it would have to parse.
 */
class InsufficientFundsException(
    val required: Amount,
    val available: Amount,
) : Exception(
    "Insufficient funds: order needs ${required.value} USDT but only ${available.value} is available",
)
