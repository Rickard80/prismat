package se.apps.arctic.prismat.presentation.components.discountitem.footer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing
import se.apps.arctic.prismat.ui.theme.willys

@Composable
fun Store(store: SupportedStores, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        val color = when (store) {
            SupportedStores.WILLYS -> willys
            else -> null
        }

        val storeName = if (store == SupportedStores.PLACEHOLDER_STORE) stringResource(R.string.placeholder_store) else store.name

        if (color != null) {
            Box(
                modifier = Modifier
                    .background(color, RoundedCornerShape(4.dp))
                    .size(6.dp)
            )
        }

        Text(
            text = storeName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Theme.spacing.quarter)
        )
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun StorePreview() {
    PrismatTheme {
        Store(store = SupportedStores.WILLYS)
    }
}
