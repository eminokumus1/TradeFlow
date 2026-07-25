package com.eminokumus.tradeflow.core.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Presentation formatting for monetary and market values.
 *
 * Every formatter pins [Locale.US] deliberately: a trading app must render numbers
 * deterministically — dot decimal separator, comma grouping — regardless of the device locale. A
 * German-locale device rendering a USDT balance as "1.234,56" would be confusing and error-prone.
 *
 * Formatters are created per call rather than shared, because [DecimalFormat] is not thread-safe
 * and formatting may run off the main thread; at our volume (~24 values/sec) the cost is trivial.
 */

private fun decimalFormat(pattern: String): DecimalFormat =
    DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).apply {
        roundingMode = RoundingMode.HALF_UP
    }

/** Formats a USDT money amount, e.g. `10000` -> `"$10,000.00"`. */
fun formatUsd(value: BigDecimal): String = "$" + decimalFormat("#,##0.00").format(value)

/** Formats a signed 24h percentage, e.g. `2.34` -> `"+2.34%"`, `-1.2` -> `"-1.20%"`. */
fun formatPercent(percent: BigDecimal): String {
    val sign = if (percent.signum() >= 0) "+" else ""
    return sign + decimalFormat("0.00").format(percent) + "%"
}

/**
 * Formats a market price with precision that adapts to magnitude, so significant digits are never
 * lost: `67000` -> `"67,000.00"`, `0.5423` -> `"0.5423"`, `0.00002345` -> `"0.00002345"`.
 */
fun formatPrice(price: BigDecimal): String {
    val pattern = when {
        price >= BigDecimal.ONE -> "#,##0.00"
        price >= BigDecimal("0.01") -> "0.0000"
        else -> "0.00000000"
    }
    return decimalFormat(pattern).format(price)
}

/** Compact USD for large values (e.g. 24h volume): `1_234_567_890` -> `"$1.23B"`. */
fun formatCompactUsd(value: BigDecimal): String {
    val magnitude = value.toDouble() // display-only abbreviation; never used for money math
    val (scaled, suffix) = when {
        magnitude >= 1_000_000_000 -> magnitude / 1_000_000_000 to "B"
        magnitude >= 1_000_000 -> magnitude / 1_000_000 to "M"
        magnitude >= 1_000 -> magnitude / 1_000 to "K"
        else -> return formatUsd(value)
    }
    return "$" + decimalFormat("0.00").format(scaled) + suffix
}

/**
 * Formats an epoch-millis timestamp for the order history, e.g. `"Jul 25, 14:30"`.
 * `SimpleDateFormat` (not `java.time`) so no core-library desugaring is needed at minSdk 24;
 * created per call because `SimpleDateFormat` is not thread-safe.
 */
fun formatTimestamp(epochMillis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(epochMillis))
