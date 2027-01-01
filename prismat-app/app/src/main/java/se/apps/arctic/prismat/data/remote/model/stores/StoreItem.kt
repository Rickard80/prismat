package se.apps.arctic.prismat.data.remote.model.stores

import com.google.gson.annotations.SerializedName
import se.apps.arctic.prismat.domain.SupportedStores

data class StoreItem(
    @SerializedName("name")
    val rawName: String,
    val url: String
) {
    val name: SupportedStores
        get() = SupportedStores.fromRaw(rawName)
}
