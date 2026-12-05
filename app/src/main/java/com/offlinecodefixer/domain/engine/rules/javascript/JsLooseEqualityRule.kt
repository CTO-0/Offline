package com.offlinecodefixer.domain.engine.rules.javascript

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.tokenizer.JavaScriptTokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JsLooseEqualityRule : Rule {
    override val id: String = "js_loose_equality"
    override val language: Language = Language.JAVASCRIPT
    override val title: String = "Loose Equality (== vs ===)"
    override val description: String = "Detects '==' and '!=' and converts to strict '===' / '!=='."

    private val tokenizer = JavaScriptTokenizer()

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content)
        val issues = mutableListOf<Issue>()
        var i = 0
        while (i + 1 < tokens.size) {
            val t1 = tokens[i]
            val t2 = tokens[i + 1]
            val t3 = tokens.getOrNull(i + 2)
            if (t1.type == TokenType.OPERATOR && t2.type == TokenType.OPERATOR &&
                (t1.text == "=" || t1.text == "!") && t2.text == "=" && t3?.text != "="
            ) {
                val strict = if (t1.text == "=") "===" else "!=="
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = t1.line,
                        column = t1.column,
                        startOffset = t1.start,
                        endOffset = t2.end,
                        severity = Severity.WARNING,
                        message = "Use strict equality '$strict' instead of '${t1.text}='.",
                        suggestion = "Replace '${t1.text}=' with '$strict'",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to strict)
                    )
                )
                i += 2
                continue
            }
            i++
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? =
        issue.metadata["replacement"]?.let { TextEdit(issue.startOffset, issue.endOffset, it, issue.suggestion) }
}
