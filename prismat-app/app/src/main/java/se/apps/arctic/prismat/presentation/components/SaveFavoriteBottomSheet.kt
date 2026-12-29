package se.apps.arctic.prismat.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveFavoriteBottomSheet(
    initialText: String,
    isEditing: Boolean,
    suggestions: List<String>,
    onDismissRequest: () -> Unit,
    onSave: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = isSystemInDarkTheme()
    val sheetContainerColor = if (isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        windowInsets = WindowInsets.ime,
        containerColor = sheetContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        SaveFavoriteBottomSheetContent(
            initialText = initialText,
            isEditing = isEditing,
            suggestions = suggestions,
            onSave = onSave
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveFavoriteBottomSheetContent(
    initialText: String,
    isEditing: Boolean,
    suggestions: List<String>,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(initialText) { mutableStateOf(initialText) }
    val focusRequester = remember { FocusRequester() }
    val isInspection = LocalInspectionMode.current

    LaunchedEffect(Unit) {
        if (!isInspection && (isEditing || initialText.isNotBlank())) {
            focusRequester.requestFocus()
        }
    }

    val isUnchangedEdit = isEditing && text == initialText
    val canSave = text.isNotBlank() && !isUnchangedEdit

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Theme.spacing.normal)
            .padding(bottom = Theme.spacing.double)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        PrismatOutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(stringResource(if (isEditing) R.string.edit_favorite else R.string.add_favorite)) },
            placeholder = { Text(stringResource(R.string.add_product_cta)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            trailingIcon = {
                if (isUnchangedEdit) {
                    IconButton(onClick = { text = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (text.isNotBlank()) {
                    IconButton(
                        onClick = { onSave(text) },
                        enabled = canSave
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.save),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
        )

        // Only show suggestions if NOT editing and suggestions exist
        if (!isEditing && suggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(Theme.spacing.normal))

            Text(
                text = stringResource(R.string.suggested_words),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Theme.spacing.quarter))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Theme.spacing.half),
                modifier = Modifier.fillMaxWidth()
            ) {
                suggestions.forEach { word ->
                    SuggestionChip(
                        onClick = {
                            text = if (text.isBlank()) {
                                word
                            } else if (!text.contains(word, ignoreCase = true)) {
                                "$text $word"
                            } else {
                                text
                            }
                        },
                        label = { Text(word) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SaveFavoriteBottomSheetAddPreview() {
    PrismatTheme {
        Surface {
            SaveFavoriteBottomSheetContent(
                initialText = "",
                isEditing = false,
                suggestions = TestData.uniqueFirstWords.take(6),
                onSave = {}
            )
        }
    }
}

@Preview(name = "Edit mode")
@Composable
fun SaveFavoriteBottomSheetEditPreview() {
    PrismatTheme {
        Surface {
            SaveFavoriteBottomSheetContent(
                initialText = "Gevalia Kaffe",
                isEditing = true,
                suggestions = emptyList(),
                onSave = {}
            )
        }
    }
}
