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

class UnclosedQuotesRule(
    override val language: Language,
    private val tokenizer: Tokenizer
) : Rule {
    override val id: String = "${language.name.lowercase()}_unclosed_quotes"
    override val title: String = "Unclosed String Quotes"
    override val description: String = "Detects string literals missing a closing quote."

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content)
        val issues = mutableListOf<Issue>()
        for (t in tokens) {
            if (t.type != TokenType.STRING) continue
            val text = t.text
            val isTriple = text.startsWith("\"\"\"") || text.startsWith("'"+ "''")
            val closed = if (isTriple) {
                text.length >= 6 && text.endsWith(text.substring(0, 3))
            } else {
                text.length >= 2 && text.last() == text.first() && !isEscapedEnd(text)
            }
            if (!closed) {
                val closeQuote = if (isTriple) text.substring(0, 3) else text.first().toString()
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = t.line,
                        column = t.column,
                        startOffset = t.start,
                        endOffset = t.end,
                        severity = Severity.ERROR,
                        message = "Unclosed string literal starting with $closeQuote.",
                        suggestion = "Append $closeQuote",
                        isAutoFixable = true,
                        metadata = mapOf("quote" to closeQuote)
                    )
                )
            }
        }
        return issues
    }

    private fun isEscapedEnd(s: String): Boolean {
        var backslashes = 0
        var idx = s.length - 2
        while (idx >= 1 && s[idx] == '\\') {
            backslashes++
            idx--
        }
        return backslashes % 2 == 1
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? {
        val quote = issue.metadata["quote"] ?: return null
        return TextEdit(issue.endOffset, issue.endOffset, quote, "Close string with $quote")
    }
}
