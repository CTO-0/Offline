package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonUnreachableCodeRule : Rule {
    override val id: String = "python_unreachable_code"
    override val language: Language = Language.PYTHON
    override val title: String = "Unreachable Code"
    override val description: String = "Detects statements after return/raise/break/continue."

    private val terminatorRegex = Regex("""^\s*(return|raise|break|continue)\b.*""")

    override fun check(source: SourceFile): List<Issue> {
        val issues = mutableListOf<Issue>()
        var terminatedAtIndent: Int? = null
        source.lines.forEachIndexed { idx, line ->
            if (line.isBlank() || line.trimStart().startsWith("#")) return@forEachIndexed
            val indent = line.takeWhile { it == ' ' || it == '\t' }.length
            val trimmed = line.trim()
            if (terminatedAtIndent != null) {
                if (indent == terminatedAtIndent && !trimmed.startsWith("elif ") && !trimmed.startsWith("else:") && !trimmed.startsWith("except") && !trimmed.startsWith("finally:")) {
                    val lineNum = idx + 1
                    val start = source.lineStartOffset(lineNum)
                    issues.add(
                        Issue(
                            id = UUID.randomUUID().toString(),
                            ruleId = id,
                            language = language,
                            line = lineNum,
                            column = indent + 1,
                            startOffset = start,
                            endOffset = source.lineEndOffset(lineNum),
                            severity = Severity.WARNING,
                            message = "Unreachable code after control-flow exit.",
                            suggestion = "Cannot safely auto-fix: inspect control flow.",
                            isAutoFixable = false
                        )
                    )
                } else if (indent < terminatedAtIndent!!) {
                    terminatedAtIndent = null
                }
            }
            if (terminatorRegex.matches(line)) terminatedAtIndent = indent
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = null
}
