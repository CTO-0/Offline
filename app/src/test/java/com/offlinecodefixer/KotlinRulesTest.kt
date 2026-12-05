package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertDetectsNonFixable
import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.kotlin.*
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class KotlinRulesTest {
    private val kt = Language.KOTLIN

    @Test fun keywordTypo() {
        val r = KotlinKeywordTypoRule()
        assertFixes(r, kt, "fnu main() {}", "fun main() {}")
        assertFixes(r, kt, "retrun 1", "return 1")
        assertFixes(r, kt, "clss User", "class User")
    }

    @Test fun assignmentInCondition() {
        val r = KotlinAssignmentInConditionRule()
        assertFixes(r, kt, "if (x = 1) {}", "if (x == 1) {}")
        assertFixes(r, kt, "while (ok = false) {}", "while (ok == false) {}")
        assertFixes(r, kt, "if (a = b) {}", "if (a == b) {}")
    }

    @Test fun unusedImportAndEmptyCatch() {
        val u = KotlinUnusedImportOrVarRule()
        assertFixes(u, kt, "import kotlin.math.PI\nfun main() {}", "fun main() {}")
        assertFixes(u, kt, "import java.util.Date\nval x = 1", "val x = 1")
        assertFixes(u, kt, "import foo.Bar\nclass Baz", "class Baz")

        val e = KotlinEmptyCatchAndUnreachableRule()
        assertDetectsNonFixable(e, kt, "try { a() } catch (e: Exception) {}")
        assertDetectsNonFixable(e, kt, "try { b() } catch (e: Throwable) { }")
        assertDetectsNonFixable(e, kt, "try { c() } catch (e: IllegalStateException) {\n}")
    }
}
