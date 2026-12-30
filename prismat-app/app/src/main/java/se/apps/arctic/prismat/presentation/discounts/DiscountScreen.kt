package se.apps.arctic.prismat.presentation.discounts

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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import se.apps.arctic.prismat.domain.viewmodels.FilterViewModel
import se.apps.arctic.prismat.presentation.components.DiscountItem
import se.apps.arctic.prismat.presentation.components.FavoritePreviewOverlay
import se.apps.arctic.prismat.presentation.components.FlyingCardEvent
import se.apps.arctic.prismat.presentation.components.FlyingCardOverlay
import se.apps.arctic.prismat.presentation.components.RemoveConfirmationBottomBar
import se.apps.arctic.prismat.presentation.components.SaveFavoriteBottomSheet
import se.apps.arctic.prismat.presentation.components.filterbar.FilterBar
import se.apps.arctic.prismat.presentation.errorscreen.ErrorScreen
import se.apps.arctic.prismat.presentation.favorites.FavoritesHeader
import se.apps.arctic.prismat.presentation.favorites.FavoritesManagerDetailView
import se.apps.arctic.prismat.presentation.onboardingscreen.OnboardingScreen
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

    val currentDiscounts by remember { derivedStateOf { discounts.value } }
    val filterModel = remember {
        FilterViewModel(
            allDiscounts = currentDiscounts,
            defaultFilter,
            context = context
        )
    }

    LaunchedEffect(currentDiscounts) {
        if (currentDiscounts.isNotEmpty()) {
            filterModel.allDiscounts = currentDiscounts
        }
    }

    val listStates = remember {
        FilterType.entries.associateWith { LazyListState() }
    }
    val filterButtonCenters = remember { mutableStateMapOf<FilterType, Offset>() }
    val activeFlights = remember { mutableStateListOf<FlyingCardEvent>() }
    var nextFlightId by remember { mutableLongStateOf(0L) }
    var swipeStartBounds by remember { mutableStateOf(Rect.Zero) }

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
        } else if (filterModel.showAllFavoritesView) {
            FavoritesManagerDetailView(
                savedQueries = filterModel.savedFreetextQueries,
                onUpdateQuery = { oldQuery, newQuery ->
                    filterModel.updateFreetextQuery(oldQuery, newQuery)
                },
                onRemoveQuery = { query ->
                    filterModel.promptDeleteFreetextQuery(query)
                },
                onBack = { filterModel.closeAllFavoritesSheet() }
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
                        visible = !filterModel.showFavoritePreview,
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
                                visible = filterModel.selectedFilter == FilterType.FAVORITE,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                FavoritesHeader(
                                    savedQueries = filterModel.savedFreetextQueries,
                                    onAddFavorite = { filterModel.openAddFavoritePreview() },
                                    onEditQuery = { query -> filterModel.openEditFavoriteSheet(query) },
                                    onRemoveQuery = { query -> filterModel.promptDeleteFreetextQuery(query) },
                                    onOpenAllFavorites = { filterModel.openAllFavoritesSheet() }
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
                                            enableSwipe = filterModel.selectedFilter != FilterType.FAVORITE,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val pendingDiscount = filterModel.pendingDiscountForFavorite
                    if (filterModel.showFavoritePreview && pendingDiscount != null) {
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
                        FavoritePreviewOverlay(
                            discount = pendingDiscount,
                            startBoundsInRoot = swipeStartBounds,
                            suggestions = suggestions,
                            matchingDiscountsForQuery = { query ->
                                filterModel.findMatchesForQuery(query)
                            },
                            onCancel = { _ ->
                                focusManager.clearFocus()
                                filterModel.closeFavoritePreview()
                            },
                            onSave = { query, exitBounds ->
                                focusManager.clearFocus()
                                val isPlaceholder = pendingDiscount.id == -1
                                filterModel.saveFreetextQuery(query, triggerTabBounce = true)
                                if (!isPlaceholder) {
                                    launchFlight(
                                        item = pendingDiscount.copy(isFavorite = true),
                                        startBounds = exitBounds,
                                        targetType = FilterType.FAVORITE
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

            if (filterModel.showSaveFavoriteSheet) {
                val suggestions = remember(filterModel.favoriteSheetInitialText, filterModel.pendingDiscountForFavorite) {
                    val pending = filterModel.pendingDiscountForFavorite
                    if (pending != null) {
                        filterModel.extractSuggestionChips(
                            title = pending.title,
                            subtitle = pending.subtitle
                        )
                    } else if (filterModel.favoriteSheetInitialText.isNotEmpty()) {
                        filterModel.extractSuggestionChips(
                            title = filterModel.favoriteSheetInitialText
                        )
                    } else {
                        emptyList()
                    }
                }
                SaveFavoriteBottomSheet(
                    initialText = filterModel.favoriteSheetInitialText,
                    isEditing = filterModel.editingQueryOldValue != null,
                    suggestions = suggestions,
                    onDismissRequest = { filterModel.closeSaveFavoriteSheet() },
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
