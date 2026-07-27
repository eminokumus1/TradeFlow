package com.eminokumus.tradeflow.presentation.market

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eminokumus.tradeflow.core.network.NetworkAlert
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.PriceDirection
import com.eminokumus.tradeflow.presentation.market.components.CoinSearchBar
import com.eminokumus.tradeflow.presentation.market.components.NetworkBanner
import com.eminokumus.tradeflow.presentation.market.components.SortChips
import com.eminokumus.tradeflow.presentation.market.components.TickerRow
import com.eminokumus.tradeflow.ui.theme.TradeFlowTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.math.BigDecimal

/**
 * Market screen entry point. Collects state lifecycle-aware and delegates rendering to the stateless
 * [MarketWatchContent] (easy to preview/test without a ViewModel).
 */
@Composable
fun MarketWatchScreen(
    onCoinClick: (CoinSymbol) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MarketWatchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val networkAlert by viewModel.networkAlert.collectAsStateWithLifecycle()

    MarketWatchContent(
        uiState = uiState,
        networkAlert = networkAlert,
        onQueryChange = viewModel::onQueryChange,
        onSortChange = viewModel::onSortChange,
        onCoinClick = onCoinClick,
        modifier = modifier,
    )
}

@Composable
private fun MarketWatchContent(
    uiState: MarketUiState,
    networkAlert: NetworkAlert?,
    onQueryChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onCoinClick: (CoinSymbol) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NetworkBanner(alert = networkAlert)
        CoinSearchBar(query = uiState.query, onQueryChange = onQueryChange)
        SortChips(selected = uiState.sortOption, onSortChange = onSortChange)
        when {
            uiState.isLoading -> LoadingState()
            uiState.tickers.isEmpty() -> EmptyState(query = uiState.query)
            else -> {
                MarketListHeader()
                TickerList(
                    tickers = uiState.tickers,
                    query = uiState.query,
                    sortOption = uiState.sortOption,
                    onCoinClick = onCoinClick,
                )
            }
        }
    }
}

/** Column header pinned above the ticker list, aligned to the row padding. */
@Composable
private fun MarketListHeader() {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Coin",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Price",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider()
    }
}

@Composable
private fun TickerList(
    tickers: ImmutableList<TickerUi>,
    query: String,
    sortOption: SortOption,
    onCoinClick: (CoinSymbol) -> Unit,
) {
    val listState = rememberLazyListState()
    // A new search result set should start from the top. Without this, LazyColumn preserves the
    // scroll anchor by key — so after clearing a filter the previously-top coin stays pinned and
    // the rows above it remain scrolled off.
    LaunchedEffect(query, sortOption) { listState.scrollToItem(0) }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(
            items = tickers,
            key = { it.symbol.value },       // stable identity → correct diffing + item state
            contentType = { "ticker" },      // single view type → efficient item reuse
        ) { ticker ->
            // animateItem() smoothly animates a row to its new position when the sort reorders the
            // list (and each tick if sorting by the live 24h % — see the churn note below).
            TickerRow(
                ticker = ticker,
                onClick = { onCoinClick(ticker.symbol) },
                modifier = Modifier.animateItem(),
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(query: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (query.isBlank()) "No market data yet" else "No coins match \"$query\"",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun MarketWatchContentPreview() {
    TradeFlowTheme {
        Surface {
            MarketWatchContent(
                uiState = MarketUiState(
                    tickers = persistentListOf(
                        TickerUi(
                            symbol = CoinSymbol("BTCUSDT"),
                            displayName = "BTC/USDT",
                            price = BigDecimal("64000"),
                            changePercent = BigDecimal("2.34"),
                            priceFormatted = "$64,000.00",
                            changePercentFormatted = "+2.34%",
                            isPositiveChange = true,
                            direction = PriceDirection.UP,
                        ),
                        TickerUi(
                            symbol = CoinSymbol("ETHUSDT"),
                            displayName = "ETH/USDT",
                            price = BigDecimal("3100"),
                            changePercent = BigDecimal("-1.12"),
                            priceFormatted = "$3,100.00",
                            changePercentFormatted = "-1.12%",
                            isPositiveChange = false,
                            direction = PriceDirection.DOWN,
                        ),
                        TickerUi(
                            symbol = CoinSymbol("SOLUSDT"),
                            displayName = "SOL/USDT",
                            price = BigDecimal("145.5"),
                            changePercent = BigDecimal("0.00"),
                            priceFormatted = "$145.50",
                            changePercentFormatted = "0.00%",
                            isPositiveChange = true,
                            direction = PriceDirection.NEUTRAL,
                        ),
                    ),
                    query = "",
                    sortOption = SortOption.RANK,
                    isLoading = false,
                ),
                networkAlert = NetworkAlert.Connected,
                onQueryChange = {},
                onSortChange = {},
                onCoinClick = {},
            )
        }
    }
}
