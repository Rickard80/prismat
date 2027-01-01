package se.apps.arctic.prismat.presentation.components.discountitem

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun DiscountDetailRow(
    subtitle: String?,
    comparePrice: String
) {
    Row(modifier = Modifier.padding(top = 2.dp, bottom = Theme.spacing.quarter)) {
        val displaySubtitle = if (subtitle.isNullOrBlank()) stringResource(R.string.placeholder_subtitle) else subtitle
        Text(
            text = displaySubtitle,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.7f)
        )

        val displayComparePrice = comparePrice.ifBlank { stringResource(R.string.placeholder_compare_price) }
        Text(
            text = displayComparePrice,
            textAlign = TextAlign.Right,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.3f)
        )
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountDetailRowPreview() {
    PrismatTheme {
        DiscountDetailRow(
            subtitle = "Jämförpris 20:00 kr/kg",
            comparePrice = "25.00 kr/kg"
        )
    }
}
