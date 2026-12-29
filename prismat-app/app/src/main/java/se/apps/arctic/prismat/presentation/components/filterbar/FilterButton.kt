package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.domain.viewmodels.FilterViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme

@Composable
fun FilterButtonIcon(filterType: FilterType, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(id = when (filterType) {
            FilterType.ALL -> R.drawable.list_dash
            FilterType.SELECTED -> R.drawable.square_and_pencil
            else -> R.drawable.star_fill
        }),
        contentDescription = filterType.name,
        tint = Color.Unspecified,
        modifier = modifier.fillMaxSize(0.4f)
    )
}

@Composable
fun FilterButton(
    filterType: FilterType,
    isSelected: Boolean,
    flashTrigger: Long = 0L,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(flashTrigger) {
        if (flashTrigger > 0L) {
            flashAlpha.snapTo(0.5f)
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 400, easing = EaseOut)
            )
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

    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick, interactionSource = interactionSource, indication = null)
            .size(48.dp)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
                compositingStrategy = if (flashAlpha.value > 0f) {
                    CompositingStrategy.Offscreen
                } else {
                    CompositingStrategy.Auto
                }
            }
            .drawWithContent {
                drawContent()
                if (flashAlpha.value > 0f) {
                    drawRect(
                        color = Color.White.copy(alpha = flashAlpha.value),
                        blendMode = BlendMode.SrcAtop
                    )
                }
            },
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
