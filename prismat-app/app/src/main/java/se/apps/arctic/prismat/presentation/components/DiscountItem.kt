package se.apps.arctic.prismat.presentation.components

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.filterbar.FilterButton
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.discountBadgeTextDark
import se.apps.arctic.prismat.ui.theme.discountBadgeTextLight
import se.apps.arctic.prismat.ui.theme.spacing

val discountRowMinHeight = 24.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscountItem(
    item: Discount,
    onClick: () -> Unit,
    onSwipeLeft: () -> Unit = {},
    enableSwipe: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val leftHandWeight = 0.7F
    val rightHandWeight = 1 - leftHandWeight
    val leftSwipeLimit = 75.dp

    val density = LocalDensity.current
    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { with(density) { leftSwipeLimit.toPx() } },
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                onSwipeLeft()
                false
            } else {
                false
            }
        }
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = if (isDark) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "itemScale"
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = enableSwipe,
        modifier = modifier,
        backgroundContent = {
            val backgroundBrush = if (isDark) {
                // Dark mode: reversed - light is hit (raised / highlighted 3D surface catching light from top)
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3F4E66),
                        Color(0xFF161D28)
                    )
                )
            } else {
                // Light mode: sunk into background with a 3D debossed / embossed cavity effect
                Brush.verticalGradient(
                    colors = listOf(
                        discountBadge.copy(0.6f),
                        discountBadge.copy(0.8f),
                        discountBadge.copy(0.7f),
                    )
                )
            }

            val starTint = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary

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
                Icon(
                    painter = painterResource(id = R.drawable.star_fill),
                    contentDescription = "Favorite",
                    tint = starTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isDark) 0.dp else 2.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Theme.spacing.half, vertical = 2.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            val colorStops = if (isDark) {
                arrayOf(
                    0.0f to MaterialTheme.colorScheme.surface,
                    0.7f to MaterialTheme.colorScheme.surfaceVariant,
                    1.0f to MaterialTheme.colorScheme.surface
                )
            } else {
                arrayOf(
                    0.0f to MaterialTheme.colorScheme.secondary,
                    leftHandWeight to MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                    leftHandWeight to MaterialTheme.colorScheme.tertiary,
                    1.0f to MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(Brush.horizontalGradient(colorStops = colorStops))
                    .padding(vertical = Theme.spacing.half, horizontal = Theme.spacing.normal)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(leftHandWeight)
                    )

                    Text(
                        text = item.price,
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(rightHandWeight)
                    )
                }

                Row(modifier = Modifier.padding(top = 2.dp, bottom = Theme.spacing.quarter)) {
                    item.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(leftHandWeight)
                        )
                    }

                    Text(
                        text = item.comparePrice,
                        textAlign = TextAlign.Right,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(rightHandWeight)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = discountRowMinHeight)) {
                    if (item.isSelected) {
                        FilterButtonSmall(FilterType.SELECTED)
                    } else if (item.isFavorite) {
                        FilterButtonSmall(FilterType.FAVORITE)
                    }

                    Store(item.store.name, Color(0xFF0079FF), modifier = Modifier.weight(1F))

                    DiscountSign(discount = item.discount, isDark = isDark, modifier = Modifier.padding(top = 1.dp))
                }
            }
        }
    }
}

@Composable
private fun FilterButtonSmall(filterType: FilterType) {
    FilterButton(
        filterType,
        isSelected = true,
        modifier = Modifier.size(discountRowMinHeight)
    )
    Spacer(modifier = Modifier.width(Theme.spacing.quarter))
}

@Composable
private fun Store(name: String, color: Color, modifier: Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .background(color, RoundedCornerShape(4.dp))
                .size(6.dp)
        )

        Text(
            text = name,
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
fun DiscountItemFavoritePreview() {
    PrismatTheme {
        DiscountItem(
            item = TestData.willysDiscounts[2].copy(isFavorite = true),
            onClick = {}
        )
    }
}
