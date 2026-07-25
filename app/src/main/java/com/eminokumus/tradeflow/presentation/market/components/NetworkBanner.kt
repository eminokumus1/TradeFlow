package com.eminokumus.tradeflow.presentation.market.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eminokumus.tradeflow.core.network.NetworkAlert

/**
 * Connectivity banner fed by the [NetworkAlert] SharedFlow. Shown only while connecting or
 * disconnected; it animates away once the stream is live. Exhaustive `when` over the sealed
 * [NetworkAlert] means a new state can't be forgotten here.
 */
@Composable
fun NetworkBanner(
    alert: NetworkAlert?,
    modifier: Modifier = Modifier,
) {
    val visible = alert is NetworkAlert.Connecting || alert is NetworkAlert.Disconnected

    AnimatedVisibility(visible = visible, modifier = modifier) {
        val (text, background, foreground) = bannerStyle(alert)
        Surface(color = background, contentColor = foreground, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun bannerStyle(alert: NetworkAlert?): Triple<String, Color, Color> = when (alert) {
    NetworkAlert.Connecting ->
        Triple(
            "Connecting to live prices…",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )

    is NetworkAlert.Disconnected ->
        Triple(
            "Disconnected — ${alert.reason}",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )

    // Connected / null: not shown, but keep the `when` exhaustive for the exit animation frame.
    NetworkAlert.Connected, null ->
        Triple(
            "Live",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
}
