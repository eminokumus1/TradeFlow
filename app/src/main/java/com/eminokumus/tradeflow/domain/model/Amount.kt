package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/** Type-safe wrapper for a **monetary USDT amount** (balance, order cost). */
@JvmInline
value class Amount(val value: BigDecimal) : Comparable<Amount> {

    operator fun plus(other: Amount): Amount = Amount(value + other.value)

    operator fun minus(other: Amount): Amount = Amount(value - other.value)

    override fun compareTo(other: Amount): Int = value.compareTo(other.value)

    companion object {
        val ZERO: Amount = Amount(BigDecimal.ZERO)
    }
}
