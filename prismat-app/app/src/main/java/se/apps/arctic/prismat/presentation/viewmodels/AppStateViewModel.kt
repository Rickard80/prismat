package se.apps.arctic.prismat.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.PrismatDataStore
import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.domain.model.Constants
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType

/**
 * ViewModel responsible for managing discount filtering state, freetext query persistence
 * via [PrismatDataStore], selected discount states, and watchlist sheet/modal navigation flows.
 */
class AppStateViewModel(
    application: Application,
    allDiscounts: List<Discount> = emptyList(),
    defaultFilter: FilterType = FilterType.NONE
) : AndroidViewModel(application) {

    private val prismatDataStore = PrismatDataStore(application)

    // UI State & Properties
    var allDiscounts by mutableStateOf(allDiscounts)
    var selectedFilter by mutableStateOf(defaultFilter)
    var selectedDiscountIds by mutableStateOf(
        allDiscounts.filter { it.isSelected }.map { it.id }.toSet()
    )
    var savedFreetextQueries by mutableStateOf<List<String>>(emptyList())

    var selectedConsumeTrigger by mutableLongStateOf(0L)
    var watchlistConsumeTrigger by mutableLongStateOf(0L)

    // UI Navigation and Modal States
    var showEditWatchListItemSheet by mutableStateOf(false)
    var showWatchlistPreview by mutableStateOf(false)
    var watchlistSheetInitialText by mutableStateOf("")
    var editingQueryOldValue by mutableStateOf<String?>(null)
    var pendingDiscountForWatchlist by mutableStateOf<Discount?>(null)

    var queryToDeleteConfirm by mutableStateOf<String?>(null)
    var showAllWatchlistView by mutableStateOf(false)

    // Initialization & DataStore Loading
    init {
        viewModelScope.launch {
            val loadedSelectedIds = mutableSetOf<Int>()
            val stores = mutableSetOf<SupportedStores>()
            for (discount in allDiscounts) {
                @Suppress("SENSELESS_COMPARISON")
                if (discount.store != null) {
                    stores.add(discount.store)
                }
            }

            for (store in stores) {
                val storeName = try { store.name } catch (_: Exception) { store.storeName }
                val selectedIds = prismatDataStore.getSelectedDiscountIds(storeName)
                loadedSelectedIds.addAll(selectedIds)
            }

            selectedDiscountIds = loadedSelectedIds
            savedFreetextQueries = prismatDataStore.getSavedFreetextQueries()

            val savedFilterStr = prismatDataStore.getSelectedFilter()
            selectedFilter = try {
                FilterType.valueOf(savedFilterStr)
            } catch (_: Exception) {
                FilterType.ALL
            }
        }
    }

    // Filtering & Query Matching
    val uniqueFirstWords: List<String>
        get() = allDiscounts.map { it.title.substringBefore(" ") }.distinct()

    private fun isDiscountMatchingFreetext(discount: Discount): Boolean {
        return savedFreetextQueries.isNotEmpty() && savedFreetextQueries.any { query ->
            matchesQuery(discount, query)
        }
    }

    fun matchesQuery(discount: Discount, rawQuery: String): Boolean {
        val keywords = rawQuery.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (keywords.isEmpty()) return false
        return keywords.all { keyword ->
            discount.title.contains(keyword, ignoreCase = true) ||
                (discount.subtitle?.contains(keyword, ignoreCase = true) == true)
        }
    }

    fun findMatchesForQuery(rawQuery: String): List<Discount> {
        if (rawQuery.isBlank()) return emptyList()
        return allDiscounts
            .filter { matchesQuery(it, rawQuery) }
            .map { discount ->
                discount.copy(
                    isSelected = selectedDiscountIds.contains(discount.id),
                    onWatchlist = isDiscountMatchingFreetext(discount)
                )
            }
    }

    val filteredDiscounts: List<Discount> by derivedStateOf {
        when (selectedFilter) {
            FilterType.ALL -> allDiscounts.map { discount ->
                discount.copy(
                    isSelected = selectedDiscountIds.contains(discount.id),
                    onWatchlist = isDiscountMatchingFreetext(discount)
                )
            }
            FilterType.SELECTED -> allDiscounts.filter { it.id in selectedDiscountIds }.map { discount ->
                discount.copy(
                    isSelected = false,
                    onWatchlist = isDiscountMatchingFreetext(discount)
                )
            }
            FilterType.WATCHLIST -> allDiscounts.filter { discount ->
                isDiscountMatchingFreetext(discount)
            }.map { discount ->
                discount.copy(
                    isSelected = selectedDiscountIds.contains(discount.id),
                    onWatchlist = false
                )
            }
            else -> emptyList()
        }
    }

    // Watchlist & Freetext Query Operations
    fun triggerConsume(filterType: FilterType) {
        val now = System.currentTimeMillis()
        when (filterType) {
            FilterType.SELECTED -> selectedConsumeTrigger = now
            FilterType.WATCHLIST -> watchlistConsumeTrigger = now
            else -> Unit
        }
    }

    fun setFilter(filterType: FilterType) {
        selectedFilter = filterType
        viewModelScope.launch {
            cancelDeleteFreetextQuery()
            closeSearchOverlay()
            prismatDataStore.saveSelectedFilter(filterType.name)
        }
    }

    fun toggleDiscountSelection(discountId: Int): Boolean {
        val discount = filteredDiscounts.find { it.id == discountId } ?: allDiscounts.find { it.id == discountId }

        val isAdding = !selectedDiscountIds.contains(discountId)
        selectedDiscountIds = if (isAdding) {
            selectedDiscountIds + discountId
        } else {
            selectedDiscountIds - discountId
        }

        @Suppress("SENSELESS_COMPARISON")
        if (discount != null && discount.store != null) {
            val storeName = try { discount.store.name } catch (_: Exception) { discount.store.storeName }
            viewModelScope.launch {
                prismatDataStore.saveSelectedDiscountIds(storeName, selectedDiscountIds)
            }
        }
        return isAdding
    }

    fun saveFreetextQuery(rawQuery: String, triggerTabBounce: Boolean = true) {
        val query = rawQuery.trim()
        if (query.isNotEmpty()) {
            val currentList = savedFreetextQueries.toMutableList()
            if (editingQueryOldValue != null) {
                val index = currentList.indexOf(editingQueryOldValue)
                if (index != -1) {
                    currentList[index] = query
                } else {
                    currentList.remove(query)
                    currentList.add(query)
                }
            } else {
                currentList.remove(query)
                currentList.add(query)
            }
            savedFreetextQueries = currentList
            if (triggerTabBounce && editingQueryOldValue == null) {
                watchlistConsumeTrigger = System.currentTimeMillis()
            }

            viewModelScope.launch {
                prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
            }
        }
        closeSearchOverlay()
        showWatchlistPreview = false
    }

    fun updateFreetextQuery(oldQuery: String, rawNewQuery: String) {
        val newQuery = rawNewQuery.trim()
        if (newQuery.isNotEmpty()) {
            val currentList = savedFreetextQueries.toMutableList()
            val index = currentList.indexOf(oldQuery)
            if (index != -1) {
                currentList[index] = newQuery
            } else {
                currentList.remove(newQuery)
                currentList.add(newQuery)
            }
            savedFreetextQueries = currentList

            viewModelScope.launch {
                prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
            }
        }
    }

    fun promptDeleteFreetextQuery(query: String) {
        queryToDeleteConfirm = query
    }

    fun confirmDeleteFreetextQuery() {
        val query = queryToDeleteConfirm ?: return
        savedFreetextQueries = savedFreetextQueries.filterNot { it == query }
        queryToDeleteConfirm = null

        viewModelScope.launch {
            prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
        }
    }

    fun cancelDeleteFreetextQuery() {
        queryToDeleteConfirm = null
    }

    // Modal & Sheet Navigation Actions
    private fun resetModalStates() {
        showEditWatchListItemSheet = false
        showWatchlistPreview = false
        watchlistSheetInitialText = ""
        editingQueryOldValue = null
        pendingDiscountForWatchlist = null
    }

    fun onSwipeLeftDiscount(discount: Discount) {
        resetModalStates()
        pendingDiscountForWatchlist = discount
        showWatchlistPreview = true
    }

    fun openAddWatchlistPreview() {
        val sampleWords = uniqueFirstWords.take(3).joinToString(separator = ", ")
        val titleText = getApplication<Application>().getString(R.string.placeholder_title, sampleWords)
        val subtitleText = getApplication<Application>().getString(R.string.placeholder_subtitle)
        val comparePriceText = getApplication<Application>().getString(R.string.placeholder_compare_price)
        val priceText = getApplication<Application>().getString(R.string.placeholder_discount)

        cancelDeleteFreetextQuery()
        resetModalStates()

        pendingDiscountForWatchlist = Constants.placeholderDiscount(
            title = titleText,
            subtitle = subtitleText,
            price = priceText,
            comparePrice = comparePriceText
        )
        showWatchlistPreview = true
    }

    fun openEditWatchlistSheet(query: String) {
        cancelDeleteFreetextQuery()
        resetModalStates()
        watchlistSheetInitialText = query
        editingQueryOldValue = query
        showEditWatchListItemSheet = true
    }

    fun closeWatchlistPreview() {
        resetModalStates()
    }

    fun closeSearchOverlay() {
        resetModalStates()
    }

    fun openAllWatchlistSheet() {
        cancelDeleteFreetextQuery()
        showAllWatchlistView = true
    }

    fun closeAllWatchlistSheet() {
        cancelDeleteFreetextQuery()
        showAllWatchlistView = false
    }
}
