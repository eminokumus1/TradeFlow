package com.eminokumus.tradeflow.presentation.market.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eminokumus.tradeflow.presentation.market.SortOption

/**
 * Sort selector: one [FilterChip] per [SortOption], showing the active choice at a glance.
 * Horizontally scrollable so the chips never overflow on narrow screens.
 */
@Composable
fun SortChips(
    selected: SortOption,
    onSortChange: (SortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SortOption.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSortChange(option) },
                label = { Text(option.label) },
            )
        }
    }
}
