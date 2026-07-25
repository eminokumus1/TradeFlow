package com.eminokumus.tradeflow.domain.usecase

import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Streams the curated live tickers for the market screen.
 *
 * This is a thin pass-through today. It earns its place as a stable domain entry point the
 * ViewModel depends on (not the repository directly) and the natural home for any future
 * cross-cutting logic (e.g. merging a favourites flow). `operator fun invoke` lets callers write
 * `observePrices()`.
 */
class ObservePricesUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
) {
    operator fun invoke(): Flow<List<Ticker>> = marketRepository.observePrices()
}
