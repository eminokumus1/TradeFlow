package com.eminokumus.tradeflow.domain.model

/**
 * Type-safe wrapper around a Binance trading pair symbol (e.g. "BTCUSDT").
 *
 * A [@JvmInline] value class gives us a distinct compile-time type — you can't accidentally pass a
 * raw quantity [String] where a symbol is expected — while the compiler inlines it to a plain
 * `String` at runtime, so there is no wrapper object allocation.
 */
@JvmInline
value class CoinSymbol(val value: String) {

    /** The base asset shown in the UI, e.g. "BTC" for "BTCUSDT". */
    val base: String get() = value.removeSuffix(QUOTE_ASSET)

    /** Human display form, e.g. "BTC/USDT". */
    val display: String get() = "$base/$QUOTE_ASSET"

    override fun toString(): String = value

    companion object {
        const val QUOTE_ASSET = "USDT"
    }
}
