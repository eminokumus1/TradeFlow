package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/**
 * An executed BUY order. Persisted in Room and listed on the portfolio screen.
 *
 * @param id assigned by Room on insert (0 before persistence).
 * @param price execution price per unit at the moment of the trade.
 * @param totalCost USDT deducted from the balance ([quantity] × [price]).
 */
data class Order(
    val id: Long,
    val symbol: CoinSymbol,
    val quantity: BigDecimal,
    val price: BigDecimal,
    val totalCost: Amount,
    val timestampMillis: Long,
)
