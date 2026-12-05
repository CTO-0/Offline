package com.offlinecodefixer.domain.engine.rules.java

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JavaMissingSemicolonRule : Rule {
    override val id: String = "java_missing_semicolon"
    override val language: Language = Language.JAVA
    override val title: String = "Missing Semicolon"
    override val description: String = "Detects Java statements missing a trailing ';'."

    private val stmtRegex = Regex("""^\s*(return|throw|import|package|int|long|double|float|boolean|String)\b.*""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        source.lines.forEachIndexed { idx, line ->
            val trimmed = line.trimEnd()
            if (trimmed.isBlank() || trimmed.trimStart().startsWith("//") || trimmed.trimStart().startsWith("*")) return@forEachIndexed
            val looksLikeCallOrDecl = stmtRegex.matches(trimmed) || Regex("""^\s*[\w.]+\([^)]*\)\s*$""").matches(trimmed)
            if (looksLikeCallOrDecl && !trimmed.endsWith(";") && !trimmed.endsWith("{") && !trimmed.endsWith(",")) {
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
                        severity = Severity.ERROR,
                        message = "Missing ';' at end of Java statement.",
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
