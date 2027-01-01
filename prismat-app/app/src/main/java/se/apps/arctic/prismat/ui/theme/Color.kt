package se.apps.arctic.prismat.ui.theme

import androidx.compose.ui.graphics.Color

// Shared Brand Colors
val willys = Color(0xFF0079FF)
val error = Color(0xFFE0605A)
val discountBadge = Color(0xFF9A0100)

// Discount Item Colors
val discountCardDarkStart = Color(0xFF3F4E66)
val discountCardDarkEnd = Color(0xFF161D28)
val discountDarkColors = listOf(
    discountCardDarkStart,
    discountCardDarkEnd
)

// --- Light Mode (Playful, Vibrant & Fun) ---
val secondaryLight = Color(0xFFF8BC6A)     // Warm Amber
val tertiaryLight = Color(0xA498D2B7)      // Mint Green
val backgroundLight = Color(0xFFF6F0C9)    // Warm Cream Background
val surfaceLight = Color(0xFFFFFFFF)       // Crisp White Card Surface
val surfaceVariantLight = Color(0xFFFFF7E3)  // Soft Warm Cream Surface
val onSurfaceLight = Color(0xFF212121)     // Deep Charcoal Text
val onSurfaceVariantLight = Color(0xEB151515) // Medium Grey Text
val secondaryContainerLight = discountBadge.copy(0.9f) // Soft Peach Container
val discountBadgeTextLight = Color(0xFFFFEB3B) // Bright Yellow

// --- Dark Mode (Sleek, Sophisticated & Elegant) ---
val secondaryDark = Color(0xFF1E232A)      // Charcoal Surface
val tertiaryDark = Color(0xFF2A323D)       // Muted Slate Accent
val backgroundDark = Color(0xFF0B0E14)     // Obsidian Night Background
val surfaceDark = Color(0xFF1C2128)        // Sleek Dark Surface
val onSurfaceDark = Color(0xFFF0F6FC)      // Crisp Off-White Text
val surfaceVariantDark = onSurfaceDark.copy(0.01f) // Deep Card Container
val onSurfaceVariantDark = Color(0xFFA3B1C2)// Refined Silver Text
val secondaryContainerDark = Color(0xFF232323)
val discountBadgeTextDark = Color(0xFFF8BC6A) // Elegant Amber Gold Text

// Legacy alias definitions for backward compatibility
val primary = Color(0xFFE5A93C)
val secondary = secondaryLight
val tertiary = tertiaryLight
val background = backgroundLight
val onSurface = onSurfaceLight
