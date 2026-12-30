package se.apps.arctic.prismat.presentation.discounts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.domain.model.ApiState
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.domain.viewmodels.DiscountViewModel
import se.apps.arctic.prismat.domain.viewmodels.FilterViewModel
import se.apps.arctic.prismat.presentation.components.DiscountItem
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscountScreen(
    discountViewModel: DiscountViewModel,
    defaultFilter: FilterType = FilterType.NONE
) {
    val discounts = discountViewModel.items.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
        }
        else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                AnimatedVisibility(
                    visible = filterModel.selectedFilter == FilterType.FAVORITE,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    FavoritesHeader(
                        savedQueries = filterModel.savedFreetextQueries,
                        onAddFavorite = { filterModel.openAddFavoriteSheet() },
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
                                onSwipeLeft = { filterModel.onSwipeLeftDiscount(discount) },
                                enableSwipe = filterModel.selectedFilter != FilterType.FAVORITE,
                                modifier = Modifier.animateItemPlacement()
                            )
                        }
                    }
                }

                FilterBar(filterModel, Modifier.padding(vertical = Theme.spacing.quarter))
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
    }

}

@Preview
@Composable
fun DiscountScreenPreview() {
    val context = LocalContext.current
    val discountViewmodel = DiscountViewModel(context)
    discountViewmodel.overwriteDiscounts(TestData.fakeList())

    PrismatTheme {
        DiscountScreen(discountViewmodel, FilterType.ALL)
    }
}
