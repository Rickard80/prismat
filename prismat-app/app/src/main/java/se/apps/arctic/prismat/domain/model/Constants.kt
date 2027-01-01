package se.apps.arctic.prismat.domain.model

import se.apps.arctic.prismat.BuildConfig
import se.apps.arctic.prismat.domain.SupportedStores

object Constants {
    const val LOGCAT_FILTER = "TESTING"
    const val BASE_URL = BuildConfig.BASE_URL
    const val PLACEHOLDER_DISCOUNT_ID = -1

    fun placeholderDiscount(
        title: String,
        subtitle: String,
        price: String,
        comparePrice: String
    ) = Discount(
        id = PLACEHOLDER_DISCOUNT_ID,
        title = title,
        subtitle = subtitle,
        price = price,
        discount = 0,
        comparePrice = comparePrice,
        store = SupportedStores.PLACEHOLDER_STORE,
        isSelected = false,
        onWatchlist = false
    )
}
