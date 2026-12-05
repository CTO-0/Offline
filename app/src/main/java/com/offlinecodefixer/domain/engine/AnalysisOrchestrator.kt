package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AnalysisOrchestrator(
    private val ruleRegistry: RuleRegistry
) {
    suspend fun analyze(
        source: SourceFile,
        disabledRuleIds: Set<String> = emptySet()
    ): List<Issue> = withContext(Dispatchers.Default) {
        val rules = ruleRegistry.getRulesFor(source.language)
            .filterNot { it.id in disabledRuleIds }
        rules.flatMap { rule -> rule.check(source) }
            .sortedWith(compareBy<Issue> { it.line }.thenBy { it.column }.thenBy { it.severity.ordinal })
    }

    fun fixIssue(source: SourceFile, issue: Issue): TextEdit? {
        val rule = ruleRegistry.getRuleById(issue.ruleId) ?: return null
        return rule.fix(source, issue)
    }

    suspend fun fixAll(
        source: SourceFile,
        issues: List<Issue>,
        disabledRuleIds: Set<String> = emptySet()
    ): String = withContext(Dispatchers.Default) {
        var current = source
        repeat(3) {
            val currentIssues = analyze(current, disabledRuleIds).filter { it.isAutoFixable }
            val edits = currentIssues.mapNotNull { issue -> fixIssue(current, issue) }
            if (edits.isEmpty()) return@withContext current.content
            val updated = TextEditApplier.applyAll(current.content, edits)
            if (updated == current.content) return@withContext current.content
            current = current.copy(content = updated)
        }
        current.content
    }
}
