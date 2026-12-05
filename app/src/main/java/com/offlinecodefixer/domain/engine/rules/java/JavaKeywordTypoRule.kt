package com.offlinecodefixer.domain.engine.rules.java

import com.offlinecodefixer.domain.engine.Levenshtein
import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.tokenizer.JavaTokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.Severity
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit
import java.util.UUID

class JavaKeywordTypoRule : Rule {
    override val id: String = "java_keyword_typo"
    override val language: Language = Language.JAVA
    override val title: String = "Java Keyword Typos"
    override val description: String = "Detects misspelled Java keywords."

    private val tokenizer = JavaTokenizer()
    private val dict = JavaTokenizer.KEYWORDS + JavaTokenizer.BOOL_NULL

    override fun check(source: SourceFile): List<Issue> {
        val tokens = tokenizer.tokenize(source.content).filter { it.type != TokenType.WHITESPACE && it.type != TokenType.COMMENT }
        val issues = mutableListOf<Issue>()
        for (i in tokens.indices) {
            val t = tokens[i]
            if (t.type != TokenType.IDENTIFIER) continue
            val prev = tokens.getOrNull(i - 1)
            val next = tokens.getOrNull(i + 1)
            if (prev?.text == "." || next?.text == "=" || next?.text == "(") continue
            if (prev != null && prev.line == t.line && prev.text !in JavaTokenizer.KEYWORDS) continue
            val match = Levenshtein.closestMatch(t.text, dict, 2) ?: continue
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
