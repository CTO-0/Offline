package com.offlinecodefixer.domain.engine.rules.javascript

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JsMissingSemicolonRule : Rule {
    override val id: String = "js_missing_semicolon"
    override val language: Language = Language.JAVASCRIPT
    override val title: String = "Missing Semicolon"
    override val description: String = "Detects statements missing trailing ';'."

    private val stmtRegex = Regex("""^\s*(const|let|var|return|throw|import|export)\b.*""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        source.lines.forEachIndexed { idx, line ->
            val trimmed = line.trimEnd()
            if (trimmed.isBlank() || trimmed.trimStart().startsWith("//")) return@forEachIndexed
            if (stmtRegex.matches(trimmed) && !trimmed.endsWith(";") && !trimmed.endsWith("{") && !trimmed.endsWith(",")) {
                val lineNum = idx + 1
                val pos = source.lineStartOffset(lineNum) + trimmed.length
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = trimmed.length + 1,
                        startOffset = pos,
                        endOffset = pos,
                        severity = Severity.WARNING,
                        message = "Missing semicolon ';' at end of statement.",
                        suggestion = "Append ';'",
                        isAutoFixable = true
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, ";", "Insert ';'")
}
