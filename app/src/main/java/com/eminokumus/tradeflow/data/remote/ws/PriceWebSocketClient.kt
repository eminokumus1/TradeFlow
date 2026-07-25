package com.eminokumus.tradeflow.data.remote.ws

import com.eminokumus.tradeflow.core.network.NetworkAlert
import com.eminokumus.tradeflow.core.network.NetworkEventBus
import com.eminokumus.tradeflow.data.remote.ws.dto.TickerDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Streams live prices from Binance's all-market ticker firehose (`!ticker@arr`) via OkHttp's raw
 * [WebSocketListener].
 *
 * Design decisions worth explaining in review:
 * - **`callbackFlow`** bridges OkHttp's imperative callbacks into a cold [Flow]; [awaitClose] closes
 *   the socket when the collector stops, so there's no leak.
 * - **Parse + filter run on OkHttp's dispatcher thread** (inside `onMessage`), so the ~1,400-entry
 *   array is decoded off the main thread and cut down to the ~24 watchlist symbols *before* it
 *   crosses the Flow boundary.
 * - **`.conflate()`** makes a slow collector (the 120Hz Compose UI) always process the *latest*
 *   snapshot instead of a growing backlog — the whole point of conflation on a high-frequency source.
 * - Connection lifecycle is broadcast to [NetworkEventBus] to drive the market-screen banner.
 */
@Singleton
class PriceWebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val networkEventBus: NetworkEventBus,
) {

    /** Cold stream of watchlist-filtered ticker frames. Each collection opens a fresh socket. */
    fun priceStream(): Flow<List<TickerDto>> = callbackFlow {
        networkEventBus.emit(NetworkAlert.Connecting)

        val request = Request.Builder().url(WS_URL).build()
        val listener = object : WebSocketListener() {

            override fun onOpen(webSocket: WebSocket, response: Response) {
                networkEventBus.emit(NetworkAlert.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                // `!ticker@arr` delivers a JSON array of 24hrTicker objects.
                val frame = runCatching {
                    json.decodeFromString<List<TickerDto>>(text)
                        .filter { MarketSymbols.contains(it.symbol) }
                }.getOrNull()

                if (!frame.isNullOrEmpty()) {
                    trySend(frame) // non-blocking; conflate() handles backpressure downstream
                }
                // A malformed frame is ignored so one bad message never tears down the stream.
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                networkEventBus.emit(NetworkAlert.Disconnected(t.message ?: "connection failure"))
                close(t) // completes the flow with the error so collectors can decide to retry
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(NORMAL_CLOSURE, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                networkEventBus.emit(NetworkAlert.Disconnected(reason.ifBlank { "connection closed" }))
            }
        }

        val webSocket = okHttpClient.newWebSocket(request, listener)

        awaitClose {
            // Runs when the collector cancels; tear the socket down cleanly.
            webSocket.close(NORMAL_CLOSURE, "collector gone")
        }
    }.conflate()

    private companion object {
        const val WS_URL = "wss://stream.binance.com:9443/ws/!ticker@arr"
        const val NORMAL_CLOSURE = 1000
    }
}
