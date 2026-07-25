package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Reactive USDT balance for the portfolio screen. */
class ObserveBalanceUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
) {
    operator fun invoke(): Flow<Amount> = portfolioRepository.observeBalance()
}
