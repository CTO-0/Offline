package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertDetectsNonFixable
import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.javascript.*
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class JavaScriptRulesTest {
    private val js = Language.JAVASCRIPT

    @Test fun missingSemicolon() {
        val r = JsMissingSemicolonRule()
        assertFixes(r, js, "const x = 1", "const x = 1;")
        assertFixes(r, js, "let y = 2", "let y = 2;")
        assertFixes(r, js, "return x", "return x;")
    }

    @Test fun looseEquality() {
        val r = JsLooseEqualityRule()
        assertFixes(r, js, "if (a == b) {}", "if (a === b) {}")
        assertFixes(r, js, "if (a != null) {}", "if (a !== null) {}")
        assertFixes(r, js, "const ok = x == 1;", "const ok = x === 1;")
    }

    @Test fun keywordTypo() {
        val r = JsKeywordTypoRule()
        assertFixes(r, js, "functoin f() {}", "function f() {}")
        assertFixes(r, js, "cosnt x = 1;", "const x = 1;")
        assertFixes(r, js, "retrun 1;", "return 1;")
    }

    @Test fun unusedVarAndEmptyCatch() {
        val u = JsUndefinedOrUnusedVarRule()
        assertDetectsNonFixable(u, js, "const a = 1;")
        assertDetectsNonFixable(u, js, "let b = 2;")
        assertDetectsNonFixable(u, js, "var c = 3;")

        val c = JsEmptyCatchAndUnreachableRule()
        assertDetectsNonFixable(c, js, "try { x(); } catch (e) {}")
        assertDetectsNonFixable(c, js, "try { y(); } catch {}")
        assertDetectsNonFixable(c, js, "try {} catch(err) {  }")
    }
}
