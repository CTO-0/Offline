package com.offlinecodefixer.domain.engine.rules.common

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.Tokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class UnbalancedBracketsRule(
    override val language: Language,
    private val tokenizer: Tokenizer
) : Rule {
    override val id: String = "${language.name.lowercase()}_unbalanced_brackets"
    override val title: String = "Unbalanced Brackets"
    override val description: String = "Detects missing or mismatched (), [], and {} brackets."

    private val pairs = mapOf('(' to ')', '[' to ']', '{' to '}')
    private val closingToOpening = mapOf(')' to '(', ']' to '[', '}' to '{')

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content)
        val stack = ArrayDeque<Pair<Char, Int>>()
        val issues = mutableListOf<Issue>()

        for (t in tokens) {
            if (t.type == TokenType.STRING || t.type == TokenType.COMMENT) continue
            if (t.text.length != 1) continue
            val ch = t.text[0]
            if (ch in pairs) {
                stack.addLast(ch to t.start)
            } else if (ch in closingToOpening) {
                val expectedOpen = closingToOpening[ch]!!
                if (stack.isEmpty()) {
                    val (l, c) = source.offsetToLineColumn(t.start)
                    issues.add(
                        Issue(
                            id = UUID.randomUUID().toString(),
                            ruleId = id,
                            language = language,
                            line = l,
                            column = c,
                            startOffset = t.start,
                            endOffset = t.end,
                            severity = Severity.ERROR,
                            message = "Unexpected closing '$ch' with no matching '$expectedOpen'.",
                            suggestion = "Remove stray '$ch'",
                            isAutoFixable = true,
                            metadata = mapOf("action" to "remove")
                        )
                    )
                } else if (stack.last().first != expectedOpen) {
                    val (openChar, _) = stack.removeLast()
                    val expectedClose = pairs[openChar]!!
                    val (l, c) = source.offsetToLineColumn(t.start)
                    issues.add(
                        Issue(
                            id = UUID.randomUUID().toString(),
                            ruleId = id,
                            language = language,
                            line = l,
                            column = c,
                            startOffset = t.start,
                            endOffset = t.end,
                            severity = Severity.ERROR,
                            message = "Mismatched '$ch'; expected '$expectedClose' to close '$openChar'.",
                            suggestion = "Replace '$ch' with '$expectedClose'",
                            isAutoFixable = true,
                            metadata = mapOf("action" to "replace", "replacement" to expectedClose.toString())
                        )
                    )
                } else {
                    stack.removeLast()
                }
            }
        }

        while (stack.isNotEmpty()) {
            val (openChar, pos) = stack.removeLast()
            val closeChar = pairs[openChar]!!
            val (l, c) = source.offsetToLineColumn(pos)
            issues.add(
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = l,
                    column = c,
                    startOffset = pos,
                    endOffset = pos + 1,
                    severity = Severity.ERROR,
                    message = "Unclosed '$openChar' opened at line $l, column $c.",
                    suggestion = "Append '$closeChar' at end of file",
                    isAutoFixable = true,
                    metadata = mapOf("action" to "append", "replacement" to closeChar.toString())
                )
            )
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = when (issue.metadata["action"]) {
        "remove" -> TextEdit(issue.startOffset, issue.endOffset, "", issue.suggestion)
        "replace" -> TextEdit(issue.startOffset, issue.endOffset, issue.metadata["replacement"] ?: "", issue.suggestion)
        "append" -> TextEdit(source.content.length, source.content.length, issue.metadata["replacement"] ?: "", issue.suggestion)
        else -> null
    }
}
