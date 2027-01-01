package se.apps.arctic.prismat.extensions

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.domain.model.ApiState

@get:DrawableRes
val ApiState.imageRes: Int
    get() = when (this) {
        ApiState.ERROR -> R.drawable.xmark_circle
        ApiState.NO_INTERNET -> R.drawable.wifi_slash
        ApiState.NO_DISCOUNTS -> R.drawable.list_bullet_below_rectangle
        ApiState.LOADING, ApiState.SUCCESS -> R.drawable.xmark_circle
    }

@get:StringRes
val ApiState.textRes: Int
    get() = when (this) {
        ApiState.NO_INTERNET -> R.string.no_internet
        ApiState.NO_DISCOUNTS -> R.string.no_discounts
        ApiState.ERROR -> R.string.network_error
        ApiState.LOADING, ApiState.SUCCESS -> R.string.network_error
    }
