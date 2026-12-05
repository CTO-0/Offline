package com.offlinecodefixer.domain.engine.rules.kotlin

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class KotlinAssignmentInConditionRule : Rule {
    override val id: String = "kotlin_assignment_in_condition"
    override val language: Language = Language.KOTLIN
    override val title: String = "Assignment in Condition (= vs ==)"
    override val description: String = "Detects '=' used instead of '==' inside if/while."

    private val condRegex = Regex("""\b(if|while)\s*\(([^)]*)\)""")
    private val singleEq = Regex("""(?<![=!<>])=(?!=)""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        for (m in condRegex.findAll(source.content)) {
            val inner = m.groupValues[2]
            val innerStart = m.groups[2]!!.range.first
            val eq = singleEq.find(inner) ?: continue
            val pos = innerStart + eq.range.first
            val (l, c) = source.offsetToLineColumn(pos)
            issues.add(
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = l,
                    column = c,
                    startOffset = pos,
                    endOffset = pos + 1,
                    severity = Severity.ERROR,
                    message = "Assignment '=' inside '${m.groupValues[1]}' condition.",
                    suggestion = "Replace '=' with '=='",
                    isAutoFixable = true
                )
            )
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit =
        TextEdit(issue.startOffset, issue.endOffset, "==", "Change '=' to '=='")
}
