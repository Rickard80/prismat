package se.apps.arctic.prismat.presentation.components.discountitem

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.discountDarkColors
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun DiscountSwipeBackground(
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

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountSwipeBackgroundPreview() {
    PrismatTheme {
        Box(modifier = Modifier.size(300.dp, 80.dp)) {
            DiscountSwipeBackground(isDark = false, onFavoriteClick = {})
        }
    }
}
