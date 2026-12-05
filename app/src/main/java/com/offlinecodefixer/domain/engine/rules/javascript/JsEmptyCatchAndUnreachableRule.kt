package com.offlinecodefixer.domain.engine.rules.javascript

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JsEmptyCatchAndUnreachableRule : Rule {
    override val id: String = "js_empty_catch_unreachable"
    override val language: Language = Language.JAVASCRIPT
    override val title: String = "Empty Catch & Unreachable Code"
    override val description: String = "Detects empty catch blocks."

    private val emptyCatch = Regex("""catch\s*(\([^)]*\))?\s*\{\s*\}""")

    override fun check(source: SourceFile): List<Issue> =
        emptyCatch.findAll(source.content).map { m ->
            val (l, c) = source.offsetToLineColumn(m.range.first)
            Issue(
                id = UUID.randomUUID().toString(),
                ruleId = id,
                language = language,
                line = l,
                column = c,
                startOffset = m.range.first,
                endOffset = m.range.last + 1,
                severity = Severity.WARNING,
                message = "Empty catch block silently swallows errors.",
                suggestion = "Log or rethrow the caught error.",
                isAutoFixable = false
            )
        }.toList()

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = null
}
