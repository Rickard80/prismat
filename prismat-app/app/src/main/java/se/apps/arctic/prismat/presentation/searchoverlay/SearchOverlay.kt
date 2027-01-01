package se.apps.arctic.prismat.presentation.searchoverlay

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.presentation.components.DiscountCardContent
import se.apps.arctic.prismat.presentation.components.PrismatOutlinedTextField
import se.apps.arctic.prismat.presentation.util.RectSaver
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

private enum class WatchlistPreviewPhase {
    YEET_OFF,
    FLY_IN_TOP,
    PINNED
}

@Composable
fun SearchOverlay(
    discount: Discount,
    startBoundsInRoot: Rect,
    suggestions: List<String>,
    matchingDiscountsForQuery: (String) -> List<Discount>,
    onCancel: (Rect) -> Unit,
    onSave: (String, Rect) -> Unit,
    modifier: Modifier = Modifier,
    isDiscountSelected: (Int) -> Boolean = { false },
    onToggleDiscountSelection: (Int) -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val density = LocalDensity.current
    val isInspection = LocalInspectionMode.current
    var text by rememberSaveable(discount.id) { mutableStateOf("") }
    var phase by rememberSaveable(discount.id) { mutableStateOf(if (isInspection) WatchlistPreviewPhase.PINNED else WatchlistPreviewPhase.YEET_OFF) }
    var pinnedCardBounds by rememberSaveable(discount.id, stateSaver = RectSaver) { mutableStateOf(startBoundsInRoot) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val focusRequester = remember { FocusRequester() }

    val matches = matchingDiscountsForQuery(text)

    val yeetTranslationX = remember(discount.id) { Animatable(0f) }
    val yeetRotation = remember(discount.id) { Animatable(-4f) }
    val flyInOffsetY = remember(discount.id) { Animatable(if (isInspection || (phase == WatchlistPreviewPhase.PINNED)) 0f else -240f) }
    val flyInOffsetX = remember(discount.id) { Animatable(0f) }
    val flyInRotation = remember(discount.id) { Animatable(if (isInspection || (phase == WatchlistPreviewPhase.PINNED)) 0f else 18f) }
    val flyInScale = remember(discount.id) { Animatable(if (isInspection || (phase == WatchlistPreviewPhase.PINNED)) 1f else 0.88f) }

    val effectiveBoundsForExit = if (pinnedCardBounds != Rect.Zero) pinnedCardBounds else startBoundsInRoot

    BackHandler {
        onCancel(effectiveBoundsForExit)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                rootOrigin = coordinates.positionInRoot()
            }
            .imePadding()
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val flyInStartXPx = screenWidthPx * 0.85f
        val flyInStartYPx = -with(density) { 140.dp.toPx() }

        LaunchedEffect(discount.id) {
            if (isInspection || phase == WatchlistPreviewPhase.PINNED) {
                return@LaunchedEffect
            }
            // Phase 1: Yeet the card off the left edge with a cheeky spin
            coroutineScope {
                launch {
                    yeetTranslationX.animateTo(
                        targetValue = -screenWidthPx * 1.25f,
                        animationSpec = tween(durationMillis = 250, easing = FastOutLinearInEasing)
                    )
                }
                launch {
                    yeetRotation.animateTo(
                        targetValue = -28f,
                        animationSpec = tween(durationMillis = 250, easing = FastOutLinearInEasing)
                    )
                }
            }

            // Tiny comedic pause before the boomerang swoops back in at the top
            delay(85.milliseconds)
            flyInOffsetX.snapTo(flyInStartXPx)
            flyInOffsetY.snapTo(flyInStartYPx)
            flyInRotation.snapTo(22f)
            flyInScale.snapTo(0.86f)
            phase = WatchlistPreviewPhase.FLY_IN_TOP

            // Phase 2: Boomerang swoop back to the top slot with rubbery overshoot
            coroutineScope {
                launch {
                    flyInOffsetX.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    flyInOffsetY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    flyInRotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    flyInScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
            phase = WatchlistPreviewPhase.PINNED
        }

        LaunchedEffect(phase) {
            if (phase == WatchlistPreviewPhase.PINNED && suggestions.isEmpty()) {
                focusRequester.requestFocus()
            }
        }

        // Phase 1 visual: Card flying off left edge from its exact list position
        if (phase == WatchlistPreviewPhase.YEET_OFF && startBoundsInRoot != Rect.Zero) {
            val localTopLeft = Offset(
                x = startBoundsInRoot.left - rootOrigin.x,
                y = startBoundsInRoot.top - rootOrigin.y
            )
            val cardWidthDp = with(density) { startBoundsInRoot.width.toDp() }
            val cardHeightDp = with(density) { startBoundsInRoot.height.toDp() }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = localTopLeft.x.roundToInt(),
                            y = localTopLeft.y.roundToInt()
                        )
                    }
                    .width(cardWidthDp)
                    .height(cardHeightDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin.Center
                        translationX = yeetTranslationX.value
                        rotationZ = yeetRotation.value
                    }
            ) {
                DiscountCardContent(
                    item = discount,
                    isDark = isDark,
                    onClick = null
                )
            }
        } else {
            // Phase 2 & 3: Pinned card at the top + live search panel + live hits list
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Theme.spacing.half)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            transformOrigin = TransformOrigin.Center
                            translationX = flyInOffsetX.value
                            translationY = flyInOffsetY.value
                            rotationZ = flyInRotation.value
                            scaleX = flyInScale.value
                            scaleY = flyInScale.value
                        }
                        .onGloballyPositioned { coordinates ->
                            pinnedCardBounds = coordinates.boundsInRoot()
                        }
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
                                onValueChange = { text = it },
                                label = { Text(stringResource(if (text.isBlank()) R.string.search_discount else R.string.add_watchlist_item))},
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
                                        IconButton(onClick = { text = "" }) {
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
                                            text = if (text.isBlank()) {
                                                word
                                            } else if (!text.contains(word, ignoreCase = true)) {
                                                "$text $word"
                                            } else {
                                                text
                                                    .replace(word, "")
                                                    .replace("  " , " ")
                                                    .trim()
                                            }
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
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun Search() {
    PrismatTheme {
        SearchOverlay(
            discount = TestData.willysDiscounts[0],
            startBoundsInRoot = Rect.Zero,
            suggestions = TestData.uniqueFirstWords.take(6),
            matchingDiscountsForQuery = { query ->
                if (query.isBlank()) emptyList() else TestData.willysDiscounts.take(3)
            },
            onCancel = {},
            onSave = { _, _ -> }
        )
    }
}
