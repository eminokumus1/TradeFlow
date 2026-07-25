package com.eminokumus.tradeflow.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations (Navigation Compose type-safe API).
 *
 * Each destination is a `@Serializable` type and arguments are plain constructor properties — so the
 * compiler checks navigation calls, and there are no string route templates or manually parsed
 * bundle keys to get wrong.
 */
sealed interface Route {

    @Serializable
    data object Market : Route

    @Serializable
    data object Portfolio : Route

    /** @param symbol the trading pair to show, e.g. "BTCUSDT". */
    @Serializable
    data class CoinDetail(val symbol: String) : Route
}
