package com.eminokumus.tradeflow.presentation.portfolio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.ui.theme.LossRed
import com.eminokumus.tradeflow.ui.theme.ProfitGreen
import com.eminokumus.tradeflow.ui.theme.TradeFlowTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun OrdersAndPortfolioScreen(
    modifier: Modifier = Modifier,
    viewModel: PortfolioViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PortfolioContent(uiState = uiState, onReset = viewModel::reset, modifier = modifier)
}

@Composable
private fun PortfolioContent(
    uiState: PortfolioUiState,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    if (showResetDialog) {
        ResetConfirmDialog(
            onConfirm = {
                showResetDialog = false
                onReset()
            },
            onDismiss = { showResetDialog = false },
        )
    }

    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // The body reads as a list of sections. Each section is a LazyListScope extension (below) —
    // NOT a @Composable — because it calls item()/items(); only the lambdas inside are composable.
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "balance") {
            BalanceCard(
                balanceFormatted = uiState.balanceFormatted,
                onResetClick = { showResetDialog = true },
            )
        }
        assetsSection(uiState.assets)
        item(key = "section-gap") { Spacer(Modifier.height(24.dp)) }
        ordersSection(uiState.orders)
    }
}

@Composable
private fun ResetConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset portfolio?") },
        text = { Text("This clears all orders and resets your balance to $10,000.") },
        // Destructive confirmation: the safe action (Cancel) is the emphasized/filled primary button,
        // and the destructive action (Reset) is a low-emphasis text button in the error color — so it
        // takes a deliberate choice to wipe data, not an autopilot tap on the prominent button.
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Reset")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun LazyListScope.assetsSection(assets: ImmutableList<AssetUi>) {
    item(key = "assets-header") { SectionHeader("Your assets") }
    if (assets.isEmpty()) {
        item(key = "assets-empty") { EmptyRow("No assets yet — buy a coin to start.") }
    } else {
        items(assets, key = { it.symbol.value }, contentType = { "asset" }) { asset ->
            AssetRow(asset)
            HorizontalDivider()
        }
    }
}

private fun LazyListScope.ordersSection(orders: ImmutableList<OrderUi>) {
    item(key = "orders-header") { SectionHeader("Order history") }
    if (orders.isEmpty()) {
        item(key = "orders-empty") { EmptyRow("No orders yet.") }
    } else {
        items(orders, key = { it.id }, contentType = { "order" }) { order ->
            OrderRow(order)
            HorizontalDivider()
        }
    }
}

@Composable
private fun BalanceCard(
    balanceFormatted: String,
    onResetClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Available balance",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = balanceFormatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onResetClick) { Text("Reset") }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun AssetRow(asset: AssetUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(asset.base, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = asset.quantityFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(asset.marketValueFormatted, style = MaterialTheme.typography.titleMedium)
            Text(
                text = asset.profitLossFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = if (asset.isProfit) ProfitGreen else LossRed,
            )
        }
    }
}

@Composable
private fun OrderRow(order: OrderUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("BUY ${order.symbolBase}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = order.timestampFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(order.totalCostFormatted, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${order.quantityFormatted} @ ${order.priceFormatted}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyRow(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Preview
@Composable
private fun PortfolioContentPreview() {
    TradeFlowTheme {
        Surface {
            PortfolioContent(
                uiState = PortfolioUiState(
                    balanceFormatted = "$10,000.00",
                    assets = persistentListOf(
                        AssetUi(
                            symbol = CoinSymbol("BTCUSDT"),
                            base = "BTC",
                            quantityFormatted = "0.05 BTC",
                            marketValueFormatted = "$3,250.00",
                            profitLossFormatted = "+$250.00 (8.33%)",
                            isProfit = true,
                        ),
                        AssetUi(
                            symbol = CoinSymbol("ETHUSDT"),
                            base = "ETH",
                            quantityFormatted = "1.2 ETH",
                            marketValueFormatted = "$3,600.00",
                            profitLossFormatted = "-$120.00 (3.23%)",
                            isProfit = false,
                        ),
                    ),
                    orders = persistentListOf(
                        OrderUi(
                            id = 1L,
                            symbolBase = "BTC",
                            displayName = "BTC/USDT",
                            quantityFormatted = "0.05",
                            priceFormatted = "$60,000.00",
                            totalCostFormatted = "$3,000.00",
                            timestampFormatted = "Jul 25, 14:32",
                        ),
                        OrderUi(
                            id = 2L,
                            symbolBase = "ETH",
                            displayName = "ETH/USDT",
                            quantityFormatted = "1.2",
                            priceFormatted = "$3,100.00",
                            totalCostFormatted = "$3,720.00",
                            timestampFormatted = "Jul 25, 15:10",
                        ),
                    ),
                    isLoading = false,
                ),
                onReset = {},
            )
        }
    }
}
