package com.offlinecodefixer.domain.engine.rules.python

import com.offlinecodefixer.domain.engine.Levenshtein
import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.tokenizer.PythonTokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class PythonKeywordTypoRule : Rule {
    override val id: String = "python_keyword_typo"
    override val language: Language = Language.PYTHON
    override val title: String = "Misspelled Keywords & Builtins"
    override val description: String = "Detects likely typos in Python keywords and builtins."

    private val tokenizer = PythonTokenizer()
    private val dictionary = PythonTokenizer.KEYWORDS + PythonTokenizer.BUILTINS + PythonTokenizer.BOOL_NULL

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE && it.type != TokenType.COMMENT }
        val issues = mutableListOf<Issue>()
        for (idx in tokens.indices) {
            val t = tokens[idx]
            if (t.type != TokenType.IDENTIFIER) continue
            val prev = tokens.getOrNull(idx - 1)
            val next = tokens.getOrNull(idx + 1)
            if (prev?.text == "." || next?.text == "=") continue
            val isCall = next?.text == "("
            val isLineStart = prev == null || prev.line != t.line
            if (!isCall && !isLineStart) continue
            val match = Levenshtein.closestMatch(t.text, dictionary, maxDist = 2) ?: continue
            if (match in PythonTokenizer.BUILTINS && !isCall) continue
            issues.add(
                Issue(
                    id = UUID.randomUUID().toString(),
                    ruleId = id,
                    language = language,
                    line = t.line,
                    column = t.column,
                    startOffset = t.start,
                    endOffset = t.end,
                    severity = Severity.ERROR,
                    message = "Possible typo '${t.text}'; did you mean '$match'?",
                    suggestion = "Replace '${t.text}' with '$match'",
                    isAutoFixable = true,
                    metadata = mapOf("replacement" to match)
                )
            )
        }
        return issues
    }

    override fun fix(source: SourceFile, issue: Issue): TextEdit? =
        issue.metadata["replacement"]?.let { TextEdit(issue.startOffset, issue.endOffset, it, issue.suggestion) }
}
