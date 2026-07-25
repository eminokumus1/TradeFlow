package com.eminokumus.tradeflow.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Semantic profit/loss colors, kept outside the Material color scheme because "green = up / red =
 * down" is a fixed domain convention, not a theme role that should shift with light/dark or
 * dynamic color. Tuned to read well on both light and dark surfaces.
 */
val ProfitGreen = Color(0xFF16C784)
val LossRed = Color(0xFFEA3943)
