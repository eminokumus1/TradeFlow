package com.eminokumus.tradeflow.domain.model

/**
 * Direction of the most recent price change for a ticker, used to drive the green/red
 * flash animation. Computed in the presentation layer by comparing an incoming price
 * against the previously displayed one.
 */
enum class PriceDirection {
    UP,
    DOWN,
    NEUTRAL,
}
