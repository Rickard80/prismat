package se.apps.arctic.prismat.presentation.favorites

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.presentation.components.PrismatOutlinedTextField
import se.apps.arctic.prismat.presentation.components.RemoveConfirmationBottomBar
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesManagerDetailView(
    savedQueries: List<String>,
    onUpdateQuery: (oldQuery: String, newQuery: String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onBack: () -> Unit,
    queryToDeleteConfirm: String? = null,
    onConfirmDelete: (() -> Unit)? = null,
    onDismissDelete: (() -> Unit)? = null
) {
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<String?>(null) }
    var editingText by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearching) {
        if (isSearching) {
            searchFocusRequester.requestFocus()
        }
    }

    val filteredQueries by remember(savedQueries, searchQuery) {
        derivedStateOf {
            val list = savedQueries.filter {
                it.contains(searchQuery, ignoreCase = true)
            }.sortedWith(String.CASE_INSENSITIVE_ORDER)

            list.groupBy {
                val firstChar = it.firstOrNull()?.uppercaseChar() ?: '#'
                if (firstChar.isLetter()) firstChar else '#'
            }
        }
    }

    val alphabetIndex = remember(filteredQueries) {
        filteredQueries.keys.sorted()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (isSearching) {
                            PrismatOutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(stringResource(R.string.search_favorites_placeholder)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .focusRequester(searchFocusRequester)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.favorites_manager_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cancel),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        if (!isSearching && savedQueries.isNotEmpty()) {
                            IconButton(onClick = { isSearching = true }) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else if (isSearching) {
                            IconButton(onClick = {
                                isSearching = false
                                searchQuery = ""
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close search",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = Theme.spacing.normal)
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f)
                        ) {
                            filteredQueries.forEach { (groupHeader, itemsInGroup) ->
                                item(key = "header_$groupHeader") {
                                    Text(
                                        text = groupHeader.toString(),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(discountBadge)
                                            .padding(
                                                horizontal = Theme.spacing.half,
                                                vertical = Theme.spacing.quarter
                                            )
                                    )
                                }

                                items(itemsInGroup, key = { it }) { query ->
                                    val isEditingThis = editingItem == query

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (!isEditingThis) {
                                                    editingItem = query
                                                    editingText = query
                                                }
                                            }
                                            .padding(
                                                horizontal = Theme.spacing.half,
                                                vertical = Theme.spacing.half
                                            )
                                    ) {
                                        if (isEditingThis) {
                                            PrismatOutlinedTextField(
                                                value = editingText,
                                                onValueChange = { editingText = it },
                                                singleLine = true,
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
                                                        editingItem = null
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
                        }

                        // A-Z Quick Jump Bar on right edge if alphabet index has items
                        if (alphabetIndex.size > 1) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(start = Theme.spacing.quarter)
                            ) {
                                alphabetIndex.forEach { char ->
                                    Text(
                                        text = char.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.primary else discountBadge,
                                        modifier = Modifier
                                            .clickable {
                                                scope.launch {
                                                    var targetIndex = 0
                                                    for ((header, items) in filteredQueries) {
                                                        if (header == char) {
                                                            listState.animateScrollToItem(targetIndex)
                                                            break
                                                        }
                                                        targetIndex += 1 + items.size
                                                    }
                                                }
                                            }
                                            .padding(vertical = 2.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (queryToDeleteConfirm != null && onConfirmDelete != null && onDismissDelete != null) {
                    RemoveConfirmationBottomBar(
                        query = queryToDeleteConfirm,
                        onConfirm = onConfirmDelete,
                        onDismiss = onDismissDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Theme.spacing.quarter)
                    )
                } else {
                    Spacer(modifier = Modifier.height(Theme.spacing.normal))
                }
            }
        }
    }
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FavoritesManagerDetailViewPreview() {
    PrismatTheme {
        FavoritesManagerDetailView(
            savedQueries = TestData.uniqueFirstWords.take(5),
            onUpdateQuery = { _, _ -> },
            onRemoveQuery = {},
            onBack = {}
        )
    }
}
