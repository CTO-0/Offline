package com.offlinecodefixer.domain.engine.rules.java

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JavaEmptyCatchAndUnreachableRule : Rule {
    override val id: String = "java_empty_catch"
    override val language: Language = Language.JAVA
    override val title: String = "Empty Catch Block"
    override val description: String = "Flags empty catch blocks in Java."

    private val emptyCatch = Regex("""catch\s*\([^)]+\)\s*\{\s*\}""")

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
                message = "Empty catch block hides exceptions.",
                suggestion = "Handle or log the exception.",
                isAutoFixable = false
            )
        }.toList()

    override fun fix(source: SourceFile, issue: Issue): TextEdit? = null
}
