package se.apps.arctic.prismat.presentation.screens.discountscreen

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.ApiState
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.extensions.extractSuggestionChips
import se.apps.arctic.prismat.presentation.components.RemoveConfirmationBottomBar
import se.apps.arctic.prismat.presentation.components.animations.FlyingCardEvent
import se.apps.arctic.prismat.presentation.components.animations.FlyingCardOverlay
import se.apps.arctic.prismat.presentation.components.discountitem.DiscountItem
import se.apps.arctic.prismat.presentation.components.filterbar.FilterBar
import se.apps.arctic.prismat.presentation.overlays.search.SearchOverlay
import se.apps.arctic.prismat.presentation.overlays.watchlist.WatchlistDetailView
import se.apps.arctic.prismat.presentation.overlays.watchlist.WatchlistHeader
import se.apps.arctic.prismat.presentation.screens.errorscreen.ErrorScreen
import se.apps.arctic.prismat.presentation.overlays.onboardingscreen.OnboardingScreen
import se.apps.arctic.prismat.presentation.util.RectSaver
import se.apps.arctic.prismat.presentation.viewmodels.AppStateViewModel
import se.apps.arctic.prismat.presentation.viewmodels.RepositoryViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun DiscountScreen(
    repositoryViewModel: RepositoryViewModel,
    defaultFilter: FilterType = FilterType.NONE
) {
    val discounts = repositoryViewModel.items.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val currentDiscounts = discounts.value
    val filterModel = remember(repositoryViewModel, context) {
        AppStateViewModel(
            application = context.applicationContext as? Application ?: Application(),
            allDiscounts = currentDiscounts,
            defaultFilter = defaultFilter
        )
    }

    LaunchedEffect(currentDiscounts) {
        if (currentDiscounts.isNotEmpty()) {
            filterModel.allDiscounts = currentDiscounts
        }
    }

    val listStates = FilterType.entries.associateWith { filterType ->
        key(filterType) { rememberLazyListState() }
    }
    val filterButtonCenters = remember { mutableStateMapOf<FilterType, Offset>() }
    val activeFlights = remember { mutableStateListOf<FlyingCardEvent>() }
    var nextFlightId by rememberSaveable { mutableLongStateOf(0L) }
    var swipeStartBounds by rememberSaveable(stateSaver = RectSaver) { mutableStateOf(Rect.Zero) }

    fun launchFlight(
        item: Discount,
        startBounds: Rect,
        targetType: FilterType
    ) {
        launchFlightHelper(
            item = item,
            startBounds = startBounds,
            targetType = targetType,
            filterButtonCenters = filterButtonCenters,
            filterModel = filterModel,
            activeFlights = activeFlights,
            currentFlightId = nextFlightId,
            onFlightLaunched = { nextFlightId = it }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (discounts.value.isEmpty()) {
            ErrorScreen(ApiState.NO_DISCOUNTS)
        } else if (filterModel.showAllWatchlistView) {
            WatchlistDetailView(
                savedQueries = filterModel.savedFreetextQueries,
                onUpdateQuery = { oldQuery, newQuery ->
                    filterModel.updateFreetextQuery(oldQuery, newQuery)
                },
                onRemoveQuery = { query ->
                    filterModel.promptDeleteFreetextQuery(query)
                },
                onBack = { filterModel.closeAllWatchlistSheet() }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (!filterModel.showWatchlistPreview) {
                        MainDiscountContent(
                            filterModel = filterModel,
                            listStates = listStates,
                            onLaunchFlight = ::launchFlight,
                            onSwipeLeftWithBounds = { bounds, discount ->
                                swipeStartBounds = bounds
                                filterModel.onSwipeLeftDiscount(discount)
                            }
                        )
                    }

                    val pendingDiscount = filterModel.pendingDiscountForWatchlist
                    if (filterModel.showWatchlistPreview && pendingDiscount != null) {
                        val suggestions = remember(pendingDiscount) {
                            if (pendingDiscount.id == -1) {
                                filterModel.uniqueFirstWords.take(8)
                            } else {
                                extractSuggestionChips(
                                    title = pendingDiscount.title,
                                    subtitle = pendingDiscount.subtitle
                                )
                            }
                        }
                        SearchOverlay(
                            discount = pendingDiscount,
                            startBoundsInRoot = swipeStartBounds,
                            suggestions = suggestions,
                            matchingDiscountsForQuery = { query ->
                                filterModel.findMatchesForQuery(query)
                            },
                            isDiscountSelected = { discountId ->
                                filterModel.selectedDiscountIds.contains(discountId)
                            },
                            onToggleDiscountSelection = { discountId ->
                                filterModel.toggleDiscountSelection(discountId)
                            },
                            onCancel = { _ ->
                                focusManager.clearFocus()
                                filterModel.closeWatchlistPreview()
                            },
                            onSave = { query, exitBounds ->
                                focusManager.clearFocus()
                                val isPlaceholder = pendingDiscount.id == -1
                                filterModel.saveFreetextQuery(query, triggerTabBounce = true)
                                if (!isPlaceholder) {
                                    launchFlight(
                                        item = pendingDiscount.copy(onWatchlist = true),
                                        startBounds = exitBounds,
                                        targetType = FilterType.WATCHLIST
                                    )
                                }
                            }
                        )
                    }
                }

                FilterBar(
                    appStateViewModel = filterModel,
                    modifier = Modifier,
                    onFilterButtonPositioned = { type, center ->
                        filterButtonCenters[type] = center
                    }
                )
            }

            if (filterModel.showEditWatchListItemSheet) {
                EditWatchlistSheet(
                    initialText = filterModel.watchlistSheetInitialText,
                    onDismissRequest = { filterModel.closeSearchOverlay() },
                    onSave = { query -> filterModel.saveFreetextQuery(query) }
                )
            }
        }

        filterModel.queryToDeleteConfirm?.let { query ->
            RemoveConfirmationBottomBar(
                query = query,
                onConfirm = { filterModel.confirmDeleteFreetextQuery() },
                onDismiss = { filterModel.cancelDeleteFreetextQuery() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 60.dp)
            )
        }

        FlyingCardOverlay(
            flights = activeFlights,
            onFlightArrived = { event ->
                activeFlights.remove(event)
                filterModel.triggerConsume(event.targetType)
            }
        )
    }
}

@Composable
private fun MainDiscountContent(
    filterModel: AppStateViewModel,
    listStates: Map<FilterType, LazyListState>,
    onLaunchFlight: (Discount, Rect, FilterType) -> Unit,
    onSwipeLeftWithBounds: (Rect, Discount) -> Unit
) {
    if (filterModel.filteredDiscounts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            OnboardingScreen(
                filter = filterModel.selectedFilter,
                modifier = Modifier.fillMaxSize()
            )

            if (filterModel.selectedFilter == FilterType.WATCHLIST) {
                WatchlistHeader(
                    savedQueries = filterModel.savedFreetextQueries,
                    onAddWatchlist = { filterModel.openAddWatchlistPreview() },
                    onEditQuery = { query -> filterModel.openEditWatchlistSheet(query) },
                    onRemoveQuery = { query -> filterModel.promptDeleteFreetextQuery(query) },
                    onOpenAllWatchlist = { filterModel.openAllWatchlistSheet() },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            if (filterModel.selectedFilter == FilterType.WATCHLIST) {
                WatchlistHeader(
                    savedQueries = filterModel.savedFreetextQueries,
                    onAddWatchlist = { filterModel.openAddWatchlistPreview() },
                    onEditQuery = { query -> filterModel.openEditWatchlistSheet(query) },
                    onRemoveQuery = { query -> filterModel.promptDeleteFreetextQuery(query) },
                    onOpenAllWatchlist = { filterModel.openAllWatchlistSheet() }
                )
            }

            LazyColumn(
                state = listStates[filterModel.selectedFilter] ?: rememberLazyListState(),
                verticalArrangement = Arrangement.spacedBy(Theme.spacing.quarter),
                contentPadding = PaddingValues(vertical = Theme.spacing.quarter),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = filterModel.filteredDiscounts,
                    key = { item -> item.id }
                ) { discount ->
                    DiscountItem(
                        item = discount,
                        onClick = { filterModel.toggleDiscountSelection(discount.id) },
                        onClickWithBounds = { bounds ->
                            val wasAdded = filterModel.toggleDiscountSelection(discount.id)
                            if (wasAdded) {
                                onLaunchFlight(
                                    discount.copy(isSelected = true),
                                    bounds,
                                    FilterType.SELECTED
                                )
                            }
                        },
                        onSwipeLeftWithBounds = { bounds ->
                            onSwipeLeftWithBounds(bounds, discount)
                        },
                        enableSwipe = filterModel.selectedFilter != FilterType.WATCHLIST,
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

private class PreviewApplication : Application() {
    override fun getApplicationContext(): Context = this
}

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountScreenPreview() {
    val context = LocalContext.current
    val repositoryViewmodel = RepositoryViewModel(context.applicationContext as? Application ?: PreviewApplication())
    repositoryViewmodel.overwriteDiscounts(TestData.fakeList())

    PrismatTheme {
        DiscountScreen(repositoryViewmodel, FilterType.ALL)
    }
}
