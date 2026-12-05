package com.offlinecodefixer.domain.engine.rules.json

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.tokenizer.JsonTokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JsonUnquotedKeyRule : Rule {
    override val id: String = "json_unquoted_key"
    override val language: Language = Language.JSON
    override val title: String = "JSON Unquoted Keys"
    override val description: String = "Detects unquoted object keys in JSON."

    private val tokenizer = JsonTokenizer()

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE }
        val issues = mutableListOf<Issue>()
        for (i in 0 until tokens.size - 1) {
            val t = tokens[i]
            val next = tokens[i + 1]
            if (t.type == TokenType.IDENTIFIER && next.text == ":") {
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
                        message = "JSON key '${t.text}' must be enclosed in double quotes.",
                        suggestion = "Wrap '${t.text}' in double quotes",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to "\"${t.text}\"")
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? =
        issue.metadata["replacement"]?.let { TextEdit(issue.startOffset, issue.endOffset, it, issue.suggestion) }
}
