package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Streams the curated live tickers for the market screen. */
class ObservePricesUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
) {
    operator fun invoke(): Flow<List<Ticker>> = marketRepository.observePrices()
}
