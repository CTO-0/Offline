package com.offlinecodefixer.domain.engine.rules.json

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JsonTrailingCommaRule : Rule {
    override val id: String = "json_trailing_comma"
    override val language: Language = Language.JSON
    override val title: String = "JSON Trailing Comma"
    override val description: String = "Detects invalid trailing commas before '}' or ']'."

    private val trailingRegex = Regex(""",(?=\s*[}\]])""")

    override fun check(source: SourceFile): List<Issue> =
        trailingRegex.findAll(source.content).map { m ->
            val (l, c) = source.offsetToLineColumn(m.range.first)
            Issue(
                id = UUID.randomUUID().toString(),
                ruleId = id,
                language = language,
                line = l,
                column = c,
                startOffset = m.range.first,
                endOffset = m.range.last + 1,
                severity = Severity.ERROR,
                message = "Trailing comma is not allowed in JSON.",
                suggestion = "Remove trailing comma",
                isAutoFixable = true
            )
        }.toList()

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, "", "Remove trailing comma")
}
