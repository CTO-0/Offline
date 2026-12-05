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

class JsUndefinedOrUnusedVarRule : Rule {
    override val id: String = "js_unused_var"
    override val language: Language = Language.JAVASCRIPT
    override val title: String = "Unused Variables"
    override val description: String = "Flags declared JS variables that are never referenced."

    private val tokenizer = JavaScriptTokenizer()

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE && it.type != TokenType.COMMENT }
        val declared = mutableMapOf<String, Pair<Int, Int>>()
        val used = mutableSetOf<String>()
        for (i in tokens.indices) {
            val t = tokens[i]
            if (t.type != TokenType.IDENTIFIER) continue
            val prev = tokens.getOrNull(i - 1)
            if (prev?.text in setOf("const", "let", "var")) {
                declared.putIfAbsent(t.text, t.start to t.end)
            } else if (prev?.text != ".") {
                used.add(t.text)
            }
        }
        return declared.filterKeys { it !in used }.map { (name, range) ->
            val (l, c) = source.offsetToLineColumn(range.first)
            Issue(
                id = UUID.randomUUID().toString(),
                ruleId = id,
                language = language,
                line = l,
                column = c,
                startOffset = range.first,
                endOffset = range.second,
                severity = Severity.WARNING,
                message = "Variable '$name' is declared but never used.",
                suggestion = "Inspect usage of '$name' before removing (not auto-fixed).",
                isAutoFixable = false
            )
        }
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = null
}
