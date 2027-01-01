package se.apps.arctic.prismat.presentation.overlays.watchlist.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.presentation.components.PrismatOutlinedTextField
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun WatchlistSearchInput(
    query: String,
    isEditing: Boolean,
    onStartEditing: () -> Unit,
    onUpdateQuery: (oldQuery: String, newQuery: String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onCancelEditing: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingText by rememberSaveable(query, isEditing) { mutableStateOf(query) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (!isEditing) {
                        onStartEditing()
                    }
                }
                .padding(
                    horizontal = Theme.spacing.half,
                    vertical = Theme.spacing.half
                )
        ) {
            if (isEditing) {
                PrismatOutlinedTextField(
                    value = editingText,
                    onValueChange = { editingText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val trimmed = editingText.trim()
                            if (trimmed.isNotEmpty()) {
                                if (trimmed != query) {
                                    onUpdateQuery(query, trimmed)
                                }
                                onCancelEditing()
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            val trimmed = editingText.trim()
                            if (trimmed.isNotEmpty() && trimmed != query) {
                                onUpdateQuery(query, trimmed)
                            }
                            onCancelEditing()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.save),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = query,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            IconButton(
                onClick = { onRemoveQuery(query) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.remove),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun WatchlistSearchInputPreview() {
    PrismatTheme {
        Surface {
            WatchlistSearchInput(
                query = "Kaffe",
                isEditing = false,
                onStartEditing = {},
                onUpdateQuery = { _, _ -> },
                onRemoveQuery = {},
                onCancelEditing = {}
            )
        }
    }
}

@Preview(name = "Edit mode")
@Composable
fun WatchlistSearchInputEditPreview() {
    PrismatTheme {
        Surface {
            WatchlistSearchInput(
                query = "Kaffe",
                isEditing = true,
                onStartEditing = {},
                onUpdateQuery = { _, _ -> },
                onRemoveQuery = {},
                onCancelEditing = {}
            )
        }
    }
}
