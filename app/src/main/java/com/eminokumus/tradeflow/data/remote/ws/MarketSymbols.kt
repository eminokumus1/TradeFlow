package com.eminokumus.tradeflow.data.remote.ws

/**
 * The curated set of market symbols shown and streamed on the Market screen.
 *
 * This is the app's **market display list**, NOT a per-user "watchlist"/favourites feature (there
 * is none in this app). Binance's `!ticker@arr` stream is a firehose (~1,400 symbols, ~1×/sec); we
 * filter it down to this fixed list on arrival. [ALL] is a [List] so it also defines a stable
 * **display order** (used for `LazyColumn` keys/ordering), while [contains] is backed by a [Set]
 * for an O(1) membership check on the hot path.
 *
 * In production this would be backend-driven reference data (see Binance's `exchangeInfo`), cached
 * offline-first; it's static here only because a public-API demo has no backend of its own.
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
