package com.eminokumus.tradeflow.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.eminokumus.tradeflow.presentation.market.MarketWatchScreen

/**
 * The app's single NavHost, using the type-safe Navigation Compose API — destinations are
 * `@Serializable` [Route] types, so navigation args are compile-time checked.
 *
 * The bottom bar is shown only on the two top-level destinations; Coin Detail is pushed on top and
 * hides it. The three destinations here are placeholders — D2–D4 swap in the real screens.
 */
@Composable
fun TradeFlowNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination
    val showBottomBar = TopLevelDestination.entries.any { dest ->
        currentDestination?.hierarchy?.any { it.hasRoute(dest.route::class) } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { dest ->
                        val selected =
                            currentDestination?.hierarchy?.any { it.hasRoute(dest.route::class) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    // One instance per tab; save & restore each tab's back stack.
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Market,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Route.Market> {
                MarketWatchScreen(
                    onCoinClick = { symbol -> navController.navigate(Route.CoinDetail(symbol.value)) },
                )
            }
            composable<Route.CoinDetail> { entry ->
                val route = entry.toRoute<Route.CoinDetail>()
                PlaceholderScreen(
                    title = "Detail: ${route.symbol}",
                    onBack = navController::popBackStack,
                )
            }
            composable<Route.Portfolio> {
                PlaceholderScreen(title = "Portfolio")
            }
        }
    }
}

/** Bottom-bar (top-level) destinations. Coin Detail is pushed on top and is intentionally absent. */
private enum class TopLevelDestination(
    val route: Route,
    val label: String,
    val icon: ImageVector,
) {
    Market(Route.Market, "Market", Icons.AutoMirrored.Filled.List),
    Portfolio(Route.Portfolio, "Portfolio", Icons.Default.AccountCircle),
}

@Composable
private fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onOpenDetail: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        if (onOpenDetail != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onOpenDetail) { Text("Open BTC detail") }
        }
        if (onBack != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text("Back") }
        }
    }
}
