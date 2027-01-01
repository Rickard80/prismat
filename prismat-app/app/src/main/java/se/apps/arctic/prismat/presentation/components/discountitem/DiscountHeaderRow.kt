package se.apps.arctic.prismat.presentation.components.discountitem

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.ui.theme.PrismatTheme

@Composable
fun DiscountHeaderRow(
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

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountHeaderRowPreview() {
    PrismatTheme {
        DiscountHeaderRow(
            title = "Organic Bananas",
            price = "19.95 kr",
            isDark = false
        )
    }
}
