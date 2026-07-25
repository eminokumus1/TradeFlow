package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import javax.inject.Inject

/** Fetches 24-hour market stats for a coin (one-shot REST call). */
class GetMarketStatsUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
) {
    suspend operator fun invoke(symbol: CoinSymbol): MarketStats =
        marketRepository.getMarketStats(symbol)
}
