package se.apps.arctic.prismat.data.remote

import se.apps.arctic.prismat.data.remote.endpoints.Endpoints
import se.apps.arctic.prismat.data.remote.model.stores.StoreItem
import se.apps.arctic.prismat.data.remote.model.stores.Stores
import se.apps.arctic.prismat.data.remote.model.willys.StoreWillys
import se.apps.arctic.prismat.data.remote.provider.ApiServiceProvider
import se.apps.arctic.prismat.domain.model.Constants

class ApiService : Endpoints {
    private val service: Endpoints = ApiServiceProvider(Constants.BASE_URL).invoke()

    override suspend fun getStores(): Stores = service.getStores()

    override suspend fun getWillysProducts(url: String): StoreWillys = service.getWillysProducts(url)

    fun extractDiscountURLFrom(stores: Stores): List<StoreItem> = stores.storeItems
}
