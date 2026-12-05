package com.offlinecodefixer.domain.engine.formatter

import com.offlinecodefixer.domain.model.Language

class HtmlFormatter : CodeFormatter {
    override val language: Language = Language.HTML
    private val voidTags = setOf("br", "hr", "img", "input", "meta", "link")

    override fun format(code: String, indentSize: Int): String {
        val unit = " ".repeat(indentSize.coerceIn(2, 8))
        var depth = 0
        return code.split('\n').joinToString("\n") { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return@joinToString ""
            val isClosing = trimmed.startsWith("</")
            if (isClosing) depth = (depth - 1).coerceAtLeast(0)
            val line = unit.repeat(depth) + trimmed
            val openMatch = Regex("""^<([a-zA-Z0-9-]+)\b""").find(trimmed)
            if (openMatch != null && !isClosing && !trimmed.endsWith("/>") &&
                openMatch.groupValues[1].lowercase() !in voidTags && !trimmed.contains("</${openMatch.groupValues[1]}>")
            ) {
                depth++
            }
            line
        }
    }
}
