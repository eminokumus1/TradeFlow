package com.eminokumus.tradeflow.presentation.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eminokumus.tradeflow.core.util.formatPrice
import com.eminokumus.tradeflow.core.util.formatTimestamp
import com.eminokumus.tradeflow.core.util.formatUsd
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.usecase.ObserveBalanceUseCase
import com.eminokumus.tradeflow.domain.usecase.ObserveOrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Drives the portfolio screen by combining the two reactive Room streams — balance and orders — into
 * one state object. Both re-emit automatically after a buy, so the screen stays live with no manual
 * refresh.
 */
@HiltViewModel
class PortfolioViewModel @Inject constructor(
    observeBalance: ObserveBalanceUseCase,
    observeOrders: ObserveOrdersUseCase,
) : ViewModel() {

    val uiState: StateFlow<PortfolioUiState> =
        combine(observeBalance(), observeOrders()) { balance, orders ->
            PortfolioUiState(
                balanceFormatted = formatUsd(balance.value),
                orders = orders.map { it.toUi() }.toImmutableList(),
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = PortfolioUiState(isLoading = true),
        )

    private fun Order.toUi() = OrderUi(
        id = id,
        symbolBase = symbol.base,
        displayName = symbol.display,
        quantityFormatted = quantity.stripTrailingZeros().toPlainString(),
        priceFormatted = formatPrice(price),
        totalCostFormatted = formatUsd(totalCost.value),
        timestampFormatted = formatTimestamp(timestampMillis),
    )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
