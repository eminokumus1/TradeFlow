package com.eminokumus.tradeflow.data.repository

import android.util.Log
import com.eminokumus.tradeflow.core.di.ApplicationScope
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.shareIn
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
    @ApplicationScope private val appScope: CoroutineScope,
) : MarketRepository {

    /**
     * A single **hot** price stream shared across all collectors (market list + coin detail), so
     * there is exactly ONE WebSocket no matter how many screens observe. As a cold flow this would
     * otherwise re-run per collector and open a socket each time.
     *
     * - Each combined-stream frame carries one symbol; `runningFold` merges the latest value per
     *   symbol into an immutable map, projected in [MarketSymbols.ALL] order → a stable 24-row list.
     * - `shareIn(WhileSubscribed(5s))` opens the socket on the first subscriber and closes it 5s
     *   after the last leaves; the grace bridges rotation and market↔detail navigation.
     * - `replay = 1` hands a late/returning subscriber the latest snapshot immediately.
     */
    private val prices: Flow<List<Ticker>> =
        webSocketClient.priceStream()
            .retry { cause ->
                Log.w(TAG, "Price stream failed; reconnecting in ${RECONNECT_DELAY_MS}ms", cause)
                delay(RECONNECT_DELAY_MS)
                true
            }
            .runningFold(emptyMap<String, Ticker>()) { latest, frame ->
                latest + frame.associate { it.symbol to it.toDomain() }
            }
            .map { latest -> MarketSymbols.ALL.mapNotNull { latest[it] } }
            .filter { it.isNotEmpty() }
            .catch { cause ->
                Log.e(TAG, "Price stream stopped unexpectedly", cause)
            }
            .shareIn(appScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override fun observePrices(): Flow<List<Ticker>> = prices

    override suspend fun getMarketStats(symbol: CoinSymbol): MarketStats =
        marketApi.get24hStats(symbol.value).toDomain()

    override suspend fun getPrices(symbols: List<CoinSymbol>): Map<CoinSymbol, BigDecimal> {
        if (symbols.isEmpty()) return emptyMap()
        // separator = "," (not the default ", ") — Binance's symbols regex forbids the space.
        val symbolsParam = symbols.joinToString(separator = ",", prefix = "[", postfix = "]") { "\"${it.value}\"" }
        return runCatching {
            marketApi.getPrices(symbolsParam)
                .associate { CoinSymbol(it.symbol) to BigDecimal(it.price) }
        }.onFailure { Log.w(TAG, "Price snapshot failed for $symbolsParam", it) }
            .getOrDefault(emptyMap())
    }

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

    private companion object {
        const val TAG = "MarketRepository"
        const val RECONNECT_DELAY_MS = 3_000L
    }
}
