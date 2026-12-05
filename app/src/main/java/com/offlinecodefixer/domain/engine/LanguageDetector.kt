package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.Language

object LanguageDetector {
    fun detect(code: String, fileName: String? = null): Language {
        val ext = fileName?.substringAfterLast('.', "")
        Language.fromExtension(ext)?.let { return it }

        val trimmed = code.trim()
        if (trimmed.isEmpty()) return Language.PYTHON

        if ((trimmed.startsWith("{") || trimmed.startsWith("[")) &&
            !trimmed.contains("fun ") && !trimmed.contains("function ") &&
            (trimmed.contains("\":") || trimmed.contains("':") || Regex("""[{,\[]\s*[a-zA-Z_]\w*\s*:""").containsMatchIn(trimmed))
        ) {
            return Language.JSON
        }

        if (trimmed.contains("<!DOCTYPE html", ignoreCase = true) ||
            Regex("""<\s*(html|head|body|div|span|p|a|ul|li|table|form)\b""", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)
        ) {
            return Language.HTML
        }

        val scores = mutableMapOf(
            Language.PYTHON to 0,
            Language.JAVASCRIPT to 0,
            Language.JAVA to 0,
            Language.KOTLIN to 0
        )

        if (Regex("""^\s*def\s+\w+\s*\(""", RegexOption.MULTILINE).containsMatchIn(code)) scores[Language.PYTHON] = scores[Language.PYTHON]!! + 4
        if (Regex("""^\s*(elif|except|finally)\b.*:""", RegexOption.MULTILINE).containsMatchIn(code)) scores[Language.PYTHON] = scores[Language.PYTHON]!! + 3
        if (Regex("""^\s*#""", RegexOption.MULTILINE).containsMatchIn(code)) scores[Language.PYTHON] = scores[Language.PYTHON]!! + 2

        if (Regex("""\b(const|let|var)\s+\w+""").containsMatchIn(code)) scores[Language.JAVASCRIPT] = scores[Language.JAVASCRIPT]!! + 3
        if (Regex("""\bfunction\s+\w+\s*\(""").containsMatchIn(code) || code.contains("=>") || code.contains("console.log")) {
            scores[Language.JAVASCRIPT] = scores[Language.JAVASCRIPT]!! + 4
        }
        if (code.contains("===")) scores[Language.JAVASCRIPT] = scores[Language.JAVASCRIPT]!! + 3

        if (Regex("""\bpublic\s+class\s+\w+""").containsMatchIn(code) || code.contains("System.out.println")) {
            scores[Language.JAVA] = scores[Language.JAVA]!! + 5
        }
        if (Regex("""\bpublic\s+static\s+void\s+main\b""").containsMatchIn(code)) scores[Language.JAVA] = scores[Language.JAVA]!! + 5

        if (Regex("""\bfun\s+\w+\s*\(""").containsMatchIn(code)) scores[Language.KOTLIN] = scores[Language.KOTLIN]!! + 5
        if (Regex("""\b(val|var)\s+\w+\s*[:=]""").containsMatchIn(code)) scores[Language.KOTLIN] = scores[Language.KOTLIN]!! + 3
        if (code.contains("println(") && !code.contains(";")) scores[Language.KOTLIN] = scores[Language.KOTLIN]!! + 2

        return scores.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key ?: Language.PYTHON
    }
}
