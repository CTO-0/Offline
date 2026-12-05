package com.offlinecodefixer.domain.engine.formatter

import com.offlinecodefixer.domain.model.Language

class BraceLanguageFormatter(override val language: Language) : CodeFormatter {
    override fun format(code: String, indentSize: Int): String {
        val indentUnit = " ".repeat(indentSize.coerceIn(2, 8))
        var depth = 0
        return code.split('\n').joinToString("\n") { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return@joinToString ""
            val leadingCloses = trimmed.takeWhile { it == '}' }.length
            depth = (depth - leadingCloses).coerceAtLeast(0)
            val formatted = indentUnit.repeat(depth) + trimmed
            val opens = trimmed.count { it == '{' }
            val closes = trimmed.count { it == '}' }
            depth = (depth + opens - (closes - leadingCloses)).coerceAtLeast(0)
            formatted
        }
    }
}
