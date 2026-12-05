package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonMissingColonRule : Rule {
    override val id: String = "python_missing_colon"
    override val language: Language = Language.PYTHON
    override val title: String = "Missing Colon"
    override val description: String = "Detects Python block headers missing a trailing ':'."

    private val headerRegex = Regex("""^\s*(def|class|if|elif|else|for|while|try|except|finally|with)\b(.*)$""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        source.lines.forEachIndexed { idx, line ->
            val trimmed = line.trimEnd()
            if (trimmed.isBlank() || trimmed.trimStart().startsWith("#")) return@forEachIndexed
            val codePart = stripTrailingComment(trimmed).trimEnd()
            val match = headerRegex.matchEntire(codePart) ?: return@forEachIndexed
            if (!codePart.endsWith(":") && !codePart.endsWith("\\")) {
                val lineNum = idx + 1
                val insertPos = source.lineStartOffset(lineNum) + codePart.length
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = codePart.length + 1,
                        startOffset = insertPos,
                        endOffset = insertPos,
                        severity = Severity.ERROR,
                        message = "Missing ':' at end of '${match.groupValues[1]}' header.",
                        suggestion = "Insert ':' at end of statement",
                        isAutoFixable = true
                    )
                )
            }
        }
        return issues
    }

    private fun stripTrailingComment(line: String): String {
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\\' && i + 1 < line.length) { i += 2; continue }
            if (c == '\'' && !inDouble) inSingle = !inSingle
            else if (c == '"' && !inSingle) inDouble = !inDouble
            else if (c == '#' && !inSingle && !inDouble) return line.substring(0, i)
            i++
        }
        return line
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, ":", "Add missing ':'")
}
