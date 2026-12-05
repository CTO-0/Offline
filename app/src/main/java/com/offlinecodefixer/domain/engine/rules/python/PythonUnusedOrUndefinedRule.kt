package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.tokenizer.PythonTokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonUnusedOrUndefinedRule : Rule {
    override val id: String = "python_unused_or_undefined"
    override val language: Language = Language.PYTHON
    override val title: String = "Unused Imports & Variables"
    override val description: String = "Detects unused imports and unread variables."

    private val tokenizer = PythonTokenizer()

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE && it.type != TokenType.COMMENT }
        val declaredVars = mutableMapOf<String, Pair<Int, Int>>()
        val usedIdentifiers = mutableSetOf<String>()
        val importedLines = mutableListOf<Triple<String, Int, Int>>()

        source.lines.forEachIndexed { idx, line ->
            val importMatch = Regex("""^\s*import\s+([A-Za-z_]\w*)\s*$""").matchEntire(line)
            if (importMatch != null) {
                val name = importMatch.groupValues[1]
                importedLines.add(Triple(name, idx + 1, line.indexOf(name)))
            }
        }

        for (i in tokens.indices) {
            val t = tokens[i]
            if (t.type != TokenType.IDENTIFIER) continue
            val prev = tokens.getOrNull(i - 1)
            val next = tokens.getOrNull(i + 1)
            if (prev?.text == "import" || prev?.text == "def" || prev?.text == "class") {
                if (prev.text == "def" || prev.text == "class") declaredVars.putIfAbsent(t.text, t.start to t.end)
                continue
            }
            if (next?.text == "=" && prev?.text != ".") {
                declaredVars.putIfAbsent(t.text, t.start to t.end)
            } else {
                usedIdentifiers.add(t.text)
            }
        }

        for ((name, lineNum, col) in importedLines) {
            if (name !in usedIdentifiers) {
                val start = source.lineStartOffset(lineNum)
                val end = (source.lineEndOffset(lineNum) + 1).coerceAtMost(source.content.length)
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = lineNum,
                        column = col + 1,
                        startOffset = start,
                        endOffset = end,
                        severity = Severity.WARNING,
                        message = "Unused import '$name'.",
                        suggestion = "Remove unused import '$name'",
                        isAutoFixable = true,
                        metadata = mapOf("kind" to "unused_import")
                    )
                )
            }
        }

        for ((name, range) in declaredVars) {
            if (!name.startsWith("_") && name !in usedIdentifiers) {
                val (l, c) = source.offsetToLineColumn(range.first)
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = l,
                        column = c,
                        startOffset = range.first,
                        endOffset = range.second,
                        severity = Severity.INFO,
                        message = "Variable '$name' is assigned but never read. Verify if it is needed.",
                        suggestion = "Check whether '$name' should be used or removed (not auto-removed).",
                        isAutoFixable = false
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? {
        if (!issue.isAutoFixable || issue.metadata["kind"] != "unused_import") return null
        return TextEdit(issue.startOffset, issue.endOffset, "", issue.suggestion)
    }
}
