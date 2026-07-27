package com.eminokumus.tradeflow.data.remote.ws

import android.util.Log
import com.eminokumus.tradeflow.core.network.NetworkAlert
import com.eminokumus.tradeflow.core.network.NetworkEventBus
import com.eminokumus.tradeflow.data.remote.ws.dto.StreamFrameDto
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

/** Streams live prices from Binance using OkHttp's raw [WebSocketListener]. */
@Singleton
class PriceWebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val networkEventBus: NetworkEventBus,
) {

    /** Cold stream of watchlist ticker updates. Each collection opens a fresh socket. */
    fun priceStream(): Flow<List<TickerDto>> = callbackFlow {
        networkEventBus.emit(NetworkAlert.Connecting)

        val request = Request.Builder().url(WS_URL).build()
        val listener = object : WebSocketListener() {

            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket open")
                networkEventBus.emit(NetworkAlert.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val frame = runCatching { json.decodeFromString<StreamFrameDto>(text) }
                    .onFailure { Log.w(TAG, "Skipping unparseable frame", it) }
                    .getOrNull() ?: return
                val ticker = frame.data
                if (MarketSymbols.contains(ticker.symbol)) {
                    trySend(listOf(ticker))
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w(TAG, "WebSocket failure", t)
                networkEventBus.emit(NetworkAlert.Disconnected(t.message ?: "connection failure"))
                close(t)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(NORMAL_CLOSURE, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code $reason")
                // NORMAL_CLOSURE is our own teardown — don't flip the banner; real drops arrive via onFailure.
                if (code != NORMAL_CLOSURE) {
                    networkEventBus.emit(NetworkAlert.Disconnected(reason.ifBlank { "connection closed" }))
                }
            }
        }

        val webSocket = okHttpClient.newWebSocket(request, listener)

        awaitClose {
            webSocket.close(NORMAL_CLOSURE, "collector gone")
        }
    }.conflate()

    private companion object {
        const val TAG = "PriceWebSocket"
        const val NORMAL_CLOSURE = 1000

        /** Combined stream of every watchlist symbol's 24h ticker, e.g. `…/stream?streams=btcusdt@ticker/…`. */
        val WS_URL: String = buildString {
            append("wss://stream.binance.com:9443/stream?streams=")
            append(MarketSymbols.ALL.joinToString("/") { "${it.lowercase()}@ticker" })
        }
    }
}
