package se.apps.arctic.prismat.domain

import com.google.gson.annotations.SerializedName

enum class SupportedStores(val storeName: String) {
    @SerializedName("Willys", alternate = ["willys", "WILLYS"])
    WILLYS("Willys"),

    @SerializedName("Store")
    PLACEHOLDER_STORE("Store");

    companion object {
        fun fromRaw(raw: String?): SupportedStores {
            return when (raw?.lowercase()) {
                "willys" -> WILLYS
                "store" -> PLACEHOLDER_STORE
                else -> WILLYS
            }
        }
    }
}
