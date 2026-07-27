package com.eminokumus.tradeflow.domain.model

/** Direction of the most recent price change for a ticker, used to drive the green/red flash animation. */
enum class PriceDirection {
    UP,
    DOWN,
    NEUTRAL,
}
