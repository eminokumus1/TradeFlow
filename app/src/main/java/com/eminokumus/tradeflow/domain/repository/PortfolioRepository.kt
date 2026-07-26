package com.eminokumus.tradeflow.domain.repository

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.Order
import kotlinx.coroutines.flow.Flow

/**
 * Local portfolio state (USDT balance + executed orders), backed by Room. Reads are reactive
 * [Flow]s so the UI updates automatically when the underlying tables change.
 */
interface PortfolioRepository {

    /** Reactive USDT balance ($10,000 by default on first launch). */
    fun observeBalance(): Flow<Amount>

    /** Reactive list of executed orders, newest first. */
    fun observeOrders(): Flow<List<Order>>

    /** Current balance as a one-shot read (used for pre-trade fund validation). */
    suspend fun getBalance(): Amount

    /**
     * Atomically deducts [order]'s total cost from the balance and inserts the order in a single
     * Room transaction — either both happen or neither does.
     */
    suspend fun recordOrder(order: Order)

    /** Simulation reset: clears all orders and restores the starting balance, atomically. */
    suspend fun reset()
}
