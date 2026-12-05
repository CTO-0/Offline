package com.offlinecodefixer.domain.engine.rules.html

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class HtmlDeprecatedTagRule : Rule {
    override val id: String = "html_deprecated_tag"
    override val language: Language = Language.HTML
    override val title: String = "Deprecated HTML Tags"
    override val description: String = "Flags obsolete HTML tags like <center>, <font>, <marquee>."

    private val deprecated = Regex("""<\s*/?\s*(center|font|marquee|blink)\b[^>]*>""", RegexOption.IGNORE_CASE)

    override fun check(source: SourceFile): List<Issue> =
        deprecated.findAll(source.content).map { m ->
            val (l, c) = source.offsetToLineColumn(m.range.first)
            Issue(
                id = UUID.randomUUID().toString(),
                ruleId = id,
                language = language,
                line = l,
                column = c,
                startOffset = m.range.first,
                endOffset = m.range.last + 1,
                severity = Severity.INFO,
                message = "Tag '<${m.groupValues[1]}>' is deprecated in HTML5.",
                suggestion = "Replace with semantic HTML + CSS.",
                isAutoFixable = false
            )
        }.toList()

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = null
}
