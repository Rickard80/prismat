package se.apps.arctic.prismat.presentation.screens.discountscreen

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.presentation.components.PrismatOutlinedTextField
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWatchlistSheet(
    initialText: String,
    onDismissRequest: () -> Unit,
    onSave: (String) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val isDark = isSystemInDarkTheme()
    val sheetContainerColor = if (isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets.ime },
        containerColor = sheetContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        EditWatchlistSheetContent(
            initialText = initialText,
            onSave = onSave
        )
    }
}

@Composable
fun EditWatchlistSheetContent(
    initialText: String,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by rememberSaveable(initialText) { mutableStateOf(initialText) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val isUnchangedEdit = text == initialText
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
            label = { Text(stringResource(R.string.edit_watchlist_item)) },
            placeholder = { Text(stringResource(R.string.add_product_cta)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (text.isNotBlank()) {
                        onSave(text)
                    }
                }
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
    }
}

@Preview(name = "Light mode")
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun EditWatchlistSheetPreview() {
    PrismatTheme {
        Surface {
            EditWatchlistSheetContent(
                initialText = "Gevalia Kaffe",
                onSave = {}
            )
        }
    }
}

@Preview(name = "Removed text")
@Composable
fun EditWatchlistSheetEmptyStringPreview() {
    PrismatTheme {
        Surface {
            EditWatchlistSheetContent(
                initialText = "",
                onSave = {}
            )
        }
    }
}
