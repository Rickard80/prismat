package se.apps.arctic.prismat.expansions

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

private const val BOLD = """\*\*(.+?)\*\*"""
private const val ITALIC = """\*(.+?)\*"""
private const val UNDERLINE = """__(.+?)__"""

private val MARKDOWN_REGEX = Regex(
    "${BOLD}|${ITALIC}|${UNDERLINE}",
    RegexOption.DOT_MATCHES_ALL
)

fun String.toFormattedMarkdown(): AnnotatedString = buildAnnotatedString {
    val source = this@toFormattedMarkdown
    var lastIndex = 0

    for (match in MARKDOWN_REGEX.findAll(source)) {
        if (match.range.first > lastIndex) {
            append(source.substring(lastIndex, match.range.first))
        }

        val boldText = match.groups[1]?.value
        val italicText = match.groups[2]?.value
        val underlineText = match.groups[3]?.value

        when {
            boldText != null -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(boldText)
                }
            }
            italicText != null -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append(italicText)
                }
            }
            underlineText != null -> {
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append(underlineText)
                }
            }
        }

        lastIndex = match.range.last + 1
    }

    if (lastIndex < source.length) {
        append(source.substring(lastIndex))
    }
}