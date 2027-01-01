package se.apps.arctic.prismat.extensions

fun extractSuggestionChips(title: String, subtitle: String? = null): List<String> {
    if (title.isBlank()) return emptyList()

    val fullText = if (subtitle.isNullOrBlank()) title else "$title $subtitle"

    val quantityRegex = Regex("(?i)\\b\\d+([.,]\\d+)?\\s*(g|kg|mg|l|dl|cl|ml|p|st|pack|pk)\\b")
    val multiPackRegex = Regex("(?i)\\b\\d+\\s*x\\s*\\d+([.,]\\d+)?\\s*(g|kg|l|dl|cl|ml|st)?\\b")
    val percentageRegex = Regex("(?i)\\b\\d+([.,]\\d+)?\\s*%\\b")
    val pureNumberRegex = Regex("\\b\\d+([.,]\\d+)?\\b")
    val standaloneUnits = setOf("g", "kg", "mg", "l", "dl", "cl", "ml", "p", "st", "pack", "pk", "%")

    val words = fullText.split(Regex("\\s+"))

    return words.map { word ->
        word.trim(',', '.', '!', '?', ':', ';', '(', ')', '[', ']', '{', '}')
    }.filter { word ->
        word.isNotBlank() &&
                word.length > 1 &&
                !quantityRegex.matches(word) &&
                !multiPackRegex.matches(word) &&
                !percentageRegex.matches(word) &&
                !pureNumberRegex.matches(word) &&
                !standaloneUnits.contains(word.lowercase())
    }.distinct()
}
