package com.eminokumus.tradeflow.presentation.market.components

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eminokumus.tradeflow.domain.model.PriceDirection
import com.eminokumus.tradeflow.presentation.market.TickerUi
import com.eminokumus.tradeflow.ui.theme.LossRed
import com.eminokumus.tradeflow.ui.theme.ProfitGreen

/**
 * One market row. Kept small and stable ([TickerUi] is `@Immutable`) so Compose skips it when its
 * data is unchanged.
 */
@Composable
fun TickerRow(
    ticker: TickerUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = ticker.symbol.base,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = ticker.displayName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            FlashingPrice(priceFormatted = ticker.priceFormatted, direction = ticker.direction)
            Text(
                text = ticker.changePercentFormatted,
                style = MaterialTheme.typography.bodyMedium,
                color = if (ticker.isPositiveChange) ProfitGreen else LossRed,
            )
        }
    }
}

/**
 * The price text with a green/red flash on change. Keyed on [priceFormatted]: whenever it changes,
 * the [LaunchedEffect] snaps the color to the flash color and animates it back to the base color —
 * a brief tint that draws the eye without a distracting sustained highlight.
 */
@Composable
private fun FlashingPrice(
    priceFormatted: String,
    direction: PriceDirection,
    modifier: Modifier = Modifier,
) {
    val baseColor = MaterialTheme.colorScheme.onSurface
    val animatedColor = remember { Animatable(baseColor) }

    LaunchedEffect(priceFormatted) {
        val flashColor = when (direction) {
            PriceDirection.UP -> ProfitGreen
            PriceDirection.DOWN -> LossRed
            PriceDirection.NEUTRAL -> null
        } ?: return@LaunchedEffect
        animatedColor.snapTo(flashColor)
        animatedColor.animateTo(baseColor, animationSpec = tween(durationMillis = 600))
    }

    Text(
        text = priceFormatted,
        color = animatedColor.value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}
