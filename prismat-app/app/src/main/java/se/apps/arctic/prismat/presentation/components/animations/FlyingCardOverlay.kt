package se.apps.arctic.prismat.presentation.components.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.discountitem.DiscountCardContent
import kotlin.math.roundToInt

private const val MIN_FLIGHT_SCALE = 0.16f

data class FlyingCardEvent(
    val id: Long,
    val item: Discount,
    val startBoundsInRoot: Rect,
    val targetType: FilterType,
    val targetCenterInRoot: Offset
)

@Composable
fun FlyingCardOverlay(
    flights: List<FlyingCardEvent>,
    onFlightArrived: (FlyingCardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                rootOrigin = coordinates.positionInRoot()
            }
    ) {
        flights.forEach { event ->
            key(event.id) {
                FlyingCardItem(
                    event = event,
                    rootOrigin = rootOrigin,
                    isDark = isDark,
                    onArrived = { onFlightArrived(event) }
                )
            }
        }
    }
}

@Composable
private fun FlyingCardItem(
    event: FlyingCardEvent,
    rootOrigin: Offset,
    isDark: Boolean,
    onArrived: () -> Unit
) {
    val density = LocalDensity.current
    val spinDirection = remember(event.id) { if ((event.id % 2L) == 0L) 1f else -1f }

    val startCenter = Offset(
        x = event.startBoundsInRoot.center.x - rootOrigin.x,
        y = event.startBoundsInRoot.center.y - rootOrigin.y
    )
    val targetCenter = Offset(
        x = event.targetCenterInRoot.x - rootOrigin.x,
        y = event.targetCenterInRoot.y - rootOrigin.y
    )
    val hopOffsetY = with(density) { 42.dp.toPx() }
    val curveSwingX = with(density) { 120.dp.toPx() } * spinDirection

    val hopProgress = remember(event.id) { Animatable(0f) }
    val flightProgress = remember(event.id) { Animatable(0f) }
    val rotation = remember(event.id) { Animatable(0f) }
    val scale = remember(event.id) { Animatable(1f) }

    LaunchedEffect(event.id) {
        // Phase 1: Tiny cartoonish anticipation hop + puff up
        coroutineScope {
            launch {
                hopProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1.07f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
            }
            launch {
                rotation.animateTo(
                    targetValue = -14f * spinDirection,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
            }
        }

        // Phase 2: Curved Bezier swoop, goofy tumble, and constant shrink to MIN_FLIGHT_SCALE
        coroutineScope {
            launch {
                flightProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutLinearInEasing)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = MIN_FLIGHT_SCALE,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
            }
            launch {
                rotation.animateTo(
                    targetValue = 372f * spinDirection,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
            }
        }

        onArrived()
    }

    val hoppedStart = Offset(
        x = startCenter.x,
        y = startCenter.y - hopOffsetY * hopProgress.value
    )
    val controlPoint = Offset(
        x = ((hoppedStart.x + targetCenter.x) / 2f + curveSwingX),
        y = minOf(hoppedStart.y, targetCenter.y) - with(density) { 48.dp.toPx() }
    )
    val t = flightProgress.value
    val oneMinusT = 1f - t
    val currentCenterX = oneMinusT * oneMinusT * hoppedStart.x +
        2f * oneMinusT * t * controlPoint.x +
        t * t * targetCenter.x
    val currentCenterY = oneMinusT * oneMinusT * hoppedStart.y +
        2f * oneMinusT * t * controlPoint.y +
        t * t * targetCenter.y

    val cardWidthPx = event.startBoundsInRoot.width
    val cardHeightPx = event.startBoundsInRoot.height
    val cardWidthDp = with(density) { cardWidthPx.toDp() }
    val cardHeightDp = with(density) { cardHeightPx.toDp() }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (currentCenterX - cardWidthPx / 2f).roundToInt(),
                    y = (currentCenterY - cardHeightPx / 2f).roundToInt()
                )
            }
            .width(cardWidthDp)
            .height(cardHeightDp)
            .graphicsLayer {
                transformOrigin = TransformOrigin.Center
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
            }
    ) {
        DiscountCardContent(
            item = event.item,
            isDark = isDark,
            onClick = null
        )
    }
}
