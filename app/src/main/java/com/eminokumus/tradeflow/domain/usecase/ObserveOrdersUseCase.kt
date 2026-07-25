package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Reactive stream of executed orders (newest first) for the portfolio screen. */
class ObserveOrdersUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
) {
    operator fun invoke(): Flow<List<Order>> = portfolioRepository.observeOrders()
}
