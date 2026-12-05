package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonIndentationRule : Rule {
    override val id: String = "python_indentation"
    override val language: Language = Language.PYTHON
    override val title: String = "Indentation & Tabs/Spaces Mix"
    override val description: String = "Detects mixed tabs/spaces and misaligned indentation."

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        var expectIndentAfterColon = false
        var prevIndent = 0

        source.lines.forEachIndexed { idx, line ->
            val lineNum = idx + 1
            if (line.isBlank() || line.trimStart().startsWith("#")) return@forEachIndexed
            val leading = line.takeWhile { it == ' ' || it == '\t' }
            val start = source.lineStartOffset(lineNum)

            if (leading.contains('\t')) {
                val spaces = leading.replace("\t", "    ")
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = 1,
                        startOffset = start,
                        endOffset = start + leading.length,
                        severity = Severity.ERROR,
                        message = "Tab character used in indentation (mixes with spaces).",
                        suggestion = "Convert leading tabs to 4 spaces",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to spaces)
                    )
                )
            }

            val indentCols = leading.sumOf { if (it == '\t') 4 else 1 }
            if (expectIndentAfterColon && indentCols <= prevIndent) {
                val targetIndent = " ".repeat(prevIndent + 4)
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = 1,
                        startOffset = start,
                        endOffset = start + leading.length,
                        severity = Severity.ERROR,
                        message = "Expected an indented block (at least ${prevIndent + 4} spaces).",
                        suggestion = "Indent line to ${prevIndent + 4} spaces",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to targetIndent)
                    )
                )
            } else if (!leading.contains('\t') && indentCols % 4 != 0) {
                val snapped = ((indentCols + 2) / 4) * 4
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = 1,
                        startOffset = start,
                        endOffset = start + leading.length,
                        severity = Severity.WARNING,
                        message = "Indentation ($indentCols spaces) is not a multiple of 4.",
                        suggestion = "Align indentation to $snapped spaces",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to " ".repeat(snapped))
                    )
                )
            }

            val trimmed = line.trimEnd()
            expectIndentAfterColon = trimmed.endsWith(":") && !trimmed.trimStart().startsWith("#")
            prevIndent = indentCols
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? {
        val rep = issue.metadata["replacement"] ?: return null
        return TextEdit(issue.startOffset, issue.endOffset, rep, issue.suggestion)
    }
}
