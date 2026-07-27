package com.eminokumus.tradeflow.data.remote.ws

/**
 * The curated set of market symbols shown and streamed on the Market screen.
 * [ALL] defines the display order; [contains] is a [Set]-backed membership check.
 */
object MarketSymbols {

    val ALL: List<String> = listOf(
        "BTCUSDT", "ETHUSDT", "SOLUSDT", "BNBUSDT", "XRPUSDT", "ADAUSDT",
        "DOGEUSDT", "AVAXUSDT", "LINKUSDT", "DOTUSDT", "LTCUSDT", "TRXUSDT",
        "POLUSDT", "SHIBUSDT", "UNIUSDT", "ATOMUSDT", "XLMUSDT", "ETCUSDT",
        "FILUSDT", "NEARUSDT", "APTUSDT", "ARBUSDT", "OPUSDT", "INJUSDT",
    )

    private val symbolSet: Set<String> = ALL.toHashSet()

    fun contains(symbol: String): Boolean = symbol in symbolSet
}
