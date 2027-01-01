package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.discountitem.discountRowMinHeight
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun FilterButtonSmall(filterType: FilterType) {
    FilterButton(
        filterType = filterType,
        isSelected = true,
        modifier = Modifier.size(discountRowMinHeight)
    )
    Spacer(modifier = Modifier.width(Theme.spacing.quarter))
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FilterButtonSmallPreview() {
    PrismatTheme {
        FilterButtonSmall(filterType = FilterType.SELECTED)
    }
}
