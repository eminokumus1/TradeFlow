package com.eminokumus.tradeflow.presentation.portfolio

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Portfolio screen state: current USDT balance + executed-order history. */
@Immutable
data class PortfolioUiState(
    val balanceFormatted: String = "—",
    val orders: ImmutableList<OrderUi> = persistentListOf(),
    val isLoading: Boolean = true,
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
