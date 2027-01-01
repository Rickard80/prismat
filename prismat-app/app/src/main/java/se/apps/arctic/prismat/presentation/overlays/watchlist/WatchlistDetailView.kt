package se.apps.arctic.prismat.presentation.overlays.watchlist

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import se.apps.arctic.prismat.presentation.overlays.watchlist.components.AlphabetIndexBar
import se.apps.arctic.prismat.presentation.overlays.watchlist.components.WatchlistSearchInput
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.discountBadge
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun WatchlistDetailView(
    savedQueries: List<String>,
    onUpdateQuery: (oldQuery: String, newQuery: String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onBack: () -> Unit,
    queryToDeleteConfirm: String? = null,
    onConfirmDelete: (() -> Unit)? = null,
    onDismissDelete: (() -> Unit)? = null
) {
    var isSearching by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editingItem by rememberSaveable { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }

    BackHandler {
        if (isSearching) {
            isSearching = false
            searchQuery = ""
        } else {
            onBack()
        }
    }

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
                                placeholder = { Text(stringResource(R.string.search)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .focusRequester(searchFocusRequester)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.watchlist_title),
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
                                    WatchlistSearchInput(
                                        query = query,
                                        isEditing = editingItem == query,
                                        onStartEditing = { editingItem = query },
                                        onUpdateQuery = { oldQuery, newQuery ->
                                            onUpdateQuery(oldQuery, newQuery)
                                        },
                                        onRemoveQuery = onRemoveQuery,
                                        onCancelEditing = { editingItem = null }
                                    )
                                }
                            }
                        }

                        AlphabetIndexBar(
                            alphabetIndex = alphabetIndex,
                            onSelectChar = { char ->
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
                        )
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
fun WatchlistManagerDetailViewPreview() {
    PrismatTheme {
        WatchlistDetailView(
            savedQueries = TestData.uniqueFirstWords.take(5),
            onUpdateQuery = { _, _ -> },
            onRemoveQuery = {},
            onBack = {}
        )
    }
}
