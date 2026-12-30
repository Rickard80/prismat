package se.apps.arctic.prismat.domain.viewmodels

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.data.local.PrismatDataStore
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType

class FilterViewModel(
    allDiscounts: List<Discount>,
    defaultFilter: FilterType = FilterType.NONE,
    context: Context? = null
) : ViewModel() {
    private val prismatDataStore = context?.let { PrismatDataStore(it) }

    var allDiscounts by mutableStateOf(allDiscounts)
    var selectedFilter by mutableStateOf(defaultFilter)
    var selectedDiscountIds by mutableStateOf<Set<Int>>(
        allDiscounts.filter { it.isSelected }.map { it.id }.toSet()
    )
    var savedFreetextQueries by mutableStateOf<List<String>>(emptyList())

    var selectedFlashTrigger by mutableStateOf(0L)
    var favoriteFlashTrigger by mutableStateOf(0L)

    // UI Navigation and Modal States
    var showSaveFavoriteSheet by mutableStateOf(false)
    var favoriteSheetInitialText by mutableStateOf("")
    var editingQueryOldValue by mutableStateOf<String?>(null)
    var pendingDiscountForFavorite by mutableStateOf<Discount?>(null)

    var queryToDeleteConfirm by mutableStateOf<String?>(null)
    var showAllFavoritesView by mutableStateOf(false)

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
                } catch (e: Exception) {
                    FilterType.ALL
                }
            }
        }
    }

    private fun isDiscountMatchingFreetext(discount: Discount): Boolean {
        if (savedFreetextQueries.isEmpty()) return false
        return savedFreetextQueries.any { query ->
            discount.title.contains(query, ignoreCase = true) ||
                    (discount.subtitle?.contains(query, ignoreCase = true) == true)
        }
    }

    val filteredDiscounts: List<Discount> by derivedStateOf {
        when (selectedFilter) {
            FilterType.ALL -> allDiscounts.map { discount ->
                discount.copy(
                    isSelected = selectedDiscountIds.contains(discount.id),
                    isFavorite = isDiscountMatchingFreetext(discount)
                )
            }
            FilterType.SELECTED -> allDiscounts.filter { it.id in selectedDiscountIds }.map { discount ->
                discount.copy(
                    isSelected = false,
                    isFavorite = isDiscountMatchingFreetext(discount)
                )
            }
            FilterType.FAVORITE -> allDiscounts.filter { discount ->
                isDiscountMatchingFreetext(discount)
            }.map { discount ->
                discount.copy(
                    isSelected = selectedDiscountIds.contains(discount.id),
                    isFavorite = false
                )
            }
            else -> emptyList()
        }
    }

    fun setFilter(filterType: FilterType) {
        selectedFilter = filterType
        if (prismatDataStore != null) {
            viewModelScope.launch {
                prismatDataStore.saveSelectedFilter(filterType.name)
            }
        }
    }

    fun toggleDiscountSelection(discountId: Int) {
        val discount = filteredDiscounts.find { it.id == discountId } ?: allDiscounts.find { it.id == discountId }

        val isAdding = !selectedDiscountIds.contains(discountId)
        selectedDiscountIds = if (isAdding) {
            selectedDiscountIds + discountId
        } else {
            selectedDiscountIds - discountId
        }

        if (isAdding) {
            selectedFlashTrigger = System.currentTimeMillis()
        }

        if (prismatDataStore != null && discount != null) {
            viewModelScope.launch {
                prismatDataStore.saveSelectedDiscountIds(discount.store.name, selectedDiscountIds)
            }
        }
    }

    fun toggleDiscountFavorite(discountId: Int) {
        val discount = filteredDiscounts.find { it.id == discountId } ?: allDiscounts.find { it.id == discountId }
        if (discount != null) {
            onSwipeLeftDiscount(discount)
        }
    }

    fun onSwipeLeftDiscount(discount: Discount) {
        pendingDiscountForFavorite = discount
        favoriteSheetInitialText = "" // Empty initial text when adding favorite from swipe
        editingQueryOldValue = null
        showSaveFavoriteSheet = true
    }

    fun openAddFavoriteSheet() {
        pendingDiscountForFavorite = null
        favoriteSheetInitialText = "" // Empty initial text
        editingQueryOldValue = null
        showSaveFavoriteSheet = true
    }

    fun openEditFavoriteSheet(query: String) {
        pendingDiscountForFavorite = null
        favoriteSheetInitialText = query // Prefilled with query being edited
        editingQueryOldValue = query
        showSaveFavoriteSheet = true
    }

    fun closeSaveFavoriteSheet() {
        showSaveFavoriteSheet = false
        pendingDiscountForFavorite = null
        editingQueryOldValue = null
        favoriteSheetInitialText = ""
    }

    fun saveFreetextQuery(rawQuery: String) {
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
            favoriteFlashTrigger = System.currentTimeMillis()

            if (prismatDataStore != null) {
                viewModelScope.launch {
                    prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
                }
            }
        }
        closeSaveFavoriteSheet()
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
            favoriteFlashTrigger = System.currentTimeMillis()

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

    fun openAllFavoritesSheet() {
        showAllFavoritesView = true
    }

    fun closeAllFavoritesSheet() {
        showAllFavoritesView = false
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
