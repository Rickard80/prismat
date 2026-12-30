package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.domain.viewmodels.FilterViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun FilterBar(
    filterViewModel: FilterViewModel,
    modifier: Modifier = Modifier,
    onFilterButtonPositioned: (FilterType, Offset) -> Unit = { _, _ -> }
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Theme.spacing.double, Alignment.CenterHorizontally),
    ) {
        FilterType.entries.forEach { type ->
            if (type != FilterType.NONE) {
                val consumeTrigger = when (type) {
                    FilterType.SELECTED -> filterViewModel.selectedConsumeTrigger
                    FilterType.FAVORITE -> filterViewModel.favoriteConsumeTrigger
                    else -> 0L
                }
                FilterButton(
                    filterType = type,
                    isSelected = filterViewModel.selectedFilter == type,
                    consumeTrigger = consumeTrigger,
                    onCenterPositioned = { center ->
                        onFilterButtonPositioned(type, center)
                    },
                    onClick = {
                        filterViewModel.setFilter(type)
                    },
                )
            }
        }
    }
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FilterBarPreview() {
    val fakeItems = TestData.fakeList()

    PrismatTheme {
        FilterBar(
            filterViewModel = FilterViewModel(fakeItems),
            modifier = Modifier.padding(5.dp)
        )
    }
}
