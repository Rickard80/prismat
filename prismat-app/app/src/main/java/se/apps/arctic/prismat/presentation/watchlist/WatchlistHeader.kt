package se.apps.arctic.prismat.presentation.watchlist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.onSurfaceLight
import se.apps.arctic.prismat.ui.theme.spacing

private const val MinItemsForAllButton = 5

private enum class HeaderSlot {
    AddButton,
    AllButton,
    Row1,
    Row2
}

@Composable
fun WatchlistHeader(
    savedQueries: List<String>,
    onAddWatchlist: () -> Unit,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onOpenAllWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val newestFirstQueries = savedQueries.reversed()
    val paddedModifier = modifier
        .fillMaxWidth()
        .padding(
            horizontal = Theme.spacing.normal,
            vertical = Theme.spacing.quarter
        )

    if (newestFirstQueries.size < MinItemsForAllButton) {
        SingleRowWatchlistHeader(
            queries = newestFirstQueries,
            onAddWatchlist = onAddWatchlist,
            onEditQuery = onEditQuery,
            onRemoveQuery = onRemoveQuery,
            modifier = paddedModifier
        )
    } else {
        AdaptiveTwoRowWatchlistHeader(
            queries = newestFirstQueries,
            onAddWatchlist = onAddWatchlist,
            onEditQuery = onEditQuery,
            onRemoveQuery = onRemoveQuery,
            onOpenAllWatchlist = onOpenAllWatchlist,
            modifier = paddedModifier
        )
    }
}

@Composable
private fun SingleRowWatchlistHeader(
    queries: List<String>,
    onAddWatchlist: () -> Unit,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        AddWatchlistChip(onClick = onAddWatchlist)
        WatchlistChipsRow(
            queries = queries,
            onEditQuery = onEditQuery,
            onRemoveQuery = onRemoveQuery,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AdaptiveTwoRowWatchlistHeader(
    queries: List<String>,
    onAddWatchlist: () -> Unit,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onOpenAllWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipSpacing = Theme.spacing.quarter

    SubcomposeLayout(modifier = modifier) { constraints ->
        val chipSpacingPx = chipSpacing.roundToPx()
        val addMeasurable = subcompose(HeaderSlot.AddButton) {
            AddWatchlistChip(onClick = onAddWatchlist)
        }.first()
        val allMeasurable = subcompose(HeaderSlot.AllButton) {
            AllWatchlistChip(totalCount = queries.size, onClick = onOpenAllWatchlist)
        }.first()

        val twoRowLeftWidth = maxOf(
            addMeasurable.maxIntrinsicWidth(Constraints.Infinity),
            allMeasurable.maxIntrinsicWidth(Constraints.Infinity)
        )
        val rowPaddingPx = chipSpacingPx * 2
        val availableRow1Width = (constraints.maxWidth - twoRowLeftWidth - rowPaddingPx)
            .coerceAtLeast(0)

        val fittingCount = measureFittingChipCount(
            queries = queries,
            availableWidthPx = availableRow1Width,
            spacingPx = chipSpacingPx,
            onEditQuery = onEditQuery,
            onRemoveQuery = onRemoveQuery
        )

        val hasOverflow = fittingCount < queries.size
        val row1Count = fittingCount.coerceAtLeast(1)
        val row1Queries = queries.take(row1Count)
        val row2Queries = queries.drop(row1Count)

        if (!hasOverflow) {
            val addPlaceable = addMeasurable.measure(Constraints())
            val rowWidth = (constraints.maxWidth - addPlaceable.width).coerceAtLeast(0)
            val row1Placeable = subcompose(HeaderSlot.Row1) {
                WatchlistChipsRow(
                    queries = queries,
                    onEditQuery = onEditQuery,
                    onRemoveQuery = onRemoveQuery
                )
            }.first().measure(Constraints.fixedWidth(rowWidth))

            val totalHeight = maxOf(addPlaceable.height, row1Placeable.height)
            return@SubcomposeLayout layout(constraints.maxWidth, totalHeight) {
                addPlaceable.placeRelative(0, 0)
                row1Placeable.placeRelative(addPlaceable.width, 0)
            }
        }

        val leftConstraints = Constraints.fixedWidth(twoRowLeftWidth)
        val addPlaceable = addMeasurable.measure(leftConstraints)
        val allPlaceable = allMeasurable.measure(leftConstraints)

        val rowConstraints = Constraints.fixedWidth(
            (constraints.maxWidth - twoRowLeftWidth).coerceAtLeast(0)
        )
        val row1Placeable = subcompose(HeaderSlot.Row1) {
            WatchlistChipsRow(
                queries = row1Queries,
                onEditQuery = onEditQuery,
                onRemoveQuery = onRemoveQuery
            )
        }.first().measure(rowConstraints)
        val row2Placeable = subcompose(HeaderSlot.Row2) {
            WatchlistChipsRow(
                queries = row2Queries,
                onEditQuery = onEditQuery,
                onRemoveQuery = onRemoveQuery
            )
        }.first().measure(rowConstraints)

        val row1Height = maxOf(addPlaceable.height, row1Placeable.height)
        val row2Height = maxOf(allPlaceable.height, row2Placeable.height)

        layout(constraints.maxWidth, row1Height + row2Height) {
            addPlaceable.placeRelative(0, 0)
            row1Placeable.placeRelative(twoRowLeftWidth, 0)
            allPlaceable.placeRelative(0, row1Height)
            row2Placeable.placeRelative(twoRowLeftWidth, row1Height)
        }
    }
}

private fun SubcomposeMeasureScope.measureFittingChipCount(
    queries: List<String>,
    availableWidthPx: Int,
    spacingPx: Int,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit
): Int {
    var usedWidth = 0
    for (index in queries.indices) {
        val query = queries[index]
        val chipWidth = subcompose("measure_$index") {
            WatchlistChip(
                query = query,
                onEdit = { onEditQuery(query) },
                onRemove = { onRemoveQuery(query) }
            )
        }.first().measure(Constraints()).width

        val nextWidth = if (index == 0) chipWidth else usedWidth + spacingPx + chipWidth
        if (nextWidth > availableWidthPx) {
            return index
        }
        usedWidth = nextWidth
    }
    return queries.size
}

@Composable
private fun AddWatchlistChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = onClick,
        label = {
            Text(
                text = stringResource(R.string.search_discount),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primary,
            labelColor = onSurfaceLight,
            leadingIconContentColor = onSurfaceLight
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun AllWatchlistChip(
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = onClick,
        label = { Text(stringResource(R.string.view_watchlist, totalCount)) },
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
            trailingIconContentColor = MaterialTheme.colorScheme.inversePrimary
        ),
        modifier = modifier
    )
}

@Composable
private fun WatchlistChipsRow(
    queries: List<String>,
    onEditQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(queries.firstOrNull()) {
        if (queries.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
        contentPadding = PaddingValues(horizontal = Theme.spacing.quarter),
        modifier = modifier.fillMaxWidth()
    ) {
        items(queries, key = { it }) { query ->
            WatchlistChip(
                query = query,
                onEdit = { onEditQuery(query) },
                onRemove = { onRemoveQuery(query) }
            )
        }
    }
}

@Composable
private fun WatchlistChip(
    query: String,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = onEdit,
        label = { Text(query) },
        trailingIcon = {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.remove),
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            trailingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = modifier
    )
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun WatchlistHeaderPreview() {
    PrismatTheme {
        WatchlistHeader(
            savedQueries = TestData.uniqueFirstWords.take(15),
            onAddWatchlist = {},
            onEditQuery = {},
            onRemoveQuery = {},
            onOpenAllWatchlist = {}
        )
    }
}
