package com.offlinecodefixer

import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.engine.TextEditApplier
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.SourceFile
import org.junit.Assert.*

object TestHelpers {
    fun assertFixes(rule: Rule, lang: Language, broken: String, expectedFixed: String) {
        val current = SourceFile(broken, lang)
        val issues = rule.check(current)
        assertTrue("Expected issues for ${rule.id}", issues.isNotEmpty())
        val edits = issues.mapNotNull { rule.fix(current, it) }
        assertTrue("Expected edits for ${rule.id}", edits.isNotEmpty())
        assertEquals(expectedFixed, TextEditApplier.applyAll(current.content, edits))
    }

    fun assertDetectsNonFixable(rule: Rule, lang: Language, broken: String) {
        val issues = rule.check(SourceFile(broken, lang))
        assertTrue("Expected issue for ${rule.id}", issues.isNotEmpty())
        assertFalse("Expected non-auto-fixable issue", issues.first().isAutoFixable)
    }
}
