package se.apps.arctic.prismat.presentation.overlays.search

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.presentation.components.PrismatOutlinedTextField
import se.apps.arctic.prismat.presentation.components.discountitem.DiscountCardContent
import se.apps.arctic.prismat.presentation.overlays.search.model.WatchlistPreviewPhase
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun SearchOverlayContent(
    discount: Discount,
    isDark: Boolean,
    text: String,
    onTextChanged: (String) -> Unit,
    phase: WatchlistPreviewPhase,
    suggestions: List<String>,
    matches: List<Discount>,
    focusRequester: FocusRequester,
    effectiveBoundsForExit: Rect,
    onSave: (String, Rect) -> Unit,
    onCancel: (Rect) -> Unit,
    isDiscountSelected: (Int) -> Boolean,
    onToggleDiscountSelection: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = Theme.spacing.half)
    ) {
        // Section 1: Discount Item (Pinned Card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            val isPinnedSelected = discount.id != -1 && isDiscountSelected(discount.id)
            val isFavoriteMatch = discount.id != -1 && matches.any { it.id == discount.id }
            DiscountCardContent(
                item = discount.copy(
                    isSelected = isPinnedSelected,
                    onWatchlist = isFavoriteMatch
                ),
                isDark = isDark,
                onClick = if (discount.id != -1) {
                    { onToggleDiscountSelection(discount.id) }
                } else null
            )
        }

        // Section 2: Textfield, buttons with chips
        AnimatedVisibility(
            visible = phase == WatchlistPreviewPhase.FLY_IN_TOP || phase == WatchlistPreviewPhase.PINNED,
            enter = fadeIn(tween(220)) + expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut(tween(150)) + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Theme.spacing.normal)
                    .padding(top = Theme.spacing.half)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PrismatOutlinedTextField(
                        value = text,
                        onValueChange = onTextChanged,
                        label = { Text(stringResource(if (text.isBlank()) R.string.search_discount else R.string.add_watchlist_item)) },
                        placeholder = { Text(stringResource(R.string.add_product_cta)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (text.isNotBlank()) {
                                    onSave(text, effectiveBoundsForExit)
                                }
                            }
                        ),
                        trailingIcon = {
                            if (text.isNotEmpty()) {
                                IconButton(onClick = { onTextChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                    )

                    IconButton(
                        onClick = { onSave(text, effectiveBoundsForExit) },
                        enabled = text.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.save),
                            tint = if (text.isNotBlank()) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            }
                        )
                    }

                    IconButton(
                        onClick = { onCancel(effectiveBoundsForExit) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cancel),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (suggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(Theme.spacing.half))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        suggestions.forEach { word ->
                            SuggestionChip(
                                onClick = {
                                    val newText = if (text.isBlank()) {
                                        word
                                    } else if (!text.contains(word, ignoreCase = true)) {
                                        "$text $word"
                                    } else {
                                        text
                                            .replace(word, "")
                                            .replace("  ", " ")
                                            .trim()
                                    }
                                    onTextChanged(newText)
                                },
                                label = { Text(word) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Theme.spacing.half))

                AnimatedContent(
                    targetState = if (text.isBlank()) {
                        -1
                    } else {
                        matches.size
                    },
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "matchCount"
                ) { count ->
                    val statusText = when {
                        count < 0 -> stringResource(R.string.watchlist_preview_hint)
                        count == 1 -> stringResource(R.string.watchlist_preview_single_match)
                        else -> stringResource(R.string.watchlist_preview_matches, count)
                    }
                    Text(
                        text = "$statusText.",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (count > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Theme.spacing.quarter))

        // Section 3: Results list (DiscountCardContent items)
        if (text.isNotBlank()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
                contentPadding = PaddingValues(vertical = Theme.spacing.quarter),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = matches,
                    key = { item -> item.id }
                ) { matchItem ->
                    DiscountCardContent(
                        item = matchItem,
                        isDark = isDark,
                        onClick = { onToggleDiscountSelection(matchItem.id) },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(200),
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            fadeOutSpec = tween(150)
                        )
                    )
                }
            }
        }
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SearchOverlayContentPreview() {
    PrismatTheme {
        SearchOverlayContent(
            discount = TestData.willysDiscounts[0],
            isDark = false,
            text = "Bananas",
            onTextChanged = {},
            phase = WatchlistPreviewPhase.PINNED,
            suggestions = TestData.uniqueFirstWords.take(4),
            matches = TestData.willysDiscounts.take(2),
            focusRequester = remember { FocusRequester() },
            effectiveBoundsForExit = Rect.Zero,
            onSave = { _, _ -> },
            onCancel = {},
            isDiscountSelected = { false },
            onToggleDiscountSelection = {}
        )
    }
}
