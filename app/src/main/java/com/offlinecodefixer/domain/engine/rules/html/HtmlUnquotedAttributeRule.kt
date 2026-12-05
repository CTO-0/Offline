package com.offlinecodefixer.domain.engine.rules.html

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class HtmlUnquotedAttributeRule : Rule {
    override val id: String = "html_unquoted_attribute"
    override val language: Language = Language.HTML
    override val title: String = "Unquoted HTML Attributes"
    override val description: String = "Wraps unquoted HTML attribute values in double quotes."

    private val attrRegex = Regex("""\b([a-zA-Z-]+)=([^\s"'=<>`]+)""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        val tagRegex = Regex("""<[a-zA-Z][^>]*>""")
        for (tag in tagRegex.findAll(source.content)) {
            for (attr in attrRegex.findAll(tag.value)) {
                val valGroup = attr.groups[2]!!
                val absStart = tag.range.first + valGroup.range.first
                val absEnd = tag.range.first + valGroup.range.last + 1
                val (l, c) = source.offsetToLineColumn(absStart)
                issues.add(
                    Issue(
                        id = UUID.randomUUID().toString(),
                        ruleId = id,
                        language = language,
                        line = l,
                        column = c,
                        startOffset = absStart,
                        endOffset = absEnd,
                        severity = Severity.WARNING,
                        message = "Attribute '${attr.groupValues[1]}' value '${valGroup.value}' should be quoted.",
                        suggestion = "Wrap value in double quotes",
                        isAutoFixable = true,
                        metadata = mapOf("replacement" to "\"${valGroup.value}\"")
                    )
                )
            }
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? =
        issue.metadata["replacement"]?.let { TextEdit(issue.startOffset, issue.endOffset, it, issue.suggestion) }
}
