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

class JsonSingleQuotesRule : Rule {
    override val id: String = "json_single_quotes"
    override val language: Language = Language.JSON
    override val title: String = "JSON Single Quotes"
    override val description: String = "Converts single-quoted JSON strings to double quotes."

    private val tokenizer = JsonTokenizer()

    override fun check(source: SourceFile): List<Issue> =
        tokenizer.tokenize(source.content)
            .filter { it.type == TokenType.STRING && it.text.startsWith("'") && it.text.endsWith("'") && it.text.length >= 2 }
            .map { t ->
                val inner = t.text.substring(1, t.text.length - 1).replace("\"", "\\\"")
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = t.line,
                    column = t.column,
                    startOffset = t.start,
                    endOffset = t.end,
                    severity = Severity.ERROR,
                    message = "JSON requires double quotes instead of single quotes.",
                    suggestion = "Convert to double-quoted string",
                    isAutoFixable = true,
                    metadata = mapOf("replacement" to "\"$inner\"")
                )
            }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? =
        issue.metadata["replacement"]?.let { TextEdit(issue.startOffset, issue.endOffset, it, issue.suggestion) }
}
