package se.apps.arctic.prismat.presentation.overlays.watchlist.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun AlphabetIndexBar(
    alphabetIndex: List<Char>,
    onSelectChar: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    if (alphabetIndex.size <= 1) return

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxHeight()
            .padding(start = Theme.spacing.quarter)
    ) {
        alphabetIndex.forEach { char ->
            Text(
                text = char.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.primary else discountBadge,
                modifier = Modifier
                    .clickable { onSelectChar(char) }
                    .padding(vertical = 2.dp, horizontal = 4.dp)
            )
        }
    }
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AlphabetIndexBarPreview() {
    PrismatTheme {
        Surface {
            AlphabetIndexBar(
                alphabetIndex = ('A'..'Z').toList(),
                onSelectChar = {}
            )
        }
    }
}
