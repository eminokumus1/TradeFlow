package com.eminokumus.tradeflow.presentation.common

/** One-shot UI events consumed **exactly once** (single-consumer). */
sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data object NavigateBack : UiEvent
}
