package com.offlinecodefixer.domain.engine.formatter

import com.offlinecodefixer.domain.model.Language

interface CodeFormatter {
    val language: Language
    fun format(code: String, indentSize: Int = 4): String
}

class FormatterRegistry(formatters: List<CodeFormatter>) {
    private val map = formatters.associateBy { it.language }
    fun format(language: Language, code: String, indentSize: Int): String =
        map[language]?.format(code, indentSize) ?: code
}
