package se.apps.arctic.prismat.presentation.overlays.search

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.presentation.components.discountitem.DiscountCardContent
import se.apps.arctic.prismat.presentation.overlays.search.model.WatchlistPreviewPhase
import se.apps.arctic.prismat.presentation.util.RectSaver
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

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

            delay(85.milliseconds)
            flyInOffsetX.snapTo(flyInStartXPx)
            flyInOffsetY.snapTo(flyInStartYPx)
            flyInRotation.snapTo(22f)
            flyInScale.snapTo(0.86f)
            phase = WatchlistPreviewPhase.FLY_IN_TOP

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
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
                SearchOverlayContent(
                    discount = discount,
                    isDark = isDark,
                    text = text,
                    onTextChanged = { text = it },
                    phase = phase,
                    suggestions = suggestions,
                    matches = matches,
                    focusRequester = focusRequester,
                    effectiveBoundsForExit = effectiveBoundsForExit,
                    onSave = onSave,
                    onCancel = onCancel,
                    isDiscountSelected = isDiscountSelected,
                    onToggleDiscountSelection = onToggleDiscountSelection
                )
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
