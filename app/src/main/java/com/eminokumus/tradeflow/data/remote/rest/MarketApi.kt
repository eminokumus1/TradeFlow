package com.eminokumus.tradeflow.data.remote.rest

import com.eminokumus.tradeflow.data.remote.rest.dto.MarketStatsDto
import com.eminokumus.tradeflow.data.remote.rest.dto.OrderRequestDto
import com.eminokumus.tradeflow.data.remote.rest.dto.OrderResponseDto
import com.eminokumus.tradeflow.data.remote.rest.dto.PriceDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Retrofit REST surface for transactional/market operations.
 *
 * The base URL (Binance) is set on the Retrofit instance; the execution POST uses an absolute
 * [Url] (the httpbin mock) so a single Retrofit can serve both hosts without a second instance.
 * `suspend` functions integrate directly with coroutines — no callbacks or `Call<T>` wrappers.
 */
interface MarketApi {

    /** 24-hour rolling-window statistics for one symbol. */
    @GET("api/v3/ticker/24hr")
    suspend fun get24hStats(@Query("symbol") symbol: String): MarketStatsDto

    /**
     * One-time current-price snapshot for several symbols in a **single** request (portfolio
     * valuation; no live stream). [symbols] is Binance's JSON-array query format, e.g.
     * `["BTCUSDT","ETHUSDT"]` (Retrofit/OkHttp URL-encode it; the exchange accepts either form).
     */
    @GET("api/v3/ticker/price")
    suspend fun getPrices(@Query("symbols") symbols: String): List<PriceDto>

    /**
     * Mock trade execution. The `Idempotency-Key` header is injected by
     * [IdempotencyKeyInterceptor]; [OrderResponseDto] echoes the body + headers for the demo.
     *
     * @param url absolute execution endpoint (the httpbin echo).
     */
    @POST
    suspend fun executeOrder(
        @Url url: String,
        @Body body: OrderRequestDto,
    ): OrderResponseDto
}
