package com.offlinecodefixer.domain.engine.formatter

import com.offlinecodefixer.domain.model.Language

class PythonFormatter : CodeFormatter {
    override val language: Language = Language.PYTHON
    override fun format(code: String, indentSize: Int): String {
        val unit = " ".repeat(indentSize.coerceIn(2, 8))
        return code.split('\n').joinToString("\n") { line ->
            val trimmedEnd = line.trimEnd()
            if (trimmedEnd.isEmpty()) return@joinToString ""
            val leading = trimmedEnd.takeWhile { it == ' ' || it == '\t' }
            val cols = leading.sumOf { if (it == '\t') indentSize else 1 }
            val levels = (cols + indentSize / 2) / indentSize
            unit.repeat(levels) + trimmedEnd.trimStart()
        }
    }
}
