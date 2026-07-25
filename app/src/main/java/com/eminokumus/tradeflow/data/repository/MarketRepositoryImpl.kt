package com.eminokumus.tradeflow.data.repository

import com.eminokumus.tradeflow.core.di.ExecutionUrl
import com.eminokumus.tradeflow.data.mapper.toDomain
import com.eminokumus.tradeflow.data.remote.rest.MarketApi
import com.eminokumus.tradeflow.data.remote.rest.dto.OrderRequestDto
import com.eminokumus.tradeflow.data.remote.ws.MarketSymbols
import com.eminokumus.tradeflow.data.remote.ws.PriceWebSocketClient
import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.MarketStats
import com.eminokumus.tradeflow.domain.model.Order
import com.eminokumus.tradeflow.domain.model.Ticker
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningFold
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implements [MarketRepository] by composing the WebSocket price stream, the REST API, and the
 * (mock) execution endpoint. Sharing across collectors is left to the ViewModel (`stateIn`).
 */
@Singleton
class MarketRepositoryImpl @Inject constructor(
    private val webSocketClient: PriceWebSocketClient,
    private val marketApi: MarketApi,
    @ExecutionUrl private val executionUrl: String,
) : MarketRepository {

    /**
     * Accumulates per-frame updates into a stable, ordered snapshot.
     *
     * Each `!ticker@arr` frame carries only the symbols that changed in the last second, so we
     * `runningFold` the latest value per symbol into an immutable map, then project it in
     * [MarketSymbols.ALL] order. Result: a stable 24-row list (no flicker or reordering as
     * individual symbols tick), which is exactly what stable `LazyColumn` keys want. The initial
     * empty snapshot from `runningFold`'s seed is filtered out.
     */
    override fun observePrices(): Flow<List<Ticker>> =
        webSocketClient.priceStream()
            .runningFold(emptyMap<String, Ticker>()) { latest, frame ->
                latest + frame.associate { it.symbol to it.toDomain() }
            }
            .map { latest -> MarketSymbols.ALL.mapNotNull { latest[it] } }
            .filter { it.isNotEmpty() }

    override suspend fun getMarketStats(symbol: CoinSymbol): MarketStats =
        marketApi.get24hStats(symbol.value).toDomain()

    override suspend fun executeOrder(
        symbol: CoinSymbol,
        quantity: BigDecimal,
        price: BigDecimal,
    ): Order {
        val request = OrderRequestDto(
            symbol = symbol.value,
            side = "BUY",
            quantity = quantity.toPlainString(),
            price = price.toPlainString(),
        )
        // Real POST through OkHttp — the IdempotencyKeyInterceptor + body logging fire here.
        marketApi.executeOrder(executionUrl, request)

        return Order(
            id = 0L, // Room assigns the real id on insert.
            symbol = symbol,
            quantity = quantity,
            price = price,
            totalCost = Amount(price.multiply(quantity)),
            timestampMillis = System.currentTimeMillis(),
        )
    }
}
