package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Executes a BUY order: validate → place the trade (network) → persist atomically.
 *
 * This is where a use case earns its keep: it orchestrates **two** repositories and enforces a rule
 * that belongs to neither individually.
 *  1. Validate inputs and that the balance covers `cost = price × quantity` — **fail fast, before
 *     any network call**.
 *  2. [MarketRepository.executeOrder] — the real POST (Idempotency-Key + body logging fire here).
 *  3. [PortfolioRepository.recordOrder] — atomically deduct the balance and store the order.
 *
 * Trade-off worth raising in review: steps 2–3 are a dual-write across two systems (network + DB).
 * If the POST succeeds but the local persist throws, they diverge. In a real system the server is the
 * source of truth and you'd reconcile on next sync; for this single-user mock the window is acceptable.
 */
class ExecuteBuyOrderUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
    private val portfolioRepository: PortfolioRepository,
) {
    /**
     * @throws IllegalArgumentException if [quantity] or [price] is not positive.
     * @throws InsufficientFundsException if the balance can't cover the order.
     */
    suspend operator fun invoke(
        symbol: CoinSymbol,
        quantity: BigDecimal,
        price: BigDecimal,
    ): Order {
        require(quantity > BigDecimal.ZERO) { "Quantity must be greater than zero" }
        require(price > BigDecimal.ZERO) { "Price must be greater than zero" }

        val cost = Amount(price.multiply(quantity))
        val balance = portfolioRepository.getBalance()
        if (balance < cost) {
            throw InsufficientFundsException(required = cost, available = balance)
        }

        val order = marketRepository.executeOrder(symbol, quantity, price)
        portfolioRepository.recordOrder(order)
        return order
    }
}
