package se.apps.arctic.prismat.presentation.discountscreen

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import se.apps.arctic.prismat.domain.viewmodels.DiscountViewModel
import se.apps.arctic.prismat.presentation.components.DiscountItem
import se.apps.arctic.prismat.presentation.components.RemoveConfirmationBottomBar
import se.apps.arctic.prismat.presentation.components.animations.FlyingCardEvent
import se.apps.arctic.prismat.presentation.components.animations.FlyingCardOverlay
import se.apps.arctic.prismat.presentation.components.filterbar.FilterBar
import se.apps.arctic.prismat.presentation.errorscreen.ErrorScreen
import se.apps.arctic.prismat.presentation.onboardingscreen.OnboardingScreen
import se.apps.arctic.prismat.presentation.searchoverlay.SearchOverlay
import se.apps.arctic.prismat.presentation.util.RectSaver
import se.apps.arctic.prismat.presentation.watchlist.WatchlistDetailView
import se.apps.arctic.prismat.presentation.watchlist.WatchlistHeader
import se.apps.arctic.prismat.presentation.watchlist.WatchlistManagerDetailView
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun DiscountScreen(
    discountViewModel: DiscountViewModel,
    defaultFilter: FilterType = FilterType.NONE
) {
    val discounts = discountViewModel.items.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val currentDiscounts = discounts.value
    val filterModel = remember(discountViewModel) {
        discountViewModel.getOrCreateFilterViewModel(
            allDiscounts = currentDiscounts,
            defaultFilter = defaultFilter,
            context = context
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
        val targetCenter = filterButtonCenters[targetType]
        if (targetCenter == null || startBounds == Rect.Zero) {
            filterModel.triggerConsume(targetType)
            return
        }
        activeFlights.add(
            FlyingCardEvent(
                id = nextFlightId++,
                item = item,
                startBoundsInRoot = startBounds,
                targetType = targetType,
                targetCenterInRoot = targetCenter
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (discounts.value.isEmpty()) {
            ErrorScreen(ApiState.NO_DISCOUNTS)
        } else if (filterModel.showAllWatchlistView) {
            WatchlistManagerDetailView(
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
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !filterModel.showWatchlistPreview,
                        enter = fadeIn(tween(240)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            AnimatedVisibility(
                                visible = filterModel.selectedFilter == FilterType.WATCHLIST,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                WatchlistHeader(
                                    savedQueries = filterModel.savedFreetextQueries,
                                    onAddWatchlist = { filterModel.openAddWatchlistPreview() },
                                    onEditQuery = { query -> filterModel.openEditWatchlistSheet(query) },
                                    onRemoveQuery = { query -> filterModel.promptDeleteFreetextQuery(query) },
                                    onOpenAllWatchlist = { filterModel.openAllWatchlistSheet() }
                                )
                            }

                            if (filterModel.filteredDiscounts.isEmpty()) {
                                OnboardingScreen(filterModel.selectedFilter, modifier = Modifier.weight(1f))
                            } else {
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
                                                    launchFlight(
                                                        item = discount.copy(isSelected = true),
                                                        startBounds = bounds,
                                                        targetType = FilterType.SELECTED
                                                    )
                                                }
                                            },
                                            onSwipeLeftWithBounds = { bounds ->
                                                swipeStartBounds = bounds
                                                filterModel.onSwipeLeftDiscount(discount)
                                            },
                                            enableSwipe = filterModel.selectedFilter != FilterType.WATCHLIST,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val pendingDiscount = filterModel.pendingDiscountForWatchlist
                    if (filterModel.showWatchlistPreview && pendingDiscount != null) {
                        val suggestions = remember(pendingDiscount) {
                            if (pendingDiscount.id == -1) {
                                filterModel.uniqueFirstWords.take(8)
                            } else {
                                filterModel.extractSuggestionChips(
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
                    filterViewModel = filterModel,
                    modifier = Modifier,
                    onFilterButtonPositioned = { type, center ->
                        filterButtonCenters[type] = center
                    }
                )
            }

            if (filterModel.showSearchOverlay) {
                val suggestions = remember(filterModel.watchlistSheetInitialText, filterModel.pendingDiscountForWatchlist) {
                    val pending = filterModel.pendingDiscountForWatchlist
                    if (pending != null) {
                        filterModel.extractSuggestionChips(
                            title = pending.title,
                            subtitle = pending.subtitle
                        )
                    } else if (filterModel.watchlistSheetInitialText.isNotEmpty()) {
                        filterModel.extractSuggestionChips(
                            title = filterModel.watchlistSheetInitialText
                        )
                    } else {
                        emptyList()
                    }
                }
                WatchlistDetailView (
                    initialText = filterModel.watchlistSheetInitialText,
                    onDismissRequest = { filterModel.closeSearchOverlay() },
                    onSave = { query -> filterModel.saveFreetextQuery(query) }
                )
            }
        }

        AnimatedVisibility(
            visible = filterModel.queryToDeleteConfirm != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 60.dp)
        ) {
            filterModel.queryToDeleteConfirm?.let { query ->
                RemoveConfirmationBottomBar(
                    query = query,
                    onConfirm = { filterModel.confirmDeleteFreetextQuery() },
                    onDismiss = { filterModel.cancelDeleteFreetextQuery() }
                )
            }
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

@Preview("Light")
@Preview("Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DiscountScreenPreview() {
    val context = LocalContext.current
    val discountViewmodel = DiscountViewModel(context)
    discountViewmodel.overwriteDiscounts(TestData.fakeList())

    PrismatTheme {
        DiscountScreen(discountViewmodel, FilterType.ALL)
    }
}
