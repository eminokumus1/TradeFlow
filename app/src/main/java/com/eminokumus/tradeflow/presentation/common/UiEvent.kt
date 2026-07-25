package com.eminokumus.tradeflow.presentation.common

/**
 * One-shot UI events consumed **exactly once** (single-consumer).
 *
 * A ViewModel emits these through a `Channel.receiveAsFlow()` — the deliberate counterpart to
 * [com.eminokumus.tradeflow.core.network.NetworkEventBus]'s multi-subscriber `SharedFlow`:
 * - **Channel** → one collector, each event delivered once, nothing re-delivered on config change.
 *   Correct for a success toast or a navigation trigger (you don't want the toast to fire again
 *   after rotation).
 * - **SharedFlow/StateFlow** → would replay the last value to new subscribers, re-firing the event.
 */
sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data object NavigateBack : UiEvent
}
