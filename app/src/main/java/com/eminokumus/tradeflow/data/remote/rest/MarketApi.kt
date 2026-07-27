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

/** Retrofit REST surface for transactional/market operations. */
interface MarketApi {

    /** 24-hour rolling-window statistics for one symbol. */
    @GET("api/v3/ticker/24hr")
    suspend fun get24hStats(@Query("symbol") symbol: String): MarketStatsDto

    /**
     * One-time current-price snapshot for several symbols in a single request (portfolio valuation).
     * [symbols] uses Binance's JSON-array query format, e.g. `["BTCUSDT","ETHUSDT"]`.
     */
    @GET("api/v3/ticker/price")
    suspend fun getPrices(@Query("symbols") symbols: String): List<PriceDto>

    /**
     * Mock trade execution; the `Idempotency-Key` header is injected by [IdempotencyKeyInterceptor].
     *
     * @param url absolute execution endpoint (the httpbin echo).
     */
    @POST
    suspend fun executeOrder(
        @Url url: String,
        @Body body: OrderRequestDto,
    ): OrderResponseDto
}
