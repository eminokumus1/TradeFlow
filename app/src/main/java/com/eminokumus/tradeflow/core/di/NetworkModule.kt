package com.eminokumus.tradeflow.core.di

import com.eminokumus.tradeflow.BuildConfig
import com.eminokumus.tradeflow.data.remote.rest.IdempotencyKeyInterceptor
import com.eminokumus.tradeflow.data.remote.rest.MarketApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Provides the app-wide HTTP stack. All bindings are `@Singleton` — one client, one Retrofit, one
 * Json instance shared across the process.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // Binance payloads carry ~20 fields; we model only what we use.
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            // BODY in debug so the Idempotency-Key header + JSON payloads are visible in Logcat for
            // the demo; silenced in release to avoid leaking request/response bodies to logs.
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    /**
     * A single shared OkHttp client for BOTH Retrofit and the WebSocket (B6). Reusing one client
     * shares the connection pool and dispatcher; a second client just for the socket would waste
     * both. `pingInterval` keeps the long-lived WebSocket connection from being dropped as idle.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        idempotencyKeyInterceptor: IdempotencyKeyInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(idempotencyKeyInterceptor)
        .addInterceptor(loggingInterceptor)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BINANCE_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideMarketApi(retrofit: Retrofit): MarketApi = retrofit.create(MarketApi::class.java)

    /** The mock execution endpoint, read from BuildConfig so it can vary per build. */
    @Provides
    @ExecutionUrl
    fun provideExecutionUrl(): String = BuildConfig.EXECUTION_URL

    private const val BINANCE_BASE_URL = "https://api.binance.com/"
}
