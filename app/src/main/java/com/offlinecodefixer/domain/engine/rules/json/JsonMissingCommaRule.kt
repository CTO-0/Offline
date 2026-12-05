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

class JsonMissingCommaRule : Rule {
    override val id: String = "json_missing_comma"
    override val language: Language = Language.JSON
    override val title: String = "JSON Missing Comma"
    override val description: String = "Detects missing commas between JSON elements."

    private val tokenizer = JsonTokenizer()

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE }
        val issues = mutableListOf<Issue>()
        for (i in 0 until tokens.size - 1) {
            val curr = tokens[i]
            val next = tokens[i + 1]
            val isValueEnd = curr.type in setOf(TokenType.STRING, TokenType.NUMBER, TokenType.BOOLEAN_OR_NULL) || curr.text == "}" || curr.text == "]"
            val isNextStart = next.type in setOf(TokenType.STRING, TokenType.NUMBER, TokenType.BOOLEAN_OR_NULL, TokenType.IDENTIFIER) || next.text == "{" || next.text == "["
            if (isValueEnd && isNextStart && curr.line < next.line) {
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = curr.line,
                        column = curr.column + curr.text.length,
                        startOffset = curr.end,
                        endOffset = curr.end,
                        severity = Severity.ERROR,
                        message = "Missing ',' between JSON elements.",
                        suggestion = "Insert ','",
                        isAutoFixable = true
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, ",", "Insert missing ','")
}
