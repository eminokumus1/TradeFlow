package com.eminokumus.tradeflow.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.eminokumus.tradeflow.core.util.formatCompactUsd
import com.eminokumus.tradeflow.core.util.formatPercent
import com.eminokumus.tradeflow.core.util.formatPrice
import com.eminokumus.tradeflow.core.util.formatUsd
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.usecase.ExecuteBuyOrderUseCase
import com.eminokumus.tradeflow.domain.usecase.GetMarketStatsUseCase
import com.eminokumus.tradeflow.domain.usecase.InsufficientFundsException
import com.eminokumus.tradeflow.domain.usecase.ObserveBalanceUseCase
import com.eminokumus.tradeflow.domain.usecase.ObservePricesUseCase
import com.eminokumus.tradeflow.presentation.common.UiEvent
import com.eminokumus.tradeflow.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import java.io.IOException
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Drives the coin detail screen: live price (WebSocket), 24h stats (REST), and the BUY flow.
 */
@HiltViewModel
class CoinDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observePrices: ObservePricesUseCase,
    private val getMarketStats: GetMarketStatsUseCase,
    private val observeBalance: ObserveBalanceUseCase,
    private val executeBuyOrder: ExecuteBuyOrderUseCase,
) : ViewModel() {

    // Type-safe route arg: no manual bundle key parsing.
    private val symbol: CoinSymbol = CoinSymbol(savedStateHandle.toRoute<Route.CoinDetail>().symbol)

    private val _uiState = MutableStateFlow(
        CoinDetailUiState(symbol = symbol, displayName = symbol.display),
    )
    val uiState: StateFlow<CoinDetailUiState> = _uiState.asStateFlow()

    // Single-consumer one-shot events (toast + navigate back). Channel, not SharedFlow: each event
    // is delivered once and not replayed on config change. BUFFERED so events emitted while the UI
    // is briefly not collecting (e.g. rotation) are queued, not dropped.
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        observeBalanceUpdates()
        loadPriceAndStats()
    }

    private fun observeBalanceUpdates() {
        viewModelScope.launch {
            observeBalance().collect { balance ->
                _uiState.update { it.copy(availableBalanceFormatted = formatUsd(balance.value)) }
            }
        }
    }

    /**
     * Loads the live price and 24h stats **in parallel inside a [supervisorScope]**.
     *
     * The price stream is the critical child; the stats fetch is non-critical. Because this is a
     * *supervisor* scope, a stats failure (real, or the [CoinDetailUiState.mockStatsFailure] toggle)
     * surfaces as an error state **without cancelling the price child** — with a plain
     * `coroutineScope`, the failed `async` would tear the price collection down with it.
     */
    private fun loadPriceAndStats() {
        loadJob?.cancel() // cancel a previous load so we don't double-collect the price stream
        loadJob = viewModelScope.launch {
            supervisorScope {
                launch { collectLivePrice() }                 // critical, long-running child
                _uiState.update { it.copy(isStatsLoading = true, statsError = false) }
                val statsDeferred = async { fetchStats() }    // non-critical, runs in parallel
                applyStats(runCatching { statsDeferred.await() })
            }
        }
    }

    private suspend fun collectLivePrice() {
        observePrices()
            .mapNotNull { snapshot -> snapshot.find { it.symbol == symbol } }
            .collect { ticker ->
                _uiState.update {
                    it.copy(
                        price = ticker.lastPrice,
                        priceFormatted = formatPrice(ticker.lastPrice),
                        changePercentFormatted = formatPercent(ticker.priceChangePercent),
                        isPositiveChange = ticker.priceChangePercent.signum() >= 0,
                    )
                }
            }
    }

    private suspend fun fetchStats(): MarketStats {
        if (_uiState.value.mockStatsFailure) {
            throw IOException("Mock stats failure (interview demo)")
        }
        return getMarketStats(symbol)
    }

    private fun applyStats(result: Result<MarketStats>) {
        _uiState.update { state ->
            result.fold(
                onSuccess = { stats -> state.copy(stats = stats.toUi(), isStatsLoading = false, statsError = false) },
                onFailure = { state.copy(stats = null, isStatsLoading = false, statsError = true) },
            )
        }
    }

    fun retryStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isStatsLoading = true, statsError = false) }
            applyStats(runCatching { fetchStats() })
        }
    }

    /**
     * Interview demo: flip the failure toggle and **re-run the whole parallel load** so the
     * `supervisorScope` is genuinely exercised — the stats `async` fails inside the scope while the
     * sibling price `launch` restarts and keeps streaming. (Re-running `loadPriceAndStats`, not just
     * `retryStats`, is what actually demonstrates the isolation.)
     */
    fun toggleMockStatsFailure() {
        _uiState.update { it.copy(mockStatsFailure = !it.mockStatsFailure) }
        loadPriceAndStats()
    }

    fun onQuantityChange(input: String) {
        _uiState.update { it.copy(quantityInput = input) }
    }

    fun onBuyClick() {
        val state = _uiState.value
        val quantity = state.quantityInput.toBigDecimalOrNull()
        val price = state.price

        if (quantity == null || quantity <= BigDecimal.ZERO) {
            sendEvent(UiEvent.ShowToast("Enter a valid quantity"))
            return
        }
        if (price == null) {
            sendEvent(UiEvent.ShowToast("Waiting for live price…"))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = runCatching { executeBuyOrder(symbol, quantity, price) }
            _uiState.update { it.copy(isSubmitting = false) }
            result.fold(
                onSuccess = { order ->
                    _events.send(UiEvent.ShowToast("Bought ${order.quantity.toPlainString()} ${symbol.base}"))
                    _events.send(UiEvent.NavigateBack)
                },
                onFailure = { error -> _events.send(UiEvent.ShowToast(errorMessage(error))) },
            )
        }
    }

    private fun sendEvent(event: UiEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    private fun errorMessage(error: Throwable): String = when (error) {
        is InsufficientFundsException -> "Insufficient funds for this order"
        else -> error.message ?: "Order failed, please try again"
    }

    private fun MarketStats.toUi() = MarketStatsUi(
        highFormatted = formatPrice(highPrice),
        lowFormatted = formatPrice(lowPrice),
        volumeFormatted = formatCompactUsd(quoteVolume),
    )
}
