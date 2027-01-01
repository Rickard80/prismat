package se.apps.arctic.prismat.domain.viewmodels

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.PrismatDataStore
import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType

class FilterViewModel(
    allDiscounts: List<Discount>,
    defaultFilter: FilterType = FilterType.NONE,
    context: Context? = null
) : ViewModel() {
    private val appContext = context?.applicationContext
    private val prismatDataStore = appContext?.let { PrismatDataStore(it) }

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

    init {
        if (prismatDataStore != null) {
            viewModelScope.launch {
                // Read saved selected discount IDs based on store.name
                val loadedSelectedIds = mutableSetOf<Int>()
                val stores = allDiscounts.map { it.store }.toSet()

                for (store in stores) {
                    val selectedIds = prismatDataStore.getSelectedDiscountIds(store.name)
                    loadedSelectedIds.addAll(selectedIds)
                }

                selectedDiscountIds = loadedSelectedIds
                savedFreetextQueries = prismatDataStore.getSavedFreetextQueries()

                // Read last selected filter
                val savedFilterStr = prismatDataStore.getSelectedFilter()

                selectedFilter = try {
                    FilterType.valueOf(savedFilterStr)
                } catch (_: Exception) {
                    FilterType.ALL
                }
            }
        }
    }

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

    fun triggerConsume(filterType: FilterType) {
        val now = System.currentTimeMillis()
        when (filterType) {
            FilterType.SELECTED -> selectedConsumeTrigger = now
            FilterType.WATCHLIST -> watchlistConsumeTrigger = now
            else -> Unit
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

    fun setFilter(filterType: FilterType) {
        selectedFilter = filterType
        if (prismatDataStore != null) {
            viewModelScope.launch {
                cancelDeleteFreetextQuery()
                closeSearchOverlay()
                prismatDataStore.saveSelectedFilter(filterType.name)
            }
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

        if (prismatDataStore != null && discount != null) {
            viewModelScope.launch {
                prismatDataStore.saveSelectedDiscountIds(discount.store.name, selectedDiscountIds)
            }
        }
        return isAdding
    }

    fun onSwipeLeftDiscount(discount: Discount) {
        pendingDiscountForWatchlist = discount
        watchlistSheetInitialText = "" // Empty initial text when adding favorite from swipe
        editingQueryOldValue = null
        showEditWatchListItemSheet = false
        showWatchlistPreview = true
    }

    fun openAddWatchlistPreview() {
        val sampleWords = uniqueFirstWords.take(3).joinToString(separator = ", ")
        val titleText = appContext?.getString(R.string.placeholder_title, sampleWords) ?: "E.g. $sampleWords…"
        val subtitleText = appContext?.getString(R.string.placeholder_subtitle) ?: "detail description"
        val comparePriceText = appContext?.getString(R.string.placeholder_compare_price) ?: "unit price"
        val priceText = appContext?.getString(R.string.placeholder_discount) ?: "discount"

        cancelDeleteFreetextQuery()

        pendingDiscountForWatchlist = Discount(
            id = -1,
            title = titleText,
            subtitle = subtitleText,
            price = priceText,
            discount = 0,
            comparePrice = comparePriceText,
            store = SupportedStores.PLACEHOLDER_STORE,
            isSelected = false,
            onWatchlist = false
        )
        watchlistSheetInitialText = ""
        editingQueryOldValue = null
        showEditWatchListItemSheet = false
        showWatchlistPreview = true
    }

    fun openEditWatchlistSheet(query: String) {
        cancelDeleteFreetextQuery()
        pendingDiscountForWatchlist = null
        watchlistSheetInitialText = query // Prefilled with query being edited
        editingQueryOldValue = query
        showWatchlistPreview = false
        showEditWatchListItemSheet = true
    }

    fun closeWatchlistPreview() {
        showWatchlistPreview = false
        pendingDiscountForWatchlist = null
        editingQueryOldValue = null
        watchlistSheetInitialText = ""
    }

    fun closeSearchOverlay() {
        showEditWatchListItemSheet = false
        pendingDiscountForWatchlist = null
        editingQueryOldValue = null
        watchlistSheetInitialText = ""
        showWatchlistPreview = false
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
                currentList.add(query) // Append newly added query
            }
            savedFreetextQueries = currentList
            if (triggerTabBounce && editingQueryOldValue == null) {
                watchlistConsumeTrigger = System.currentTimeMillis()
            }

            if (prismatDataStore != null) {
                viewModelScope.launch {
                    prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
                }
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

            if (prismatDataStore != null) {
                viewModelScope.launch {
                    prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
                }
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

        if (prismatDataStore != null) {
            viewModelScope.launch {
                prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
            }
        }
    }

    fun cancelDeleteFreetextQuery() {
        queryToDeleteConfirm = null
    }

    fun openAllWatchlistSheet() {
        cancelDeleteFreetextQuery()
        showAllWatchlistView = true
    }

    fun closeAllWatchlistSheet() {
        cancelDeleteFreetextQuery()
        showAllWatchlistView = false
    }

    fun extractSuggestionChips(title: String, subtitle: String? = null): List<String> {
        if (title.isBlank()) return emptyList()

        val fullText = if (subtitle.isNullOrBlank()) title else "$title $subtitle"

        val quantityRegex = Regex("(?i)\\b\\d+([.,]\\d+)?\\s*(g|kg|mg|l|dl|cl|ml|p|st|pack|pk)\\b")
        val multiPackRegex = Regex("(?i)\\b\\d+\\s*x\\s*\\d+([.,]\\d+)?\\s*(g|kg|l|dl|cl|ml|st)?\\b")
        val percentageRegex = Regex("(?i)\\b\\d+([.,]\\d+)?\\s*%\\b")
        val pureNumberRegex = Regex("\\b\\d+([.,]\\d+)?\\b")
        val standaloneUnits = setOf("g", "kg", "mg", "l", "dl", "cl", "ml", "p", "st", "pack", "pk", "%")

        val words = fullText.split(Regex("\\s+"))

        return words.map { word ->
            word.trim(',', '.', '!', '?', ':', ';', '(', ')', '[', ']', '{', '}')
        }.filter { word ->
            word.isNotBlank() &&
                    word.length > 1 &&
                    !quantityRegex.matches(word) &&
                    !multiPackRegex.matches(word) &&
                    !percentageRegex.matches(word) &&
                    !pureNumberRegex.matches(word) &&
                    !standaloneUnits.contains(word.lowercase())
        }.distinct()
    }
}
