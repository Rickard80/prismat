package se.apps.arctic.prismat.presentation.screens.discountscreen

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import se.apps.arctic.prismat.domain.model.Discount
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.presentation.components.animations.FlyingCardEvent
import se.apps.arctic.prismat.presentation.viewmodels.AppStateViewModel

fun launchFlightHelper(
    item: Discount,
    startBounds: Rect,
    targetType: FilterType,
    filterButtonCenters: Map<FilterType, Offset>,
    filterModel: AppStateViewModel,
    activeFlights: MutableList<FlyingCardEvent>,
    currentFlightId: Long,
    onFlightLaunched: (Long) -> Unit
) {
    val targetCenter = filterButtonCenters[targetType]
    if (targetCenter == null || startBounds == Rect.Zero) {
        filterModel.triggerConsume(targetType)
        return
    }
    activeFlights.add(
        FlyingCardEvent(
            id = currentFlightId,
            item = item,
            startBoundsInRoot = startBounds,
            targetType = targetType,
            targetCenterInRoot = targetCenter
        )
    )
    onFlightLaunched(currentFlightId + 1L)
}
