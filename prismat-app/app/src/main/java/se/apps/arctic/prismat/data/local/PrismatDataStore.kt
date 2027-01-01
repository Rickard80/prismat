package se.apps.arctic.prismat.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import se.apps.arctic.prismat.domain.model.Discount

val Context.dataStore by preferencesDataStore(name = "prismat_preferences")

class PrismatDataStore(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val SELECTED_FILTER_KEY = stringPreferencesKey("selected_filter")
        private val SAVED_FREETEXT_QUERIES_KEY = stringPreferencesKey("saved_freetext_queries")

        private fun storeUrlKey(storeName: String) = stringPreferencesKey("store_url_$storeName")
        private fun selectedDiscountsKey(storeName: String) = stringPreferencesKey("selected_discounts_${storeName}")
        private fun watchlistDiscountsKey(storeName: String) = stringPreferencesKey("watchlist_discounts_${storeName}")
        private fun discountListKey(storeName: String) = stringPreferencesKey("discount_list_$storeName")
    }

    /*** LAST SELECTED FILTER ***/

    val selectedFilterFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_FILTER_KEY] ?: "ALL"
    }

    suspend fun saveSelectedFilter(filter: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_FILTER_KEY] = filter
        }
    }

    suspend fun getSelectedFilter(): String {
        return selectedFilterFlow.first()
    }

    /*** STORE URL ***/

    suspend fun saveStoreUrl(storeName: String, url: String) {
        context.dataStore.edit { preferences ->
            val key = storeUrlKey(storeName)
            val oldUrl = preferences[key]

            if (oldUrl != null && oldUrl != url) {
                deleteStoreInformation(storeName, preferences)
            }

            preferences[key] = url
        }
    }

    fun deleteStoreInformation(storeName: String, preferences: MutablePreferences) {
        preferences.remove(selectedDiscountsKey(storeName))
        preferences.remove(watchlistDiscountsKey(storeName))
        preferences.remove(discountListKey(storeName))
    }

    /*** GENERIC JSON DATASTORE HELPERS ***/

    private suspend inline fun <reified T> getJsonData(key: Preferences.Key<String>): T? {
        val json = context.dataStore.data.first()[key] ?: return null
        return try {
            val type = object : TypeToken<T>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun <T> saveJsonData(key: Preferences.Key<String>, data: T) {
        context.dataStore.edit { preferences ->
            preferences[key] = gson.toJson(data)
        }
    }

    /*** DISCOUNT IDS ***/

    suspend fun getSelectedDiscountIds(storeName: String): Set<Int> {
        return getJsonData<Set<Int>>(selectedDiscountsKey(storeName)) ?: emptySet()
    }

    suspend fun saveSelectedDiscountIds(storeName: String, ids: Set<Int>) {
        saveJsonData(selectedDiscountsKey(storeName), ids)
    }

    /*** PERMANENT SAVED FREETEXT QUERIES ***/

    suspend fun getSavedFreetextQueries(): List<String> {
        return getJsonData<List<String>>(SAVED_FREETEXT_QUERIES_KEY) ?: emptyList()
    }

    suspend fun saveSavedFreetextQueries(queries: List<String>) {
        saveJsonData(SAVED_FREETEXT_QUERIES_KEY, queries)
    }

    /*** DISCOUNT LISTS FOR EACH STORE ***/

    suspend fun saveDiscountsForUrl(storeName: String, discounts: List<Discount>) {
        saveJsonData(discountListKey(storeName), discounts)
    }

    suspend fun getDiscountsForUrl(storeName: String): List<Discount> {
        val discounts = getJsonData<List<Discount>>(discountListKey(storeName)) ?: emptyList()
        // Filter out any legacy invalid cached items with null fields from reflection
        return discounts.filter { item ->
            @Suppress("SENSELESS_COMPARISON")
            item != null && item.store != null
        }
    }
}
