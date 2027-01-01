package se.apps.arctic.prismat.presentation.components.filterbar

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.ui.theme.PrismatTheme

@Composable
fun FilterButtonIcon(filterType: FilterType, modifier: Modifier = Modifier) {
    val iconRes = when (filterType) {
        FilterType.ALL -> R.drawable.list_dash
        FilterType.SELECTED -> R.drawable.square_and_pencil
        else -> R.drawable.star_fill
    }
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = filterType.name,
        tint = Color.Unspecified,
        modifier = modifier.fillMaxSize(0.4f)
    )
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FilterButtonIconPreview() {
    PrismatTheme {
        Box(modifier = Modifier.size(48.dp)) {
            FilterButtonIcon(filterType = FilterType.SELECTED)
        }
    }
}
