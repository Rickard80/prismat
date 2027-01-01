package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.domain.viewmodels.FilterViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme

@Composable
fun FilterButtonIcon(filterType: FilterType, modifier: Modifier = Modifier) {
    val iconRes = when (filterType) {
        FilterType.ALL -> R.drawable.list_dash
        FilterType.SELECTED -> R.drawable.square_and_pencil
        else -> R.drawable.star_fill
    }
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = filterType.name,
        tint = Color.Unspecified,
        modifier = modifier.fillMaxSize(0.4f)
    )
}

@Composable
fun FilterButton(
    filterType: FilterType,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    consumeTrigger: Long = 0L,
    onCenterPositioned: ((Offset) -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val gulpScaleX = remember { Animatable(1f) }
    val gulpScaleY = remember { Animatable(1f) }
    val gulpRotation = remember { Animatable(0f) }

    LaunchedEffect(consumeTrigger) {
        if (consumeTrigger > 0L) {
            coroutineScope {
                launch {
                    gulpScaleX.snapTo(1f)
                    gulpScaleX.animateTo(
                        targetValue = 1f,
                        animationSpec = keyframes {
                            durationMillis = 520
                            1.58f at 70 using FastOutSlowInEasing
                            1.22f at 165 using FastOutSlowInEasing
                            0.88f at 260 using FastOutSlowInEasing
                            1.14f at 360 using FastOutSlowInEasing
                            0.97f at 440 using FastOutSlowInEasing
                            1.0f at 520
                        }
                    )
                }
                launch {
                    gulpScaleY.snapTo(1f)
                    gulpScaleY.animateTo(
                        targetValue = 1f,
                        animationSpec = keyframes {
                            durationMillis = 520
                            1.22f at 70 using FastOutSlowInEasing
                            1.54f at 165 using FastOutSlowInEasing
                            0.85f at 260 using FastOutSlowInEasing
                            1.18f at 360 using FastOutSlowInEasing
                            0.96f at 440 using FastOutSlowInEasing
                            1.0f at 520
                        }
                    )
                }
                launch {
                    gulpRotation.snapTo(0f)
                    gulpRotation.animateTo(
                        targetValue = 0f,
                        animationSpec = keyframes {
                            durationMillis = 480
                            (-16f) at 65
                            14f at 150
                            (-9f) at 240
                            5f at 330
                            (-2f) at 410
                            0f at 480
                        }
                    )
                }
            }
        }
    }

    val targetScale = when {
        isPressed -> 0.90f
        isSelected -> 1.08f
        else -> 1.0f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (isDark) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "filterButtonScale"
    )

    val isBulging = (gulpScaleX.value != 1f) || (gulpScaleY.value != 1f)

    Box(
        modifier = modifier
            .zIndex(if (isBulging) 1f else 0f)
            .onGloballyPositioned { coordinates ->
                onCenterPositioned?.invoke(coordinates.boundsInRoot().center)
            }
            .graphicsLayer {
                scaleX = animatedScale * gulpScaleX.value
                scaleY = animatedScale * gulpScaleY.value
                rotationZ = gulpRotation.value
            }
            .clip(CircleShape)
            .clickable(onClick = onClick, interactionSource = interactionSource, indication = null)
            .size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = isSelected,
            animationSpec = tween(durationMillis = if (isSelected) 0 else 200, easing = EaseOut),
            label = "filterButtonCrossfade"
        ) { selectedState ->
            if (selectedState) {
                FilterButtonBackground(R.drawable.filterbutton_selected)
            } else {
                FilterButtonBackground(R.drawable.filterbutton_unselected)
            }
        }

        FilterButtonIcon(filterType)
    }
}

@Composable
fun FilterButtonBackground(drawableResource: Int) {
    Image(
        painter = painterResource(id = drawableResource),
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds,
        contentDescription = "filterbar-background"
    )
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FilterButtonPreview() {
    val fakeItems = TestData.fakeList()

    PrismatTheme {
        FilterBar(
            filterViewModel = FilterViewModel(fakeItems),
            modifier = Modifier.padding(5.dp)
        )
    }
}
