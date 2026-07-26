package com.eminokumus.tradeflow.presentation.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eminokumus.tradeflow.core.network.NetworkAlert
import com.eminokumus.tradeflow.core.network.NetworkEventBus
import com.eminokumus.tradeflow.core.util.formatPercent
import com.eminokumus.tradeflow.core.util.formatPrice
import com.eminokumus.tradeflow.domain.model.PriceDirection
import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.usecase.ObservePricesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Drives the market screen: live prices (with per-tick direction), client-side search, and the
 * network banner.
 */
@HiltViewModel
class MarketWatchViewModel @Inject constructor(
    observePrices: ObservePricesUseCase,
    networkEventBus: NetworkEventBus,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sortOption = MutableStateFlow(SortOption.RANK)

    /**
     * Enriches each price snapshot with a flash [PriceDirection], computed by comparing to the
     * previous snapshot. `scan` carries the previous prices in the accumulator (rather than a
     * mutable field), so direction stays correct even if collection restarts after `WhileSubscribed`.
     */
    private val rows: Flow<List<TickerUi>> =
        observePrices()
            .scan(PriceAccumulator()) { acc, tickers ->
                val rows = tickers.map { ticker ->
                    ticker.toUi(directionOf(acc.previousPrices[ticker.symbol.value], ticker.lastPrice))
                }
                PriceAccumulator(
                    previousPrices = tickers.associate { it.symbol.value to it.lastPrice },
                    rows = rows,
                )
            }
            .drop(1) // discard the seed accumulator (empty)
            .map { it.rows }

    val uiState: StateFlow<MarketUiState> =
        combine(rows, query, sortOption) { rows, currentQuery, sort ->
            val filtered = if (currentQuery.isBlank()) {
                rows
            } else {
                rows.filter { it.symbol.base.contains(currentQuery, ignoreCase = true) }
            }
            val sorted = when (sort) {
                SortOption.RANK -> filtered // already in curated watchlist order
                SortOption.NAME -> filtered.sortedBy { it.symbol.base }
                SortOption.PRICE -> filtered.sortedByDescending { it.price }
                SortOption.CHANGE -> filtered.sortedByDescending { it.changePercent }
            }
            MarketUiState(
                tickers = sorted.toImmutableList(),
                query = currentQuery,
                sortOption = sort,
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = MarketUiState(isLoading = true),
        )

    /** Multi-subscriber network alerts (SharedFlow) surfaced as state for the banner. */
    val networkAlert: StateFlow<NetworkAlert?> =
        networkEventBus.alerts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null,
        )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onSortChange(option: SortOption) {
        sortOption.value = option
    }

    private fun Ticker.toUi(direction: PriceDirection) = TickerUi(
        symbol = symbol,
        displayName = symbol.display,
        price = lastPrice,
        changePercent = priceChangePercent,
        priceFormatted = formatPrice(lastPrice),
        changePercentFormatted = formatPercent(priceChangePercent),
        isPositiveChange = priceChangePercent.signum() >= 0,
        direction = direction,
    )

    private fun directionOf(previous: BigDecimal?, current: BigDecimal): PriceDirection = when {
        previous == null -> PriceDirection.NEUTRAL
        current > previous -> PriceDirection.UP
        current < previous -> PriceDirection.DOWN
        else -> PriceDirection.NEUTRAL
    }

    private data class PriceAccumulator(
        val previousPrices: Map<String, BigDecimal> = emptyMap(),
        val rows: List<TickerUi> = emptyList(),
    )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
