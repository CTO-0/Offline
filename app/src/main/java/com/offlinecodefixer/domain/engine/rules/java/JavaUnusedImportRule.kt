package com.offlinecodefixer.domain.engine.rules.java

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JavaUnusedImportRule : Rule {
    override val id: String = "java_unused_import"
    override val language: Language = Language.JAVA
    override val title: String = "Unused Java Imports"
    override val description: String = "Detects and removes unused Java import statements."

    private val importRegex = Regex("""^\s*import\s+[\w.]+\.(\w+)\s*;\s*$""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        source.lines.forEachIndexed { idx, line ->
            val match = importRegex.matchEntire(line) ?: return@forEachIndexed
            val simpleName = match.groupValues[1]
            val bodyWithoutImports = source.lines.filterIndexed { i, _ -> i != idx }.joinToString("\n")
            if (!Regex("""\b$simpleName\b""").containsMatchIn(bodyWithoutImports)) {
                val lineNum = idx + 1
                val start = source.lineStartOffset(lineNum)
                val end = (source.lineEndOffset(lineNum) + 1).coerceAtMost(source.content.length)
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = 1,
                        startOffset = start,
                        endOffset = end,
                        severity = Severity.WARNING,
                        message = "Unused import '$simpleName'.",
                        suggestion = "Remove unused import",
                        isAutoFixable = true
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, "", "Remove unused import")
}
