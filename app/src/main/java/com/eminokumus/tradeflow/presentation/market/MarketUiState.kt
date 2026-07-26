package com.eminokumus.tradeflow.presentation.market

import androidx.compose.runtime.Immutable
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.PriceDirection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.math.BigDecimal

/**
 * Presentation model for one market row. Carries the **raw** [price]/[changePercent] (for sorting)
 * alongside the display strings. `@Immutable` lets Compose skip a row whose instance is unchanged —
 * key to a LazyColumn updating ~24 rows at high frequency.
 */
@Immutable
data class TickerUi(
    val symbol: CoinSymbol,
    val displayName: String,
    val price: BigDecimal,
    val changePercent: BigDecimal,
    val priceFormatted: String,
    val changePercentFormatted: String,
    val isPositiveChange: Boolean,
    val direction: PriceDirection,
)

/** Market-list ordering. RANK preserves the curated watchlist order (roughly by size). */
enum class SortOption(val label: String) {
    RANK("Default"),
    NAME("Name"),
    PRICE("Price"),
    CHANGE("24h %"),
}

@Immutable
data class MarketUiState(
    val tickers: ImmutableList<TickerUi> = persistentListOf(),
    val query: String = "",
    val sortOption: SortOption = SortOption.RANK,
    val isLoading: Boolean = true,
)
