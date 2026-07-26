package com.eminokumus.tradeflow.presentation.detail

import androidx.compose.runtime.Immutable
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import java.math.BigDecimal

/**
 * Coin detail screen state. [price] keeps the raw [BigDecimal] (needed to place the order); the
 * `*Formatted` fields are display-ready. [mockStatsFailure] is the interview toggle that forces the
 * stats load to fail, to demonstrate `supervisorScope` isolation (price keeps streaming).
 */
@Immutable
data class CoinDetailUiState(
    val symbol: CoinSymbol,
    val displayName: String,
    val price: BigDecimal? = null,
    val priceFormatted: String = "—",
    val changePercentFormatted: String = "",
    val isPositiveChange: Boolean = true,
    val stats: MarketStatsUi? = null,
    val isStatsLoading: Boolean = true,
    val statsError: Boolean = false,
    val mockStatsFailure: Boolean = false,
    val quantityInput: String = "",
    val availableBalanceFormatted: String = "—",
    val isSubmitting: Boolean = false,
)

/** Display-ready 24h statistics. */
@Immutable
data class MarketStatsUi(
    val highFormatted: String,
    val lowFormatted: String,
    val volumeFormatted: String,
)
