package se.apps.arctic.prismat.presentation.components.discountitem.footer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.discountBadgeTextDark
import se.apps.arctic.prismat.ui.theme.discountBadgeTextLight

@Composable
fun DiscountSign(discount: Int, isDark: Boolean, modifier: Modifier = Modifier) {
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
fun DiscountSignPreview() {
    PrismatTheme {
        DiscountSign(discount = 20, isDark = false)
    }
}
