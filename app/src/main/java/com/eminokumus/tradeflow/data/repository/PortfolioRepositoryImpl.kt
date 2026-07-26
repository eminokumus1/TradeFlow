package com.eminokumus.tradeflow.data.repository

import androidx.room.withTransaction
import com.eminokumus.tradeflow.data.local.TradeFlowDatabase
import com.eminokumus.tradeflow.data.local.dao.BalanceDao
import com.eminokumus.tradeflow.data.local.dao.OrderDao
import com.eminokumus.tradeflow.data.mapper.toDomain
import com.eminokumus.tradeflow.data.mapper.toEntity
import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implements [PortfolioRepository] over Room. Reads are reactive [Flow]s; the write is atomic.
 */
@Singleton
class PortfolioRepositoryImpl @Inject constructor(
    private val database: TradeFlowDatabase,
    private val balanceDao: BalanceDao,
    private val orderDao: OrderDao,
) : PortfolioRepository {

    override fun observeBalance(): Flow<Amount> =
        balanceDao.observeBalance().map { Amount(it ?: BigDecimal.ZERO) }

    override fun observeOrders(): Flow<List<Order>> =
        orderDao.observeOrders().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getBalance(): Amount =
        Amount(balanceDao.getBalance() ?: BigDecimal.ZERO)

    /**
     * Deducts the order cost and inserts the order in a **single Room transaction**: either both
     * writes commit or neither does. `withTransaction` (room-ktx) makes the suspend block atomic —
     * if the insert throws, the balance update rolls back with it. Fund validation is the use
     * case's job (single-writer app, so no check-then-act race here).
     */
    override suspend fun recordOrder(order: Order) {
        database.withTransaction {
            val current = balanceDao.getBalance() ?: BigDecimal.ZERO
            balanceDao.updateBalance(current - order.totalCost.value)
            orderDao.insert(order.toEntity())
        }
    }

    override suspend fun reset() {
        // Clear orders and restore the starting balance atomically — both or neither.
        database.withTransaction {
            orderDao.deleteAll()
            balanceDao.updateBalance(STARTING_BALANCE)
        }
    }

    private companion object {
        // Matches the seed inserted in DatabaseModule on first launch.
        val STARTING_BALANCE: BigDecimal = BigDecimal("10000")
    }
}
