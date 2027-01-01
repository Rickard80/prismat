package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.viewmodels.AppStateViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountCardDarkStart
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun FilterBar(
    appStateViewModel: AppStateViewModel,
    modifier: Modifier = Modifier,
    onFilterButtonPositioned: (FilterType, Offset) -> Unit = { _, _ -> }
) {
    val isDark = isSystemInDarkTheme()

    val borderBrush = if (isDark) {
        Brush.horizontalGradient(
            colors = listOf(
                discountCardDarkStart.copy(alpha = 0f),
                discountCardDarkStart,
                discountCardDarkStart.copy(alpha = 0f)
            )
        )
    } else {
        null
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (borderBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(brush = borderBrush)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Theme.spacing.double, Alignment.CenterHorizontally),
        ) {
            FilterType.entries.forEach { type ->
                if (type != FilterType.NONE) {
                    val consumeTrigger = when (type) {
                        FilterType.SELECTED -> appStateViewModel.selectedConsumeTrigger
                        FilterType.WATCHLIST -> appStateViewModel.watchlistConsumeTrigger
                        else -> 0L
                    }
                    FilterButton(
                        filterType = type,
                        isSelected = appStateViewModel.selectedFilter == type,
                        consumeTrigger = consumeTrigger,
                        onCenterPositioned = { center ->
                            onFilterButtonPositioned(type, center)
                        },
                        onClick = {
                            appStateViewModel.setFilter(type)
                        },
                    )
                }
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
            appStateViewModel = AppStateViewModel(
                application = android.app.Application(),
                allDiscounts = fakeItems
            ),
            modifier = Modifier.padding(5.dp)
        )
    }
}
