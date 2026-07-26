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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eminokumus.tradeflow.ui.theme.LossRed
import com.eminokumus.tradeflow.ui.theme.ProfitGreen
import kotlinx.collections.immutable.ImmutableList

@Composable
fun OrdersAndPortfolioScreen(
    modifier: Modifier = Modifier,
    viewModel: PortfolioViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PortfolioContent(uiState = uiState, modifier = modifier)
}

@Composable
private fun PortfolioContent(
    uiState: PortfolioUiState,
    modifier: Modifier = Modifier,
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // The body reads as a list of sections. Each section is a LazyListScope extension (below) —
    // NOT a @Composable — because it calls item()/items(); only the lambdas inside are composable.
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "balance") { BalanceCard(uiState.balanceFormatted) }
        assetsSection(uiState.assets)
        item(key = "section-gap") { Spacer(Modifier.height(24.dp)) }
        ordersSection(uiState.orders)
    }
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
private fun BalanceCard(balanceFormatted: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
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
