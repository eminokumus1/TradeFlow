package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount

/** Thrown by [ExecuteBuyOrderUseCase] when the balance can't cover an order. */
class InsufficientFundsException(
    val required: Amount,
    val available: Amount,
) : Exception(
    "Insufficient funds: order needs ${required.value} USDT but only ${available.value} is available",
)
