package com.eminokumus.tradeflow.presentation.detail

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.eminokumus.tradeflow.core.util.formatUsd
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.presentation.common.UiEvent
import com.eminokumus.tradeflow.ui.theme.LossRed
import com.eminokumus.tradeflow.ui.theme.ProfitGreen
import com.eminokumus.tradeflow.ui.theme.TradeFlowTheme
import java.math.BigDecimal

@Composable
fun CoinDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CoinDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Single-consumer one-shot events. repeatOnLifecycle + the Channel's buffer mean events fired
    // while backgrounded are delivered once on return — never lost, never replayed on rotation.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is UiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    UiEvent.NavigateBack -> onNavigateBack()
                }
            }
        }
    }

    CoinDetailContent(
        uiState = uiState,
        onBack = onNavigateBack,
        onQuantityChange = viewModel::onQuantityChange,
        onBuyClick = viewModel::onBuyClick,
        onToggleMockFailure = viewModel::toggleMockStatsFailure,
        onRetryStats = viewModel::retryStats,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CoinDetailContent(
    uiState: CoinDetailUiState,
    onBack: () -> Unit,
    onQuantityChange: (String) -> Unit,
    onBuyClick: () -> Unit,
    onToggleMockFailure: () -> Unit,
    onRetryStats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.displayName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PriceHeader(uiState)
            StatsSection(uiState = uiState, onRetry = onRetryStats)
            MockFailureToggle(enabled = uiState.mockStatsFailure, onToggle = onToggleMockFailure)
            TradePanel(
                uiState = uiState,
                onQuantityChange = onQuantityChange,
                onBuyClick = onBuyClick,
            )
        }
    }
}

@Composable
private fun PriceHeader(uiState: CoinDetailUiState) {
    Column {
        Text(
            text = uiState.priceFormatted,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
        if (uiState.changePercentFormatted.isNotEmpty()) {
            Text(
                text = "${uiState.changePercentFormatted} (24h)",
                style = MaterialTheme.typography.titleMedium,
                color = if (uiState.isPositiveChange) ProfitGreen else LossRed,
            )
        }
    }
}

@Composable
private fun StatsSection(uiState: CoinDetailUiState, onRetry: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("24h statistics", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(12.dp))
            when {
                uiState.isStatsLoading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                }

                uiState.statsError || uiState.stats == null -> {
                    Text(
                        text = "Couldn't load 24h stats.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onRetry) { Text("Retry") }
                }

                else -> {
                    StatRow("24h High", uiState.stats.highFormatted)
                    StatRow("24h Low", uiState.stats.lowFormatted)
                    StatRow("24h Volume", uiState.stats.volumeFormatted)
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MockFailureToggle(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Simulate stats failure (demo)",
            style = MaterialTheme.typography.bodyMedium,
        )
        Switch(checked = enabled, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun TradePanel(
    uiState: CoinDetailUiState,
    onQuantityChange: (String) -> Unit,
    onBuyClick: () -> Unit,
) {
    val estimatedCost = remember(uiState.quantityInput, uiState.price) {
        val quantity = uiState.quantityInput.toBigDecimalOrNull()
        val price = uiState.price
        if (quantity != null && quantity > BigDecimal.ZERO && price != null) {
            formatUsd(quantity.multiply(price))
        } else {
            null
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatRow("Available", uiState.availableBalanceFormatted)

            OutlinedTextField(
                value = uiState.quantityInput,
                onValueChange = onQuantityChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Quantity (${uiState.symbol.base})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )

            if (estimatedCost != null) {
                StatRow("Estimated cost", estimatedCost)
            }

            Button(
                onClick = onBuyClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSubmitting && uiState.price != null && uiState.quantityInput.isNotBlank(),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("BUY ${uiState.symbol.base}")
                }
            }
        }
    }
}

@Preview
@Composable
private fun CoinDetailContentPreview() {
    TradeFlowTheme {
        Surface {
            CoinDetailContent(
                uiState = CoinDetailUiState(
                    symbol = CoinSymbol("BTCUSDT"),
                    displayName = "BTC/USDT",
                    price = BigDecimal("64000"),
                    priceFormatted = "$64,000.00",
                    changePercentFormatted = "+2.34%",
                    isPositiveChange = true,
                    stats = MarketStatsUi(
                        highFormatted = "$65,200.00",
                        lowFormatted = "$62,800.00",
                        volumeFormatted = "$1.25B",
                    ),
                    isStatsLoading = false,
                    quantityInput = "0.05",
                    availableBalanceFormatted = "$10,000.00",
                ),
                onBack = {},
                onQuantityChange = {},
                onBuyClick = {},
                onToggleMockFailure = {},
                onRetryStats = {},
            )
        }
    }

}

