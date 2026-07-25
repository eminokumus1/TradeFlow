package com.eminokumus.tradeflow.presentation.market

import androidx.compose.runtime.Immutable
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.PriceDirection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Presentation model for one market row — display-ready strings plus the flash [direction].
 *
 * [@Immutable] is the key to LazyColumn performance here: it promises Compose the object never
 * mutates in place, so Compose can *skip* recomposing a row whose [TickerUi] instance is unchanged.
 * With 24 rows updating ~1×/sec, that means only the rows that actually changed recompose.
 */
@Immutable
data class TickerUi(
    val symbol: CoinSymbol,
    val displayName: String,
    val priceFormatted: String,
    val changePercentFormatted: String,
    val isPositiveChange: Boolean,
    val direction: PriceDirection,
)

/**
 * Full market-screen state. Uses [ImmutableList] (not `List`) so Compose treats the collection as a
 * stable type — a plain `List` is considered unstable and would defeat the row-skipping above.
 */
@Immutable
data class MarketUiState(
    val tickers: ImmutableList<TickerUi> = persistentListOf(),
    val query: String = "",
    val isLoading: Boolean = true,
)
