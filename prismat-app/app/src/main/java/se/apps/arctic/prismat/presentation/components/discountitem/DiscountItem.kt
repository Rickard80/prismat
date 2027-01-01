package se.apps.arctic.prismat.presentation.components.discountitem

import android.content.res.Configuration
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.presentation.components.discountitem.footer.DiscountFooterRow
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountDarkColors
import se.apps.arctic.prismat.ui.theme.spacing

val discountRowMinHeight = 24.dp
const val leftHandWeight = 0.7F

@Composable
fun DiscountItem(
    item: Discount,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSwipeLeft: () -> Unit = {},
    enableSwipe: Boolean = true,
    onClickWithBounds: ((Rect) -> Unit)? = null,
    onSwipeLeftWithBounds: ((Rect) -> Unit)? = null
) {
    val isDark = isSystemInDarkTheme()
    val density = LocalDensity.current
    var cardBounds by remember { mutableStateOf(Rect.Zero) }

    val handleSwipe: () -> Unit = {
        if (onSwipeLeftWithBounds != null && cardBounds != Rect.Zero) {
            onSwipeLeftWithBounds(cardBounds)
        } else {
            onSwipeLeft()
        }
    }

    val handleClick: () -> Unit = {
        if (onClickWithBounds != null && cardBounds != Rect.Zero) {
            onClickWithBounds(cardBounds)
        } else {
            onClick()
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val dismissState = key(item.id) {
        rememberSwipeToDismissBoxState(
            positionalThreshold = { with(density) { 75.dp.toPx() } }
        )
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = enableSwipe,
        onDismiss = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                handleSwipe()
                coroutineScope.launch {
                    dismissState.reset()
                }
            }
        },
        modifier = modifier.onGloballyPositioned { coordinates ->
            cardBounds = coordinates.boundsInRoot()
        },
        backgroundContent = {
            DiscountSwipeBackground(
                isDark = isDark,
                onFavoriteClick = handleSwipe
            )
        }
    ) {
        DiscountCardContent(
            item = item,
            isDark = isDark,
            onClick = handleClick
        )
    }
}

@Composable
internal fun DiscountCardContent(
    item: Discount,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colorStops = arrayOf(
        0.0f to MaterialTheme.colorScheme.secondary,
        leftHandWeight to MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
        leftHandWeight to MaterialTheme.colorScheme.tertiary,
        1.0f to MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDark) 0.dp else 2.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Theme.spacing.half, vertical = 2.dp)
            .then(clickModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .drawWithCache {
                    val brush = if (isDark) {
                        Brush.radialGradient(
                            colors = discountDarkColors,
                            center = Offset(size.width * 0.66f, 0f),
                            radius = 170f
                        )
                    } else {
                        Brush.horizontalGradient(colorStops = colorStops)
                    }
                    onDrawBehind {
                        scale(scaleX = 2f, scaleY = 1.0f, pivot = Offset(size.width * 0.7f, 0f)) {
                            drawRect(brush = brush)
                        }
                    }
                }
                .padding(vertical = Theme.spacing.half, horizontal = Theme.spacing.normal)
        ) {
            DiscountHeaderRow(
                title = item.title,
                price = item.price,
                isDark = isDark
            )
            DiscountDetailRow(subtitle = item.subtitle, comparePrice = item.comparePrice)
            DiscountFooterRow(item = item, isDark = isDark)
        }
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountItemPreview() {
    PrismatTheme {
        DiscountItem(
            item = TestData.willysDiscounts[0],
            onClick = {}
        )
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountItemSelectedPreview() {
    PrismatTheme {
        DiscountItem(
            item = TestData.willysDiscounts[1].copy(isSelected = true),
            onClick = {}
        )
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountItemFaultyPreview() {
    PrismatTheme {
        DiscountItem(
            item = TestData.willysDiscounts[2].copy(onWatchlist = true),
            onClick = {}
        )
    }
}
