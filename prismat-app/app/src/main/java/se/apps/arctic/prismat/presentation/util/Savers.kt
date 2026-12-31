package se.apps.arctic.prismat.presentation.util

import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.geometry.Rect

val RectSaver = Saver<Rect, List<Float>>(
    save = { listOf(it.left, it.top, it.right, it.bottom) },
    restore = { Rect(it[0], it[1], it[2], it[3]) }
)
