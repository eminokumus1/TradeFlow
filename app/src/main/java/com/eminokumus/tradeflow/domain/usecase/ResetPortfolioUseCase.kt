package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import javax.inject.Inject

/** Resets the paper-trading simulation: clears orders and restores the starting balance. */
class ResetPortfolioUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
) {
    suspend operator fun invoke() = portfolioRepository.reset()
}
