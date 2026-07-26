package com.eminokumus.tradeflow.presentation.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eminokumus.tradeflow.core.util.formatPercent
import com.eminokumus.tradeflow.core.util.formatPrice
import com.eminokumus.tradeflow.core.util.formatTimestamp
import com.eminokumus.tradeflow.core.util.formatUsd
import com.eminokumus.tradeflow.domain.model.Asset
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.usecase.ObserveAssetsUseCase
import com.eminokumus.tradeflow.domain.usecase.ObserveBalanceUseCase
import com.eminokumus.tradeflow.domain.usecase.ObserveOrdersUseCase
import com.eminokumus.tradeflow.domain.usecase.ResetPortfolioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

/**
 * Drives the portfolio screen by combining three reactive streams — USDT balance, live assets
 * (order log × live prices), and order history — into one state object. All three re-emit on their
 * own, so the screen stays live (balance after a buy, P&L as prices tick) with no manual refresh.
 */
@HiltViewModel
class PortfolioViewModel @Inject constructor(
    observeBalance: ObserveBalanceUseCase,
    observeAssets: ObserveAssetsUseCase,
    observeOrders: ObserveOrdersUseCase,
    private val resetPortfolio: ResetPortfolioUseCase,
) : ViewModel() {

    val uiState: StateFlow<PortfolioUiState> =
        combine(observeBalance(), observeAssets(), observeOrders()) { balance, assets, orders ->
            PortfolioUiState(
                balanceFormatted = formatUsd(balance.value),
                assets = assets.map { it.toUi() }.toImmutableList(),
                orders = orders.map { it.toUi() }.toImmutableList(),
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = PortfolioUiState(isLoading = true),
        )

    /** Clears orders and resets the balance; the reactive Room flows refresh the UI automatically. */
    fun reset() {
        viewModelScope.launch { resetPortfolio() }
    }

    private fun Asset.toUi(): AssetUi {
        val pl = profitLoss
        return AssetUi(
            symbol = symbol,
            base = symbol.base,
            quantityFormatted = "${quantity.stripTrailingZeros().toPlainString()} ${symbol.base}",
            marketValueFormatted = marketValue?.let { formatUsd(it.value) } ?: "—",
            profitLossFormatted = pl?.let { formatProfitLoss(it.value, costBasis.value) } ?: "—",
            isProfit = (pl?.value?.signum() ?: 0) >= 0,
        )
    }

    private fun formatProfitLoss(profitLoss: BigDecimal, costBasis: BigDecimal): String {
        val sign = if (profitLoss.signum() >= 0) "+" else "-"
        val percent = if (costBasis.signum() > 0) {
            profitLoss.divide(costBasis, 4, RoundingMode.HALF_UP).multiply(BigDecimal("100"))
        } else {
            BigDecimal.ZERO
        }
        return "$sign${formatUsd(profitLoss.abs())} (${formatPercent(percent)})"
    }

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
