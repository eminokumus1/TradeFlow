package com.eminokumus.tradeflow.domain.model

import java.math.BigDecimal

/**
 * Type-safe wrapper for a **monetary USDT amount** (balance, order cost).
 *
 * We use [BigDecimal] rather than [Double] because binary floating point cannot represent decimal
 * money exactly — a hard rule in any fintech domain. Wrapping it in a [@JvmInline] value class
 * keeps money distinct from raw price quotes (which stay plain [BigDecimal]) with no allocation
 * overhead. Note the underlying [BigDecimal] is itself a heap object; the value class only removes
 * the *wrapper* allocation, not BigDecimal's.
 */
@JvmInline
value class Amount(val value: BigDecimal) : Comparable<Amount> {

    operator fun plus(other: Amount): Amount = Amount(value + other.value)

    operator fun minus(other: Amount): Amount = Amount(value - other.value)

    override fun compareTo(other: Amount): Int = value.compareTo(other.value)

    companion object {
        val ZERO: Amount = Amount(BigDecimal.ZERO)
    }
}
