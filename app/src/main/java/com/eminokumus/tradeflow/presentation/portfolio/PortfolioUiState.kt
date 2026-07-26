package com.eminokumus.tradeflow.presentation.portfolio

import androidx.compose.runtime.Immutable
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Portfolio screen state: USDT balance, held assets (live value/P&L), and order history. */
@Immutable
data class PortfolioUiState(
    val balanceFormatted: String = "—",
    val assets: ImmutableList<AssetUi> = persistentListOf(),
    val orders: ImmutableList<OrderUi> = persistentListOf(),
    val isLoading: Boolean = true,
)

/** Display-ready held asset. [symbol] is kept for a stable list key (and future tap-to-detail). */
@Immutable
data class AssetUi(
    val symbol: CoinSymbol,
    val base: String,
    val quantityFormatted: String,
    val marketValueFormatted: String,
    val profitLossFormatted: String,
    val isProfit: Boolean,
)

/** Display-ready executed order for the history list. */
@Immutable
data class OrderUi(
    val id: Long,
    val symbolBase: String,
    val displayName: String,
    val quantityFormatted: String,
    val priceFormatted: String,
    val totalCostFormatted: String,
    val timestampFormatted: String,
)
