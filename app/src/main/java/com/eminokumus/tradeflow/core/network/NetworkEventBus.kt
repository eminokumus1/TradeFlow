package com.eminokumus.tradeflow.core.network

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide broadcaster for network/connectivity alerts.
 *
 * This is a [SharedFlow] rather than a [kotlinx.coroutines.channels.Channel] on purpose: these
 * events are **multi-subscriber broadcasts** — every observer sees every event (fan-out). That is
 * the opposite of single-consumer UI events (a success toast, a navigation trigger), which use a
 * `Channel.receiveAsFlow()` so each event is delivered to exactly one collector.
 *
 * Buffering choices:
 * - `replay = 1` — a late subscriber (the banner re-subscribing after a config change) immediately
 *   gets the current status instead of waiting for the next transition.
 * - `extraBufferCapacity` + `DROP_OLDEST` — makes [tryEmit] always succeed without suspending, so
 *   [emit] is safe to call from the OkHttp WebSocket callback thread.
 */
@Singleton
class NetworkEventBus @Inject constructor() {

    private val _alerts = MutableSharedFlow<NetworkAlert>(
        replay = 1,
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val alerts: SharedFlow<NetworkAlert> = _alerts.asSharedFlow()

    /** Non-blocking broadcast; safe to call from any thread, including WebSocket callbacks. */
    fun emit(alert: NetworkAlert) {
        _alerts.tryEmit(alert)
    }
}
