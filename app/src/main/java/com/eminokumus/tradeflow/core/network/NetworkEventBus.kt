package com.eminokumus.tradeflow.core.network

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/** App-wide broadcaster for network/connectivity alerts. */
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
