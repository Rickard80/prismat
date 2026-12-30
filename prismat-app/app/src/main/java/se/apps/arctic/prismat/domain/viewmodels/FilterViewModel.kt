package se.apps.arctic.prismat.domain.viewmodels

import android.content.Context
import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.data.local.PrismatDataStore
import se.apps.arctic.prismat.data.local.TestData
import se.apps.arctic.prismat.data.local.TestData.willysDiscounts
import se.apps.arctic.prismat.domain.model.Constants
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
    var selectedDiscountIds by mutableStateOf<Set<Int>>(
        allDiscounts.filter { it.isSelected }.map { it.id }.toSet()
    )
    var savedFreetextQueries by mutableStateOf<List<String>>(emptyList())

    var selectedConsumeTrigger by mutableStateOf(0L)
    var favoriteConsumeTrigger by mutableStateOf(0L)

    // UI Navigation and Modal States
    var showSaveFavoriteSheet by mutableStateOf(false)
    var showFavoritePreview by mutableStateOf(false)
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
                    isFavorite = true
                )
            }
    }

    fun triggerConsume(filterType: FilterType) {
        val now = System.currentTimeMillis()
        when (filterType) {
            FilterType.SELECTED -> selectedConsumeTrigger = now
            FilterType.FAVORITE -> favoriteConsumeTrigger = now
            else -> Unit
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
        pendingDiscountForFavorite = discount
        favoriteSheetInitialText = "" // Empty initial text when adding favorite from swipe
        editingQueryOldValue = null
        showSaveFavoriteSheet = false
        showFavoritePreview = true
    }

    fun openAddFavoriteSheet() {
        pendingDiscountForFavorite = null
        favoriteSheetInitialText = "" // Empty initial text
        editingQueryOldValue = null
        showFavoritePreview = false
        showSaveFavoriteSheet = true
    }

    fun openAddFavoritePreview() {
        val sampleWords = uniqueFirstWords.take(3).joinToString(separator = ", ")
        val titleText = appContext?.getString(R.string.placeholder_title, sampleWords) ?: "E.g. $sampleWords…"
        val subtitleText = appContext?.getString(R.string.placeholder_subtitle) ?: "detail description"
        val comparePriceText = appContext?.getString(R.string.placeholder_compare_price) ?: "unit price"

        pendingDiscountForFavorite = Discount(
            id = -1,
            title = titleText,
            subtitle = subtitleText,
            price = "---",
            discount = 0,
            comparePrice = comparePriceText,
            store = se.apps.arctic.prismat.domain.SupportedStores.WILLYS,
            isSelected = false,
            isFavorite = false
        )
        favoriteSheetInitialText = ""
        editingQueryOldValue = null
        showSaveFavoriteSheet = false
        showFavoritePreview = true
    }

    fun openEditFavoriteSheet(query: String) {
        pendingDiscountForFavorite = null
        favoriteSheetInitialText = query // Prefilled with query being edited
        editingQueryOldValue = query
        showFavoritePreview = false
        showSaveFavoriteSheet = true
    }

    fun closeFavoritePreview() {
        showFavoritePreview = false
        pendingDiscountForFavorite = null
        editingQueryOldValue = null
        favoriteSheetInitialText = ""
    }

    fun closeSaveFavoriteSheet() {
        showSaveFavoriteSheet = false
        pendingDiscountForFavorite = null
        editingQueryOldValue = null
        favoriteSheetInitialText = ""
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
                favoriteConsumeTrigger = System.currentTimeMillis()
            }

            if (prismatDataStore != null) {
                viewModelScope.launch {
                    prismatDataStore.saveSavedFreetextQueries(savedFreetextQueries)
                }
            }
        }
        closeSaveFavoriteSheet()
        showFavoritePreview = false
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
