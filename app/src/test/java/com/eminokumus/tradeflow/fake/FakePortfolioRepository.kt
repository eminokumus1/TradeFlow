package com.eminokumus.tradeflow.fake

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.math.BigDecimal

/**
 * Hand-written fake of [PortfolioRepository]. Backed by in-memory [MutableStateFlow]s so reads are
 * reactive (like Room) and [recordOrder] deducts the balance + appends the order atomically enough
 * for a single-threaded test.
 */
class FakePortfolioRepository(
    initialBalance: Amount = Amount(BigDecimal("10000")),
) : PortfolioRepository {

    private val balanceState = MutableStateFlow(initialBalance)
    private val ordersState = MutableStateFlow<List<Order>>(emptyList())

    val recordedOrders: List<Order> get() = ordersState.value

    override fun observeBalance(): Flow<Amount> = balanceState

    override fun observeOrders(): Flow<List<Order>> = ordersState

    override suspend fun getBalance(): Amount = balanceState.value

    override suspend fun recordOrder(order: Order) {
        balanceState.value = balanceState.value - order.totalCost
        ordersState.value = ordersState.value + order
    }

    override suspend fun reset() {
        balanceState.value = Amount(BigDecimal("10000"))
        ordersState.value = emptyList()
    }
}
