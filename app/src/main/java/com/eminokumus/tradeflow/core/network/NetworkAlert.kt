package com.eminokumus.tradeflow.core.network

/** A connectivity alert broadcast on [NetworkEventBus] and rendered as the market-screen banner. */
sealed interface NetworkAlert {
    /** The price stream is opening / reconnecting. */
    data object Connecting : NetworkAlert

    /** The price stream is live. */
    data object Connected : NetworkAlert

    /** The price stream dropped; [reason] is a short human-readable cause for the banner. */
    data class Disconnected(val reason: String) : NetworkAlert
}
