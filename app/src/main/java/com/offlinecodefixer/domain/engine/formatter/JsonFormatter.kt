package com.offlinecodefixer.domain.engine.formatter

import com.offlinecodefixer.domain.model.Language

class JsonFormatter : CodeFormatter {
    override val language: Language = Language.JSON
    override fun format(code: String, indentSize: Int): String {
        val unit = " ".repeat(indentSize.coerceIn(2, 8))
        val out = StringBuilder(code.length + 32)
        var depth = 0
        var inStr = false
        var i = 0
        while (i < code.length) {
            val c = code[i]
            if (c == '\\' && inStr && i + 1 < code.length) {
                out.append(c).append(code[i + 1])
                i += 2
                continue
            }
            if (c == '"') {
                inStr = !inStr
                out.append(c)
            } else if (inStr) {
                out.append(c)
            } else when {
                c == '{' || c == '[' -> {
                    out.append(c)
                    depth++
                    out.append('\n').append(unit.repeat(depth))
                }
                c == '}' || c == ']' -> {
                    depth = (depth - 1).coerceAtLeast(0)
                    out.append('\n').append(unit.repeat(depth)).append(c)
                }
                c == ',' -> out.append(",\n").append(unit.repeat(depth))
                c == ':' -> out.append(": ")
                !c.isWhitespace() -> out.append(c)
            }
            i++
        }
        return out.toString()
    }
}
