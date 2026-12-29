package se.apps.arctic.prismat.presentation.favorites

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesHeader(
    savedQueries: List<String>,
    onAddFavorite: () -> Unit,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onOpenAllFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reversedQueries = savedQueries.reversed()
    val totalCount = savedQueries.size
    val showAllButton = totalCount >= 5

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Theme.spacing.quarter)
    ) {
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val horizontalPaddingPx = with(density) { (Theme.spacing.normal * 2).toPx() }
        val usableWidthPx = maxWidthPx - horizontalPaddingPx

        // Assume average chip / button width in pixels (~110.dp)
        val avgItemWidthPx = with(density) { 110.dp.toPx() }
        val spacingPx = with(density) { Theme.spacing.quarter.toPx() }

        val maxFitItems = if (avgItemWidthPx + spacingPx > 0) {
            ((usableWidthPx + spacingPx) / (avgItemWidthPx + spacingPx)).toInt().coerceAtLeast(1)
        } else {
            3
        }

        // Row 1: contains Add Favorite button (1 item) + chips.
        // At least 2 chips on row 1 if possible (min 3 items if totalCount >= 2, else totalCount + 1).
        val minRow1Items = if (totalCount >= 2) 3 else totalCount + 1
        val targetRow1Count = maxOf(minRow1Items, minOf(totalCount + 1, maxFitItems))
        val row1ChipCount = (targetRow1Count - 1).coerceAtLeast(0).coerceAtMost(totalCount)
        val row1Chips = reversedQueries.take(row1ChipCount)

        val remainingAfterRow1 = reversedQueries.drop(row1ChipCount)
        val hasRow2 = remainingAfterRow1.isNotEmpty()

        val showRow2Button = showAllButton && hasRow2
        val row2Chips = remainingAfterRow1

        Column(
            verticalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Row 1: Horizontally scrollable
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
                contentPadding = PaddingValues(horizontal = Theme.spacing.normal),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. [+ Add favorite]
                item {
                    AssistChip(
                        onClick = onAddFavorite,
                        label = { Text(stringResource(R.string.add_favorite)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.add_favorite),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            leadingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }

                // 2. Row 1 Chips
                items(row1Chips, key = { it }) { query ->
                    InputChip(
                        selected = true,
                        onClick = { onEditQuery(query) },
                        label = { Text(query) },
                        trailingIcon = {
                            IconButton(
                                onClick = { onRemoveQuery(query) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.remove),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            selectedTrailingIconColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Row 2: Displayed if remaining queries exist, Horizontally scrollable
            if (hasRow2) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
                    contentPadding = PaddingValues(horizontal = Theme.spacing.normal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // All Button (First on Row 2 if showRow2Button)
                    if (showRow2Button) {
                        item {
                            AssistChip(
                                onClick = onOpenAllFavorites,
                                label = { Text(stringResource(R.string.view_all_favorites, totalCount)) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    trailingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    // Row 2 Chips
                    items(row2Chips, key = { it }) { query ->
                        InputChip(
                            selected = true,
                            onClick = { onEditQuery(query) },
                            label = { Text(query) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { onRemoveQuery(query) },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.remove),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                selectedTrailingIconColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FavoritesHeaderPreview() {
    PrismatTheme {
        FavoritesHeader(
            savedQueries = TestData.uniqueFirstWords.take(6),
            onAddFavorite = {},
            onEditQuery = {},
            onRemoveQuery = {},
            onOpenAllFavorites = {}
        )
    }
}
