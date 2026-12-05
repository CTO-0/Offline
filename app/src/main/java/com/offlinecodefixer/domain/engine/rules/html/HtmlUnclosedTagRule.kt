package com.offlinecodefixer.domain.engine.rules.html

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class HtmlUnclosedTagRule : Rule {
    override val id: String = "html_unclosed_tag"
    override val language: Language = Language.HTML
    override val title: String = "Unclosed HTML Tags"
    override val description: String = "Detects unclosed or mismatched HTML tags."

    private val voidTags = setOf("area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "param", "source", "track", "wbr")
    private val tagRegex = Regex("""<(/?)([a-zA-Z][a-zA-Z0-9-]*)\b[^>]*?(/?)>""")

    override fun check(source: SourceFile): List<Issue> {
        val stack = ArrayDeque<Pair<String, Int>>()
        val issues = mutableListOf<Issue>()
        for (m in tagRegex.findAll(source.content)) {
            val isClosing = m.groupValues[1] == "/"
            val name = m.groupValues[2].lowercase()
            val selfClosing = m.groupValues[3] == "/"
            if (name in voidTags || selfClosing) continue
            if (!isClosing) {
                stack.addLast(name to m.range.first)
            } else {
                if (stack.isEmpty()) {
                    val (l, c) = source.offsetToLineColumn(m.range.first)
                    issues.add(
                        Issue(
                            id = UUID.randomUUID().toString(),
                            ruleId = id,
                            language = language,
                            line = l,
                            column = c,
                            startOffset = m.range.first,
                            endOffset = m.range.last + 1,
                            severity = Severity.ERROR,
                            message = "Stray closing tag '</$name>'.",
                            suggestion = "Remove stray '</$name>'",
                            isAutoFixable = true,
                            metadata = mapOf("action" to "remove")
                        )
                    )
                } else if (stack.last().first != name) {
                    val (openName, _) = stack.removeLast()
                    val (l, c) = source.offsetToLineColumn(m.range.first)
                    issues.add(
                        Issue(
                            id = UUID.randomUUID().toString(),
                            ruleId = id,
                            language = language,
                            line = l,
                            column = c,
                            startOffset = m.range.first,
                            endOffset = m.range.last + 1,
                            severity = Severity.ERROR,
                            message = "Mismatched closing tag '</$name>'; expected '</$openName>'.",
                            suggestion = "Replace with '</$openName>'",
                            isAutoFixable = true,
                            metadata = mapOf("action" to "replace", "replacement" to "</$openName>")
                        )
                    )
                } else {
                    stack.removeLast()
                }
            }
        }
        while (stack.isNotEmpty()) {
            val (openName, pos) = stack.removeLast()
            val (l, c) = source.offsetToLineColumn(pos)
            issues.add(
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = l,
                    column = c,
                    startOffset = pos,
                    endOffset = pos + openName.length + 1,
                    severity = Severity.ERROR,
                    message = "Unclosed HTML tag '<$openName>'.",
                    suggestion = "Append '</$openName>'",
                    isAutoFixable = true,
                    metadata = mapOf("action" to "append", "replacement" to "</$openName>")
                )
            )
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = when (issue.metadata["action"]) {
        "remove" -> TextEdit(issue.startOffset, issue.endOffset, "", issue.suggestion)
        "replace" -> TextEdit(issue.startOffset, issue.endOffset, issue.metadata["replacement"] ?: "", issue.suggestion)
        "append" -> TextEdit(source.content.length, source.content.length, issue.metadata["replacement"] ?: "", issue.suggestion)
        else -> null
    }
}
