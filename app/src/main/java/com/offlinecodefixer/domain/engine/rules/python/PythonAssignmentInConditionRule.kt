package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonAssignmentInConditionRule : Rule {
    override val id: String = "python_assignment_in_condition"
    override val language: Language = Language.PYTHON
    override val title: String = "Assignment in Condition (= vs ==)"
    override val description: String = "Detects '=' used instead of '==' inside if/elif/while."

    private val condRegex = Regex("""^\s*(if|elif|while)\b(.+?)(:?)\s*$""")
    private val singleEqRegex = Regex("""(?<![=!<>:])=(?!=)""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        source.lines.forEachIndexed { idx, line ->
            val match = condRegex.matchEntire(line) ?: return@forEachIndexed
            val condBody = match.groupValues[2]
            val bodyStartInLine = match.groups[2]!!.range.first
            val eqMatch = singleEqRegex.find(condBody) ?: return@forEachIndexed
            val lineNum = idx + 1
            val offset = source.lineStartOffset(lineNum) + bodyStartInLine + eqMatch.range.first
            issues.add(
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = lineNum,
                    column = bodyStartInLine + eqMatch.range.first + 1,
                    startOffset = offset,
                    endOffset = offset + 1,
                    severity = Severity.ERROR,
                    message = "Assignment '=' used inside '${match.groupValues[1]}' condition instead of '=='.",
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
