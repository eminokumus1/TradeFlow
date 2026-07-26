package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.fake.FakeMarketRepository
import com.eminokumus.tradeflow.fake.FakePortfolioRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * Unit tests for the one use case that carries real logic: validate → execute → persist.
 * BigDecimal comparisons use `compareTo` (not `equals`) so scale differences (`5000` vs `5000.0`)
 * don't fail the assertion.
 */
class ExecuteBuyOrderUseCaseTest {

    private val symbol = CoinSymbol("BTCUSDT")

    @Test
    fun `sufficient funds - executes, records order, and deducts balance`() = runTest {
        val market = FakeMarketRepository()
        val portfolio = FakePortfolioRepository(Amount(BigDecimal("10000")))
        val useCase = ExecuteBuyOrderUseCase(market, portfolio)

        val order = useCase(symbol, quantity = BigDecimal("0.1"), price = BigDecimal("50000"))

        assertEquals(1, market.executeOrderCallCount)
        assertEquals(1, portfolio.recordedOrders.size)
        assertEquals(0, order.totalCost.value.compareTo(BigDecimal("5000")))
        assertEquals(0, portfolio.getBalance().value.compareTo(BigDecimal("5000"))) // 10000 - 5000
    }

    @Test
    fun `insufficient funds - throws and never hits the network or DB`() = runTest {
        val market = FakeMarketRepository()
        val portfolio = FakePortfolioRepository(Amount(BigDecimal("100")))
        val useCase = ExecuteBuyOrderUseCase(market, portfolio)

        val result = runCatching { useCase(symbol, BigDecimal("0.1"), BigDecimal("50000")) }

        assertTrue(result.exceptionOrNull() is InsufficientFundsException)
        assertEquals(0, market.executeOrderCallCount) // fail fast: no POST
        assertTrue(portfolio.recordedOrders.isEmpty())
    }

    @Test
    fun `non-positive quantity - rejected before any side effects`() = runTest {
        val market = FakeMarketRepository()
        val portfolio = FakePortfolioRepository()
        val useCase = ExecuteBuyOrderUseCase(market, portfolio)

        val result = runCatching { useCase(symbol, BigDecimal.ZERO, BigDecimal("50000")) }

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals(0, market.executeOrderCallCount)
        assertTrue(portfolio.recordedOrders.isEmpty())
    }
}
