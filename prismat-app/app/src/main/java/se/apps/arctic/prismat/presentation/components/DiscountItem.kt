package se.apps.arctic.prismat.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.filterbar.FilterButton
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.discountBadgeTextDark
import se.apps.arctic.prismat.ui.theme.discountBadgeTextLight
import se.apps.arctic.prismat.ui.theme.discountCardDarkEnd
import se.apps.arctic.prismat.ui.theme.discountCardDarkStart
import se.apps.arctic.prismat.ui.theme.spacing
import se.apps.arctic.prismat.ui.theme.willys

val discountRowMinHeight = 24.dp
const val leftHandWeight = 0.7F
private val discountDarkColors = listOf(
    discountCardDarkStart,
    discountCardDarkEnd
)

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
private fun DiscountSwipeBackground(
    isDark: Boolean,
    onFavoriteClick: () -> Unit
) {
    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = discountDarkColors
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                discountBadge.copy(0.6f),
                discountBadge.copy(0.8f),
                discountBadge.copy(0.7f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Theme.spacing.half, vertical = 2.dp)
            .background(
                brush = backgroundBrush,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(end = Theme.spacing.normal),
        contentAlignment = Alignment.CenterEnd
    ) {
        IconButton(
            onClick = onFavoriteClick,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.star_fill),
                contentDescription = "Favorite",
                tint = MaterialTheme.colorScheme.primary
            )
        }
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

@Composable
private fun DiscountHeaderRow(
    title: String,
    price: String,
    isDark: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val sampleWords = TestData.uniqueFirstWords.take(3).joinToString(separator = ", ")
        val displayTitle = title.ifEmpty { stringResource(R.string.placeholder_title, sampleWords) }
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(leftHandWeight)
        )

        Text(
            text = price.ifEmpty { "---" },
            textAlign = TextAlign.Right,
            maxLines = 1,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f - leftHandWeight)
        )
    }
}

@Composable
private fun DiscountDetailRow(
    subtitle: String?,
    comparePrice: String
) {
    Row(modifier = Modifier.padding(top = 2.dp, bottom = Theme.spacing.quarter)) {
        val displaySubtitle = if (subtitle.isNullOrBlank()) stringResource(R.string.placeholder_subtitle) else subtitle
        Text(
            text = displaySubtitle,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.7f)
        )

        val displayComparePrice = comparePrice.ifBlank { stringResource(R.string.placeholder_compare_price) }
        Text(
            text = displayComparePrice,
            textAlign = TextAlign.Right,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.3f)
        )
    }
}

@Composable
private fun DiscountFooterRow(
    item: Discount,
    isDark: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.heightIn(min = discountRowMinHeight)
    ) {
        if (item.isSelected) {
            FilterButtonSmall(FilterType.SELECTED)
        } else if (item.onWatchlist) {
            FilterButtonSmall(FilterType.WATCHLIST)
        }

        Store(store = item.store, modifier = Modifier.weight(1f))

        DiscountSign(discount = item.discount, isDark = isDark, modifier = Modifier.padding(top = 1.dp))
    }
}

@Composable
private fun FilterButtonSmall(filterType: FilterType) {
    FilterButton(
        filterType = filterType,
        isSelected = true,
        modifier = Modifier.size(discountRowMinHeight)
    )
    Spacer(modifier = Modifier.width(Theme.spacing.quarter))
}

@Composable
private fun Store(store: SupportedStores, modifier: Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        val color = when (store) {
            SupportedStores.WILLYS -> willys
            else -> null
        }

        val storeName = if (store == SupportedStores.PLACEHOLDER_STORE) stringResource(R.string.placeholder_store) else store.name

        if (color != null) {
            Box(
                modifier = Modifier
                    .background(color, RoundedCornerShape(4.dp))
                    .size(6.dp)
            )
        }

        Text(
            text = storeName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Theme.spacing.quarter)
        )
    }
}

@Composable
private fun DiscountSign(discount: Int, isDark: Boolean, modifier: Modifier) {
    val badgeBg = if (isDark) discountBadge else discountBadge.copy(0.77f)
    val badgeText = if (isDark) discountBadgeTextDark else discountBadgeTextLight

    Box(
        modifier = modifier
            .background(badgeBg, RoundedCornerShape(6.dp))
            .padding(start = 8.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
    ) {
        Text(
            text = "-${discount}%",
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = TextUnit(-0.5F, TextUnitType.Sp),
            color = badgeText,
            modifier = Modifier.align(Alignment.Center)
        )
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
