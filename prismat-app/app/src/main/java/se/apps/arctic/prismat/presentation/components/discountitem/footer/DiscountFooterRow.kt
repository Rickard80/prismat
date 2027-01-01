package se.apps.arctic.prismat.presentation.components.discountitem.footer

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.discountitem.discountRowMinHeight
import se.apps.arctic.prismat.presentation.components.filterbar.FilterButtonSmall
import se.apps.arctic.prismat.ui.theme.PrismatTheme

@Composable
fun DiscountFooterRow(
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

        DiscountSign(
            discount = item.discount,
            isDark = isDark,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountFooterRowPreview() {
    PrismatTheme {
        DiscountFooterRow(
            item = TestData.willysDiscounts[0].copy(isSelected = true, onWatchlist = false),
            isDark = false
        )
    }
}
