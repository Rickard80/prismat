package se.apps.arctic.prismat.presentation.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.data.local.PrismatDataStore
import se.apps.arctic.prismat.data.remote.ApiService
import se.apps.arctic.prismat.data.remote.model.stores.StoreItem
import se.apps.arctic.prismat.data.remote.model.willys.StoreWillys
import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.domain.model.ApiState
import se.apps.arctic.prismat.domain.model.Constants
import se.apps.arctic.prismat.domain.model.Discount
import kotlin.math.abs
import kotlin.math.roundToInt

class RepositoryViewModel(application: Application) : AndroidViewModel(application) {
    val prismatDataStore = PrismatDataStore(application)
    private val _items = MutableStateFlow<List<Discount>>(emptyList())
    private val apiService = ApiService()
    private var gettingStores = false

    val items: StateFlow<List<Discount>> = _items
    var apiState by mutableStateOf(ApiState.LOADING)
        private set
    var error by mutableStateOf("")
        private set

    val hasDiscounts get() = _items.value.isNotEmpty()

    fun updateNetworkStatus(isConnected: Boolean) {
        if (isConnected) {
            if (!hasDiscounts || apiState == ApiState.NO_INTERNET || apiState == ApiState.ERROR) {
                viewModelScope.launch { loadDiscounts() }
            }
        } else {
            if (!hasDiscounts) {
                apiState = ApiState.NO_INTERNET
                error = "no internet connection"
            }
        }
    }

    suspend fun loadDiscounts() {
        if (gettingStores) return

        gettingStores = true
        error = ""
        apiState = ApiState.LOADING

        try {
            val stores = apiService.getStores()
            val storeItems = apiService.extractDiscountURLFrom(stores)

            val allDiscounts = mutableListOf<Discount>()

            for (storeItem in storeItems) {
                val storeName = storeItem.name.name
                val storeUrl = storeItem.url

                // Save store url (handles weekly mismatch cleanup of old URLs' discounts and selected IDs)
                prismatDataStore.saveStoreUrl(storeName, storeUrl)

                // Check cached discounts for this storeItem.url first
                var discounts = prismatDataStore.getDiscountsForUrl(storeName)

                if (discounts.isEmpty()) {
                    discounts = fetchDiscounts(storeItem)
                    if (discounts.isNotEmpty()) {
                        prismatDataStore.saveDiscountsForUrl(storeName, discounts)
                    }
                }

                allDiscounts.addAll(discounts)
            }

            allDiscounts.sortWith(compareBy { it.title })
            _items.value = allDiscounts

            apiState = ApiState.SUCCESS
            gettingStores = false
        } catch (e: Exception) {
            e.localizedMessage?.let { Log.d(Constants.LOGCAT_FILTER, it) }
            error = "loading discounts: " + (e.localizedMessage ?: ApiState.ERROR.toString())
            apiState = ApiState.ERROR
            gettingStores = false
        }
    }

    private suspend fun fetchDiscounts(storeItem: StoreItem): List<Discount> {
        return when (storeItem.name) {
            SupportedStores.WILLYS -> fetchProductsForStore(storeItem.url, SupportedStores.WILLYS)
            SupportedStores.PLACEHOLDER_STORE -> emptyList()
        }
    }

    private suspend fun fetchProductsForStore(url: String, store: SupportedStores): List<Discount> {
        Log.d(Constants.LOGCAT_FILTER, "URL ($store): $url")
        val product: StoreWillys = try {
            when (store) {
                SupportedStores.WILLYS -> apiService.getWillysProducts(url)
                SupportedStores.PLACEHOLDER_STORE -> null
            } ?: return emptyList()
        } catch (e: Exception) {
            error = "fetching discounts: " + (e.localizedMessage ?: ApiState.ERROR.toString())
            apiState = ApiState.ERROR
            return emptyList()
        }

        val list = mutableListOf<Discount>()

        product.paginationData.items.forEach { item ->
            if (item.savingsAmount != 0.0) {
                val promo = item.potentialPromotions.firstOrNull()
                val hasSpecialOffer = promo?.conditionLabelFormatted?.isNotEmpty() == true
                val quantity = if (promo == null || promo.qualifyingCount == 0) 1 else promo.qualifyingCount

                val price = item.priceValue * quantity
                val savedPrice = price - abs(item.savingsAmount)
                val percentage = 100 - (savedPrice / price * 100).roundToInt()

                val specialOffer = if (promo != null) {
                    "${promo.conditionLabelFormatted} ${promo.rewardLabel}".replace("+pant", "").trim()
                } else {
                    ""
                }
                var comparePrice = item.comparePrice ?: ""
                var unit = promo?.conditionLabel ?: ""

                if (promo?.comparePrice?.isNotEmpty() == true) {
                    unit = if (promo.comparePrice.endsWith(item.comparePriceUnit)) "" else "/" + item.comparePriceUnit
                    comparePrice = promo.comparePrice.ifEmpty { item.comparePrice ?: "" }
                }

                // Deterministic ID generation based on store and product code/name
                val productIdentifier = item.code.ifEmpty { item.name }
                val deterministicId = "${store.name}_$productIdentifier".hashCode()

                list.add(
                    Discount(
                        id = deterministicId,
                        title = item.name,
                        subtitle = item.productLine2,
                        price = if (hasSpecialOffer) specialOffer else "${savedPrice.roundToInt()} ${item.priceUnit}",
                        discount = percentage,
                        comparePrice = "$comparePrice$unit",
                        store = store,
                        isSelected = false,
                        onWatchlist = false,
                    )
                )
            }
        }

        return list
    }

    fun overwriteDiscounts(list: List<Discount>) {
        _items.value = list
    }
}
