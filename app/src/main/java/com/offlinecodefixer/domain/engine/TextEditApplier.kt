package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.TextEdit

object TextEditApplier {
    fun applySingle(text: String, edit: TextEdit): String {
        val s = edit.startOffset.coerceIn(0, text.length)
        val e = edit.endOffset.coerceIn(s, text.length)
        return buildString(text.length - (e - s) + edit.replacement.length) {
            append(text, 0, s)
            append(edit.replacement)
            append(text, e, text.length)
        }
    }

    fun applyAll(text: String, edits: List<TextEdit>): String {
        if (edits.isEmpty()) return text
        val sorted = edits.sortedWith(compareByDescending<TextEdit> { it.startOffset }.thenByDescending { it.endOffset })
        var result = text
        var lastStart = Int.MAX_VALUE
        for (edit in sorted) {
            val s = edit.startOffset.coerceIn(0, result.length)
            val e = edit.endOffset.coerceIn(s, result.length)
            if (e <= lastStart) {
                result = applySingle(result, edit.copy(startOffset = s, endOffset = e))
                lastStart = s
            }
        }
        return result
    }
}
