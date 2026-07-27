package com.eminokumus.tradeflow.presentation.navigation

import kotlinx.serialization.Serializable

/** Type-safe navigation destinations (Navigation Compose type-safe API). */
sealed interface Route {

    @Serializable
    data object Market : Route

    @Serializable
    data object Portfolio : Route

    /** @param symbol the trading pair to show, e.g. "BTCUSDT". */
    @Serializable
    data class CoinDetail(val symbol: String) : Route
}
